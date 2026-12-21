package dev.suprim.kit.grpc;

import dev.suprim.kit.exception.ApiException;
import dev.suprim.kit.exception.ApiRuntimeException;
import dev.suprim.kit.exception.ApiStatus;
import dev.suprim.kit.exception.CommonErrorCode;
import io.grpc.Status;
import io.grpc.StatusRuntimeException;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExceptionInterceptorApiStatusTest {

    @Test
    void toStatusException_checkedApiExceptionWithApiStatus_mapsUsingApiCode() {
        ApiException exception = new ApiException(ApiStatus.NOT_FOUND);

        StatusRuntimeException result = ExceptionInterceptor.toStatusException(exception);

        assertEquals(Status.Code.NOT_FOUND, result.getStatus().getCode());
        assertEquals(ApiStatus.NOT_FOUND.getMessage(), result.getStatus().getDescription());
    }

    @Test
    void toStatusException_runtimeApiExceptionWithApiStatus_mapsUsingApiCode() {
        ApiRuntimeException exception = new ApiRuntimeException(ApiStatus.FORBIDDEN);

        StatusRuntimeException result = ExceptionInterceptor.toStatusException(exception);

        assertEquals(Status.Code.PERMISSION_DENIED, result.getStatus().getCode());
    }

    @Test
    void toStatusException_apiStatusInvalidRequest_mapsToInvalidArgument() {
        ApiRuntimeException exception = new ApiRuntimeException(ApiStatus.INVALID_REQUEST);

        StatusRuntimeException result = ExceptionInterceptor.toStatusException(exception);

        assertEquals(Status.Code.INVALID_ARGUMENT, result.getStatus().getCode());
    }

    @Test
    void toStatusException_apiStatusServerError_mapsToInternal() {
        ApiRuntimeException exception = new ApiRuntimeException(ApiStatus.SERVER_ERROR);

        StatusRuntimeException result = ExceptionInterceptor.toStatusException(exception);

        assertEquals(Status.Code.INTERNAL, result.getStatus().getCode());
    }

    @Test
    void toStatusException_structuredData_serializesAsJson() {
        ApiRuntimeException exception = new ApiRuntimeException(
                CommonErrorCode.VALIDATION_ERROR,
                "Validation failed",
                Map.of("field", "email")
        );

        StatusRuntimeException result = ExceptionInterceptor.toStatusException(exception);

        byte[] data = result.getTrailers().get(MetadataUtils.ERROR_DATA);
        assertEquals("{\"field\":\"email\"}", new String(data, StandardCharsets.UTF_8));
    }
}
