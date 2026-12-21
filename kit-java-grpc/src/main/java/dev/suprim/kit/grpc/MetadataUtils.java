package dev.suprim.kit.grpc;

import io.grpc.Metadata;

import static dev.suprim.kit.grpc.GrpcConstants.ERROR_CODE_KEY;
import static dev.suprim.kit.grpc.GrpcConstants.ERROR_DATA_KEY;
import static dev.suprim.kit.grpc.GrpcConstants.REQUEST_ID_KEY;
import static dev.suprim.kit.grpc.GrpcConstants.TENANT_ID_KEY;
import static dev.suprim.kit.grpc.GrpcConstants.TRACE_ID_KEY;
import static dev.suprim.kit.grpc.GrpcConstants.USER_ID_KEY;
import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

/**
 * Utility class for working with gRPC metadata.
 */
public final class MetadataUtils {

    private MetadataUtils() {
    }

    /**
     * Metadata key for request ID.
     */
    public static final Metadata.Key<String> REQUEST_ID =
            Metadata.Key.of(REQUEST_ID_KEY, Metadata.ASCII_STRING_MARSHALLER);

    /**
     * Metadata key for trace ID.
     */
    public static final Metadata.Key<String> TRACE_ID =
            Metadata.Key.of(TRACE_ID_KEY, Metadata.ASCII_STRING_MARSHALLER);

    /**
     * Metadata key for error code.
     */
    public static final Metadata.Key<String> ERROR_CODE =
            Metadata.Key.of(ERROR_CODE_KEY, Metadata.ASCII_STRING_MARSHALLER);

    /**
     * Metadata key for error data (binary).
     */
    public static final Metadata.Key<byte[]> ERROR_DATA =
            Metadata.Key.of(ERROR_DATA_KEY, Metadata.BINARY_BYTE_MARSHALLER);

    /**
     * Metadata key for user ID.
     */
    public static final Metadata.Key<String> USER_ID =
            Metadata.Key.of(USER_ID_KEY, Metadata.ASCII_STRING_MARSHALLER);

    /**
     * Metadata key for tenant ID.
     */
    public static final Metadata.Key<String> TENANT_ID =
            Metadata.Key.of(TENANT_ID_KEY, Metadata.ASCII_STRING_MARSHALLER);

    /**
     * Gets a string value from metadata, or null if not present.
     */
    public static String getString(Metadata metadata, Metadata.Key<String> key) {
        if (isNull(metadata)) {
            return null;
        }
        return metadata.get(key);
    }

    /**
     * Gets a string value from metadata with a default value.
     */
    public static String getString(Metadata metadata, Metadata.Key<String> key, String defaultValue) {
        String value = getString(metadata, key);
        if (nonNull(value)) {
            return value;
        }
        return defaultValue;
    }

    /**
     * Creates metadata with request ID.
     */
    public static Metadata withRequestId(String requestId) {
        Metadata metadata = new Metadata();
        metadata.put(REQUEST_ID, requestId);
        return metadata;
    }

    /**
     * Creates metadata with error details.
     */
    public static Metadata withError(int code, byte[] data) {
        Metadata metadata = new Metadata();
        metadata.put(ERROR_CODE, String.valueOf(code));
        if (nonNull(data)) {
            metadata.put(ERROR_DATA, data);
        }
        return metadata;
    }
}
