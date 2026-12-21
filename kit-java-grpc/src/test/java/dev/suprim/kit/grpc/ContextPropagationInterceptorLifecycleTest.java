package dev.suprim.kit.grpc;

import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.slf4j.MDC;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContextPropagationInterceptorLifecycleTest {

    private ContextPropagationInterceptor interceptor;

    @Mock
    private ServerCall<Object, Object> call;

    @Mock
    private ServerCallHandler<Object, Object> next;

    @Mock
    private ServerCall.Listener<Object> listener;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
        interceptor = new ContextPropagationInterceptor();
        when(next.startCall(any(), any())).thenReturn(listener);
    }

    @AfterEach
    void tearDown() throws Exception {
        MDC.clear();
        mocks.close();
    }

    @Test
    void shouldGenerateUuidV7WhenMetadataAbsent() {
        interceptor.interceptCall(call, new Metadata(), next);

        String traceId = MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID);
        String requestId = MDC.get(ContextPropagationInterceptor.MDC_REQUEST_ID);

        assertEquals(7, UUID.fromString(traceId).version());
        assertEquals(7, UUID.fromString(requestId).version());
    }

    @Test
    void shouldTrimTraceAndRequestMetadata() {
        Metadata headers = new Metadata();
        headers.put(MetadataUtils.TRACE_ID, "  trace-trim  ");
        headers.put(MetadataUtils.REQUEST_ID, "  req-trim  ");

        interceptor.interceptCall(call, headers, next);

        assertEquals("trace-trim", MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID));
        assertEquals("req-trim", MDC.get(ContextPropagationInterceptor.MDC_REQUEST_ID));
    }

    @Test
    void shouldRestorePreviousMdcOnComplete() {
        MDC.put(ContextPropagationInterceptor.MDC_TRACE_ID, "parent-trace");
        MDC.put(ContextPropagationInterceptor.MDC_REQUEST_ID, "parent-req");
        Metadata headers = metadata("child-trace", "child-req");

        ServerCall.Listener<Object> wrapped = interceptor.interceptCall(call, headers, next);
        assertEquals("child-trace", MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID));

        wrapped.onComplete();

        assertEquals("parent-trace", MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID));
        assertEquals("parent-req", MDC.get(ContextPropagationInterceptor.MDC_REQUEST_ID));
    }

    @Test
    void shouldRestorePreviousMdcOnCancel() {
        MDC.put(ContextPropagationInterceptor.MDC_TRACE_ID, "parent-trace");
        MDC.put(ContextPropagationInterceptor.MDC_REQUEST_ID, "parent-req");
        Metadata headers = metadata("child-trace", "child-req");

        ServerCall.Listener<Object> wrapped = interceptor.interceptCall(call, headers, next);

        wrapped.onCancel();

        assertEquals("parent-trace", MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID));
        assertEquals("parent-req", MDC.get(ContextPropagationInterceptor.MDC_REQUEST_ID));
    }

    @Test
    void shouldRestorePreviousMdcWhenStartCallThrows() {
        MDC.put(ContextPropagationInterceptor.MDC_TRACE_ID, "parent-trace");
        MDC.put(ContextPropagationInterceptor.MDC_REQUEST_ID, "parent-req");
        when(next.startCall(any(), any())).thenThrow(new IllegalStateException("boom"));

        assertThrows(
                IllegalStateException.class,
                () -> interceptor.interceptCall(call, metadata("child-trace", "child-req"), next)
        );

        assertEquals("parent-trace", MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID));
        assertEquals("parent-req", MDC.get(ContextPropagationInterceptor.MDC_REQUEST_ID));
    }

    @Test
    void shouldDelegateMessageAndHalfClose() {
        ServerCall.Listener<Object> wrapped = interceptor.interceptCall(
                call,
                metadata("child-trace", "child-req"),
                next
        );

        wrapped.onMessage("msg");
        wrapped.onHalfClose();

        verify(listener).onMessage("msg");
        verify(listener).onHalfClose();
    }

    @Test
    void shouldRestorePreviousMdcWhenListenerThrowsOnMessage() {
        MDC.put(ContextPropagationInterceptor.MDC_TRACE_ID, "parent-trace");
        MDC.put(ContextPropagationInterceptor.MDC_REQUEST_ID, "parent-req");
        doThrow(new IllegalStateException("boom")).when(listener).onMessage("msg");

        ServerCall.Listener<Object> wrapped = interceptor.interceptCall(
                call,
                metadata("child-trace", "child-req"),
                next
        );

        assertThrows(IllegalStateException.class, () -> wrapped.onMessage("msg"));
        assertEquals("parent-trace", MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID));
        assertEquals("parent-req", MDC.get(ContextPropagationInterceptor.MDC_REQUEST_ID));
    }

    @Test
    void shouldRestorePreviousMdcWhenListenerThrowsOnHalfClose() {
        MDC.put(ContextPropagationInterceptor.MDC_TRACE_ID, "parent-trace");
        MDC.put(ContextPropagationInterceptor.MDC_REQUEST_ID, "parent-req");
        doThrow(new IllegalStateException("boom")).when(listener).onHalfClose();

        ServerCall.Listener<Object> wrapped = interceptor.interceptCall(
                call,
                metadata("child-trace", "child-req"),
                next
        );

        assertThrows(IllegalStateException.class, wrapped::onHalfClose);
        assertEquals("parent-trace", MDC.get(ContextPropagationInterceptor.MDC_TRACE_ID));
        assertEquals("parent-req", MDC.get(ContextPropagationInterceptor.MDC_REQUEST_ID));
    }

    private static Metadata metadata(String traceId, String requestId) {
        Metadata headers = new Metadata();
        headers.put(MetadataUtils.TRACE_ID, traceId);
        headers.put(MetadataUtils.REQUEST_ID, requestId);
        return headers;
    }
}
