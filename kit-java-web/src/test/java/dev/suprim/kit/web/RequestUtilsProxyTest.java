package dev.suprim.kit.web;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RequestUtilsProxyTest {

    @Test
    void getClientIpAddress_shouldReturnNullForNullRequest() {
        assertNull(RequestUtils.getClientIpAddress(null));
    }

    @Test
    void getClientIpAddress_shouldReturnXForwardedForFromTrustedProxy() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR)).thenReturn("192.168.1.1, 10.0.0.1");

        assertEquals("192.168.1.1", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_shouldReturnXRealIpFromTrustedProxy() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR)).thenReturn(null);
        when(request.getHeader(HttpConstants.HEADER_X_REAL_IP)).thenReturn("  10.0.0.5  ");

        assertEquals("10.0.0.5", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_shouldIgnoreProxyHeadersFromUntrustedClient() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("203.0.113.9");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR)).thenReturn("198.51.100.1");
        when(request.getHeader(HttpConstants.HEADER_X_REAL_IP)).thenReturn("198.51.100.2");

        assertEquals("203.0.113.9", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_shouldSkipBlankForwardedForEntry() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR)).thenReturn(" , ");
        when(request.getHeader(HttpConstants.HEADER_X_REAL_IP)).thenReturn("10.1.1.1");

        assertEquals("10.1.1.1", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_ignoresSpoofedLeftForwardedForEntry() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR))
                .thenReturn("1.2.3.4, 203.0.113.5");

        assertEquals("203.0.113.5", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_skipsTrustedProxyChain() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR))
                .thenReturn("203.0.113.5, 10.0.0.2, 10.0.0.1");

        assertEquals("203.0.113.5", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_validatesForwardedForIpLiterals() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR))
                .thenReturn("203.0.113.5, not-an-ip, 999.999.999.999, cafe");

        assertEquals("203.0.113.5", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_handlesIpv6ForwardedForEntry() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("10.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR))
                .thenReturn("203.0.113.5, fd00::1");

        assertEquals("203.0.113.5", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void getClientIpAddress_shouldFallbackToRemoteAddr() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        when(request.getHeader(HttpConstants.HEADER_X_FORWARDED_FOR)).thenReturn(null);
        when(request.getHeader(HttpConstants.HEADER_X_REAL_IP)).thenReturn(null);

        assertEquals("127.0.0.1", RequestUtils.getClientIpAddress(request));
    }

    @Test
    void isTrustedProxyAddress_recognizesLoopbackPrivateAndUniqueLocalIpv6() {
        assertTrue(RequestUtils.isTrustedProxyAddress("127.0.0.1"));
        assertTrue(RequestUtils.isTrustedProxyAddress("10.0.0.1"));
        assertTrue(RequestUtils.isTrustedProxyAddress("192.168.1.1"));
        assertTrue(RequestUtils.isTrustedProxyAddress("169.254.1.1"));
        assertTrue(RequestUtils.isTrustedProxyAddress("fd00::1"));
    }

    @Test
    void isTrustedProxyAddress_rejectsPublicAndInvalidAddresses() {
        assertFalse(RequestUtils.isTrustedProxyAddress("203.0.113.9"));
        assertFalse(RequestUtils.isTrustedProxyAddress("2001:db8::1"));
        assertFalse(RequestUtils.isTrustedProxyAddress("not-an-ip"));
        assertFalse(RequestUtils.isTrustedProxyAddress(null));
    }
}
