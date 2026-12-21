package dev.suprim.kit.web;

import dev.suprim.kit.core.StringPool;

/**
 * HTTP-related constants for web applications.
 */
public final class HttpConstants {

    private HttpConstants() {
        throw new UnsupportedOperationException("Constants class cannot be instantiated");
    }

    // HTTP Headers
    public static final String HEADER_CONTENT_TYPE = StringPool.HEADER_CONTENT_TYPE;
    public static final String HEADER_AUTHORIZATION = StringPool.HEADER_AUTHORIZATION;
    public static final String HEADER_ACCEPT = StringPool.HEADER_ACCEPT;
    public static final String HEADER_ACCEPT_ENCODING = "Accept-Encoding";
    public static final String HEADER_ACCEPT_LANGUAGE = "Accept-Language";
    public static final String HEADER_CACHE_CONTROL = "Cache-Control";
    public static final String HEADER_CONTENT_LENGTH = "Content-Length";
    public static final String HEADER_CONTENT_DISPOSITION = "Content-Disposition";
    public static final String HEADER_USER_AGENT = "User-Agent";
    public static final String HEADER_ORIGIN = "Origin";
    public static final String HEADER_REFERER = "Referer";

    // Proxy Headers
    public static final String HEADER_X_FORWARDED_FOR = StringPool.HEADER_X_FORWARDED_FOR;
    public static final String HEADER_X_FORWARDED_HOST = "X-Forwarded-Host";
    public static final String HEADER_X_FORWARDED_PROTO = "X-Forwarded-Proto";
    public static final String HEADER_X_REAL_IP = StringPool.HEADER_X_REAL_IP;

    // Custom Headers
    public static final String HEADER_X_REQUEST_ID = "X-Request-ID";
    public static final String HEADER_X_CORRELATION_ID = "X-Correlation-ID";
    public static final String HEADER_X_USER_INFO = "X-UserInfo";
    public static final String HEADER_X_TRACE_ID = "X-Trace-ID";

    // CORS Headers
    public static final String HEADER_ACCESS_CONTROL_ALLOW_ORIGIN = "Access-Control-Allow-Origin";
    public static final String HEADER_ACCESS_CONTROL_ALLOW_METHODS = "Access-Control-Allow-Methods";
    public static final String HEADER_ACCESS_CONTROL_ALLOW_HEADERS = "Access-Control-Allow-Headers";
    public static final String HEADER_ACCESS_CONTROL_MAX_AGE = "Access-Control-Max-Age";

    // Content Types
    public static final String CONTENT_TYPE_JSON = StringPool.CONTENT_TYPE_JSON;
    public static final String CONTENT_TYPE_JSON_UTF8 = "application/json; charset=utf-8";
    public static final String CONTENT_TYPE_XML = "application/xml";
    public static final String CONTENT_TYPE_FORM = StringPool.CONTENT_TYPE_FORM;
    public static final String CONTENT_TYPE_MULTIPART = StringPool.CONTENT_TYPE_MULTIPART;
    public static final String CONTENT_TYPE_TEXT = "text/plain";
    public static final String CONTENT_TYPE_HTML = "text/html";
    public static final String CONTENT_TYPE_OCTET_STREAM = "application/octet-stream";

    // HTTP Methods
    public static final String METHOD_GET = StringPool.METHOD_GET;
    public static final String METHOD_POST = StringPool.METHOD_POST;
    public static final String METHOD_PUT = StringPool.METHOD_PUT;
    public static final String METHOD_DELETE = StringPool.METHOD_DELETE;
    public static final String METHOD_PATCH = StringPool.METHOD_PATCH;
    public static final String METHOD_OPTIONS = "OPTIONS";
    public static final String METHOD_HEAD = "HEAD";

    // Token Prefixes
    public static final String TOKEN_PREFIX_BEARER = StringPool.TOKEN_PREFIX_BEARER;
    public static final String TOKEN_PREFIX_BASIC = StringPool.TOKEN_PREFIX_BASIC;

    // Cache Control Values
    public static final String CACHE_NO_CACHE = "no-cache";
    public static final String CACHE_NO_STORE = "no-store";
    public static final String CACHE_PRIVATE = "private";
    public static final String CACHE_PUBLIC = "public";
}
