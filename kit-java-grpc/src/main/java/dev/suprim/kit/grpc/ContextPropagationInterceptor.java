package dev.suprim.kit.grpc;

import dev.suprim.kit.core.UUIDUtils;
import io.grpc.Context;
import io.grpc.Contexts;
import io.grpc.ForwardingServerCallListener;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import org.slf4j.MDC;

import java.util.Objects;
import java.util.Optional;

/**
 * gRPC server interceptor that extracts trace/request IDs from incoming metadata,
 * attaches them to the gRPC {@link Context}, and sets SLF4J MDC for log correlation.
 * <p>
 * If trace ID or request ID is absent in metadata, a new UUID v4 is generated.
 * <p>
 * Registration example:
 * <pre>
 * Server server = ServerBuilder.forPort(9090)
 *     .addService(new MyServiceImpl())
 *     .intercept(new ContextPropagationInterceptor())
 *     .intercept(new ExceptionInterceptor())
 *     .build();
 * </pre>
 */
public class ContextPropagationInterceptor implements ServerInterceptor {

    public static final String MDC_TRACE_ID = "traceId";
    public static final String MDC_REQUEST_ID = "requestId";

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        Objects.requireNonNull(headers, "headers");

        String traceId = resolveFromMetadata(headers, MetadataUtils.TRACE_ID);
        String requestId = resolveFromMetadata(headers, MetadataUtils.REQUEST_ID);

        Context context = Context.current()
                .withValue(GrpcContext.TRACE_ID, traceId)
                .withValue(GrpcContext.REQUEST_ID, requestId);

        // Also extract user/tenant if present
        context = attachIfPresent(context, headers, MetadataUtils.USER_ID, GrpcContext.USER_ID);
        context = attachIfPresent(context, headers, MetadataUtils.TENANT_ID, GrpcContext.TENANT_ID);

        // Set MDC for log correlation within this call
        String previousTraceId = MDC.get(MDC_TRACE_ID);
        String previousRequestId = MDC.get(MDC_REQUEST_ID);
        MDC.put(MDC_TRACE_ID, traceId);
        MDC.put(MDC_REQUEST_ID, requestId);

        try {
            ServerCall.Listener<ReqT> delegate = Contexts.interceptCall(context, call, headers, next);
            return new MdcCleanupListener<>(delegate, previousTraceId, previousRequestId);
        } catch (RuntimeException e) {
            restoreMdc(previousTraceId, previousRequestId);
            throw e;
        }
    }

    static void restoreMdc(String traceId, String requestId) {
        restoreMdcValue(MDC_TRACE_ID, traceId);
        restoreMdcValue(MDC_REQUEST_ID, requestId);
    }

    private static void restoreMdcValue(String key, String value) {
        if (Objects.isNull(value)) {
            MDC.remove(key);
        } else {
            MDC.put(key, value);
        }
    }

    private String resolveFromMetadata(Metadata headers, Metadata.Key<String> key) {
        return Optional.ofNullable(MetadataUtils.getString(headers, key))
                .map(String::trim)
                .filter(value -> !value.isBlank())
                .orElseGet(() -> UUIDUtils.v7().toString());
    }

    private Context attachIfPresent(Context context, Metadata headers,
                                    Metadata.Key<String> metadataKey, Context.Key<String> contextKey) {
        return Optional.ofNullable(MetadataUtils.getString(headers, metadataKey))
                .map(value -> context.withValue(contextKey, value))
                .orElse(context);
    }

    /**
     * Listener wrapper that cleans up MDC when the call completes or is cancelled.
     */
    private static class MdcCleanupListener<ReqT>
            extends ForwardingServerCallListener.SimpleForwardingServerCallListener<ReqT> {

        private final String previousTraceId;
        private final String previousRequestId;

        MdcCleanupListener(
                ServerCall.Listener<ReqT> delegate,
                String previousTraceId,
                String previousRequestId
        ) {
            super(delegate);
            this.previousTraceId = previousTraceId;
            this.previousRequestId = previousRequestId;
        }

        @Override
        public void onMessage(ReqT message) {
            try {
                super.onMessage(message);
            } catch (RuntimeException e) {
                restoreMdc(previousTraceId, previousRequestId);
                throw e;
            }
        }

        @Override
        public void onHalfClose() {
            try {
                super.onHalfClose();
            } catch (RuntimeException e) {
                restoreMdc(previousTraceId, previousRequestId);
                throw e;
            }
        }

        @Override
        public void onComplete() {
            try {
                super.onComplete();
            } finally {
                restoreMdc(previousTraceId, previousRequestId);
            }
        }

        @Override
        public void onCancel() {
            try {
                super.onCancel();
            } finally {
                restoreMdc(previousTraceId, previousRequestId);
            }
        }
    }
}
