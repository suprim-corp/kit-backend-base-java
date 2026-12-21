package dev.suprim.kit.web;

import jakarta.servlet.http.HttpServletRequest;
import dev.suprim.kit.core.DataUtils;

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Locale;
import java.util.regex.Pattern;

import static java.util.Objects.isNull;
import static java.util.Objects.nonNull;

/**
 * Utilities for working with HTTP requests.
 */
public final class RequestUtils {

    private static final Pattern IPV4_LITERAL = Pattern.compile(
            "^(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)"
                    + "(\\.(25[0-5]|2[0-4]\\d|1\\d\\d|[1-9]?\\d)){3}$"
    );
    private static final Pattern IPV6_LITERAL =
            Pattern.compile("^[0-9a-fA-F:.]*:[0-9a-fA-F:.]*$");

    private RequestUtils() {
        throw new UnsupportedOperationException("Utility class cannot be instantiated");
    }

    /**
     * Gets the client IP address from the request, considering proxy headers.
     */
    public static String getClientIpAddress(HttpServletRequest request) {
        if (isNull(request)) {
            return null;
        }

        // Check proxy headers only when the request comes from a trusted proxy
        if (isTrustedProxyAddress(request.getRemoteAddr())) {
            String clientIp = resolveClientIp(
                    request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR)
            );
            if (!DataUtils.isNullOrBlank(clientIp)) {
                return clientIp;
            }

            String xRealIp = request.getHeader(HttpConstants.HEADER_X_REAL_IP);
            if (!DataUtils.isNullOrBlank(xRealIp)) {
                return xRealIp.trim();
            }
        }

        // Fall back to remote address
        return request.getRemoteAddr();
    }

    /**
     * Extracts the Bearer token from the Authorization header.
     * Returns null if no Bearer token is present.
     */
    public static String extractBearerToken(HttpServletRequest request) {
        if (isNull(request)) {
            return null;
        }

        String authHeader = request.getHeader(HttpConstants.HEADER_AUTHORIZATION);
        return extractBearerToken(authHeader);
    }

    /**
     * Extracts the Bearer token from an Authorization header value.
     * Returns null if no Bearer token is present.
     */
    public static String extractBearerToken(String authHeader) {
        if (DataUtils.isNullOrBlank(authHeader)) {
            return null;
        }

        if (authHeader.toLowerCase(Locale.ROOT).startsWith("bearer ")) {
            return nonBlankOrNull(authHeader.substring(7).trim());
        }

        return null;
    }

    /**
     * Extracts the Basic auth credentials from the Authorization header.
     * Returns null if no Basic auth is present.
     */
    public static String extractBasicAuth(HttpServletRequest request) {
        if (isNull(request)) {
            return null;
        }

        String authHeader = request.getHeader(HttpConstants.HEADER_AUTHORIZATION);
        if (DataUtils.isNullOrBlank(authHeader)) {
            return null;
        }

        if (authHeader.toLowerCase(Locale.ROOT).startsWith("basic ")) {
            return nonBlankOrNull(authHeader.substring(6).trim());
        }

        return null;
    }

    /**
     * Gets the request URI without the context path.
     */
    public static String getRequestPath(HttpServletRequest request) {
        if (isNull(request)) {
            return null;
        }

        String uri = request.getRequestURI();
        String contextPath = request.getContextPath();

        if (nonNull(contextPath)
                && !contextPath.isEmpty()
                && (uri.equals(contextPath) || uri.startsWith(contextPath + "/"))) {
            return uri.substring(contextPath.length());
        }

        return uri;
    }

    /**
     * Gets the full request URL including query string.
     */
    public static String getFullRequestUrl(HttpServletRequest request) {
        if (isNull(request)) {
            return null;
        }

        StringBuffer url = request.getRequestURL();
        String queryString = request.getQueryString();

        if (nonNull(queryString) && !queryString.isEmpty()) {
            url.append("?").append(queryString);
        }

        return url.toString();
    }

    /**
     * Checks if the request is an AJAX/XHR request.
     */
    public static boolean isAjaxRequest(HttpServletRequest request) {
        if (isNull(request)) {
            return false;
        }

        String xRequestedWith = request.getHeader("X-Requested-With");
        return "XMLHttpRequest".equalsIgnoreCase(xRequestedWith);
    }

    /**
     * Gets the User-Agent header from the request.
     */
    public static String getUserAgent(HttpServletRequest request) {
        if (isNull(request)) {
            return null;
        }
        return request.getHeader(HttpConstants.HEADER_USER_AGENT);
    }

    /**
     * Gets a header value or returns a default if not present.
     */
    public static String getHeaderOrDefault(HttpServletRequest request, String headerName, String defaultValue) {
        if (isNull(request)) {
            return defaultValue;
        }
        String value = request.getHeader(headerName);
        return DataUtils.isNullOrBlank(value) ? defaultValue : value;
    }

    static boolean isTrustedProxyAddress(String remoteAddr) {
        if (DataUtils.isNullOrBlank(remoteAddr)) {
            return false;
        }
        try {
            InetAddress address = InetAddress.getByName(remoteAddr.trim());
            return address.isLoopbackAddress()
                    || address.isSiteLocalAddress()
                    || address.isLinkLocalAddress()
                    || isUniqueLocalIpv6(address);
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private static boolean isUniqueLocalIpv6(InetAddress address) {
        if (!(address instanceof Inet6Address)) {
            return false;
        }
        byte[] bytes = address.getAddress();
        return (bytes[0] & 0xFE) == 0xFC;
    }

    private static String resolveClientIp(String headerValue) {
        if (DataUtils.isNullOrBlank(headerValue)) {
            return null;
        }
        String fallback = null;
        String[] parts = headerValue.split(",");
        for (int i = parts.length - 1; i >= 0; i--) {
            String candidate = parts[i].trim();
            if (candidate.isEmpty() || !isIpLiteral(candidate)) {
                continue;
            }
            if (!isTrustedProxyAddress(candidate)) {
                return candidate;
            }
            fallback = candidate;
        }
        return fallback;
    }

    private static boolean isIpLiteral(String value) {
        if (IPV4_LITERAL.matcher(value).matches()) {
            return true;
        }
        if (!IPV6_LITERAL.matcher(value).matches()) {
            return false;
        }
        try {
            InetAddress.getByName(value);
            return true;
        } catch (UnknownHostException e) {
            return false;
        }
    }

    private static String nonBlankOrNull(String value) {
        if (value.isEmpty()) {
            return null;
        }
        return value;
    }
}
