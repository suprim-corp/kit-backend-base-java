package dev.suprim.kit.grpc;

import dev.suprim.kit.exception.ApiException;
import dev.suprim.kit.exception.ApiRuntimeException;
import dev.suprim.kit.exception.CommonErrorCode;
import io.grpc.Metadata;
import io.grpc.ServerCall;
import io.grpc.ServerCallHandler;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ExceptionInterceptorFailureHandlingTest {

    private final ExceptionInterceptor interceptor = new ExceptionInterceptor();

    @Mock
    private ServerCall<String, String> call;

    @Mock
    private ServerCallHandler<String, String> next;

    private AutoCloseable mocks;

    @BeforeEach
    void setUp() {
        mocks = MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void tearDown() throws Exception {
        mocks.close();
    }

    @Test
    void toStatusException_encodesDataAsUtf8() {
        String data = "Trường không hợp lệ";
        ApiRuntimeException exception = new ApiRuntimeException(
                CommonErrorCode.VALIDATION_ERROR,
                "Validation failed",
                data
        );

        StatusRuntimeException result = interceptor.toStatusException(exception);

        byte[] bytes = result.getTrailers().get(MetadataUtils.ERROR_DATA);
        assertArrayEquals(
                ("\"" + data + "\"").getBytes(StandardCharsets.UTF_8),
                bytes
        );
    }

    @Test
    void toStatusException_unserializableData_fallsBackToString() {
        Object data = new Object();
        ApiRuntimeException exception = new ApiRuntimeException(
                CommonErrorCode.VALIDATION_ERROR,
                "Validation failed",
                data
        );

        StatusRuntimeException result = interceptor.toStatusException(exception);

        byte[] bytes = result.getTrailers().get(MetadataUtils.ERROR_DATA);
        assertArrayEquals(
                String.valueOf(data).getBytes(StandardCharsets.UTF_8),
                bytes
        );
    }

    @Test
    void onMessage_catchesWrappedApiException() {
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        ArgumentCaptor<Metadata> metadataCaptor = ArgumentCaptor.forClass(Metadata.class);
        ApiException apiException = new ApiException(CommonErrorCode.FORBIDDEN, "Forbidden");
        ServerCall.Listener<String> delegate = new ServerCall.Listener<>() {
            @Override
            public void onMessage(String message) {
                throw new RuntimeException("Wrapped", apiException);
            }
        };
        when(next.startCall(any(), any())).thenReturn(delegate);

        ServerCall.Listener<String> listener = interceptor.interceptCall(call, new Metadata(), next);
        listener.onMessage("test");

        verify(call).close(statusCaptor.capture(), metadataCaptor.capture());
        assertEquals(Status.Code.PERMISSION_DENIED, statusCaptor.getValue().getCode());
    }

    @Test
    void startCall_catchesApiRuntimeException() {
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        ArgumentCaptor<Metadata> metadataCaptor = ArgumentCaptor.forClass(Metadata.class);
        when(next.startCall(any(), any())).thenThrow(ApiRuntimeException.notFound("Not found"));

        ServerCall.Listener<String> listener = interceptor.interceptCall(call, new Metadata(), next);

        assertNotNull(listener);
        verify(call).close(statusCaptor.capture(), metadataCaptor.capture());
        assertEquals(Status.Code.NOT_FOUND, statusCaptor.getValue().getCode());
    }

    @Test
    void startCall_rethrowsNonApiRuntimeException() {
        when(next.startCall(any(), any())).thenThrow(new IllegalStateException("boom"));

        assertThrows(
                IllegalStateException.class,
                () -> interceptor.interceptCall(call, new Metadata(), next)
        );
    }
}
