package dev.suprim.kit.web;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RequestUtilsTest {

    @Test
    void extractBearerToken_shouldExtractToken() {
        assertEquals("abc123", RequestUtils.extractBearerToken("Bearer abc123"));
    }

    @Test
    void extractBearerToken_shouldHandleCaseInsensitive() {
        assertEquals("ABC123", RequestUtils.extractBearerToken("bearer ABC123"));
    }

    @Test
    void extractBearerToken_shouldReturnNullForNull() {
        assertNull(RequestUtils.extractBearerToken((String) null));
    }

    @Test
    void extractBearerToken_shouldReturnNullForEmpty() {
        assertNull(RequestUtils.extractBearerToken(""));
    }

    @Test
    void extractBearerToken_shouldReturnNullForBlank() {
        assertNull(RequestUtils.extractBearerToken("   "));
    }

    @Test
    void extractBearerToken_shouldReturnNullForNonBearer() {
        assertNull(RequestUtils.extractBearerToken("Basic abc123"));
    }

    @Test
    void extractBearerToken_shouldTrimToken() {
        assertEquals("abc123", RequestUtils.extractBearerToken("Bearer   abc123  "));
    }

    @Test
    void extractBearerToken_shouldReturnNullForBlankToken() {
        assertNull(RequestUtils.extractBearerToken("Bearer   "));
    }

    @Test
    void extractBearerToken_fromRequest_shouldExtractToken() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(HttpConstants.HEADER_AUTHORIZATION)).thenReturn("Bearer token123");

        assertEquals("token123", RequestUtils.extractBearerToken(request));
    }

    @Test
    void extractBearerToken_fromRequest_shouldReturnNullForNullRequest() {
        assertNull(RequestUtils.extractBearerToken((HttpServletRequest) null));
    }

    @Test
    void extractBasicAuth_shouldExtractCredentials() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(HttpConstants.HEADER_AUTHORIZATION)).thenReturn("Basic dXNlcjpwYXNz");

        assertEquals("dXNlcjpwYXNz", RequestUtils.extractBasicAuth(request));
    }

    @Test
    void extractBasicAuth_shouldReturnNullForNullRequest() {
        assertNull(RequestUtils.extractBasicAuth(null));
    }

    @Test
    void extractBasicAuth_shouldReturnNullForNullHeader() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(HttpConstants.HEADER_AUTHORIZATION)).thenReturn(null);

        assertNull(RequestUtils.extractBasicAuth(request));
    }

    @Test
    void extractBasicAuth_shouldReturnNullForNonBasic() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(HttpConstants.HEADER_AUTHORIZATION)).thenReturn("Bearer token");

        assertNull(RequestUtils.extractBasicAuth(request));
    }

    @Test
    void extractBasicAuth_shouldReturnNullForBlankCredentials() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader(HttpConstants.HEADER_AUTHORIZATION)).thenReturn("Basic   ");

        assertNull(RequestUtils.extractBasicAuth(request));
    }
}
