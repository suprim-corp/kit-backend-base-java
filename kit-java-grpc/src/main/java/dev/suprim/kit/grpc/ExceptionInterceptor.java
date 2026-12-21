package dev.suprim.kit.grpc;

import dev.suprim.kit.exception.ApiException;
import dev.suprim.kit.exception.ApiRuntimeException;
import dev.suprim.kit.json.JsonUtils;
import io.grpc.ForwardingServerCallListener;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.ServerInterceptor;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;

import java.nio.charset.StandardCharsets;

import static java.util.Objects.isNull;

/**
 * Server interceptor that catches ApiException and ApiRuntimeException
 * and converts them to gRPC StatusException with error details in metadata.
 */
public class ExceptionInterceptor implements ServerInterceptor {

    @Override
    public <ReqT, RespT> ServerCall.Listener<ReqT> interceptCall(
            ServerCall<ReqT, RespT> call,
            Metadata headers,
            ServerCallHandler<ReqT, RespT> next) {

        ServerCall.Listener<ReqT> listener;
        try {
            listener = next.startCall(call, headers);
        } catch (RuntimeException e) {
            handleRuntimeException(call, e);
            return new ServerCall.Listener<>() {
            };
        }

        return new ForwardingServerCallListener.SimpleForwardingServerCallListener<>(listener) {

            @Override
            public void onHalfClose() {
                try {
                    super.onHalfClose();
                } catch (RuntimeException e) {
                    handleRuntimeException(call, e);
                }
            }

            @Override
            public void onMessage(ReqT message) {
                try {
                    super.onMessage(message);
                } catch (RuntimeException e) {
                    handleRuntimeException(call, e);
                }
            }
        };
    }

    private <ReqT, RespT> void handleRuntimeException(
            ServerCall<ReqT, RespT> call,
            RuntimeException e) {

        if (e instanceof ApiRuntimeException api) {
            closeWithException(call, api.getHttpStatus(), api.getCode(), api.getMessage(), api.getData());
            return;
        }
        if (e.getCause() instanceof ApiException apiEx) {
            closeWithException(call, apiEx.getHttpStatus(), apiEx.getCode(), apiEx.getMessage(), apiEx.getData());
            return;
        }
        throw e;
    }

    private <ReqT, RespT> void closeWithException(
            ServerCall<ReqT, RespT> call,
            int httpStatus,
            int code,
            String message,
            Object data) {

        Status grpcStatus = resolveStatus(httpStatus, code)
                .withDescription(message);

        Metadata trailers = MetadataUtils.withError(code, serializeData(data));
        call.close(grpcStatus, trailers);
    }

    private static byte[] serializeData(Object data) {
        if (isNull(data)) {
            return null;
        }
        try {
            return JsonUtils.toJsonString(data).getBytes(StandardCharsets.UTF_8);
        } catch (RuntimeException e) {
            return String.valueOf(data).getBytes(StandardCharsets.UTF_8);
        }
    }

    /**
     * Creates a StatusRuntimeException from an ApiException.
     * Useful for manually throwing in service implementations.
     */
    public static StatusRuntimeException toStatusException(ApiException e) {
        Status status = resolveStatus(e.getHttpStatus(), e.getCode())
                .withDescription(e.getMessage());
        Metadata metadata = MetadataUtils.withError(e.getCode(), serializeData(e.getData()));
        return status.asRuntimeException(metadata);
    }

    /**
     * Creates a StatusRuntimeException from an ApiRuntimeException.
     * Useful for manually throwing in service implementations.
     */
    public static StatusRuntimeException toStatusException(ApiRuntimeException e) {
        Status status = resolveStatus(e.getHttpStatus(), e.getCode())
                .withDescription(e.getMessage());
        Metadata metadata = MetadataUtils.withError(e.getCode(), serializeData(e.getData()));
        return status.asRuntimeException(metadata);
    }

    private static Status resolveStatus(int httpStatus, int code) {
        // ApiStatus uses HTTP 200 for every API response and carries the real
        // status in the body code, so use the code when HTTP status is success.
        if (httpStatus == 200) {
            return GrpcStatusMapper.fromHttpStatus(code);
        }
        return GrpcStatusMapper.fromHttpStatus(httpStatus);
    }
}
