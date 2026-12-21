package dev.suprim.kit.web;

import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DomainUtilsHostParsingTest {

	@Test
	void parseHostFromUrl_missingHostWithPort_returnsNull() {
		assertNull(DomainUtils.parseHostFromUrl("http://:8080/path"));
	}

	@Test
	void extractDomain_untrustedClient_ignoresXForwardedHost() {
		HttpServletRequest request = mockRequest(
				Map.of(
						"X-Forwarded-Host", "evil.example.com",
						"Origin", "https://origin.example.com"
				),
				"203.0.113.9"
		);

		assertEquals("origin.example.com", DomainUtils.extractDomain(request));
	}

	@Test
	void extractDomain_invalidForwardedHost_fallsThroughToOrigin() {
		HttpServletRequest request = mockRequest(
				Map.of(
						"X-Forwarded-Host", "evil host",
						"Origin", "https://origin.example.com"
				),
				"127.0.0.1"
		);

		assertEquals("origin.example.com", DomainUtils.extractDomain(request));
	}

	@Test
	void extractDomain_allBlankForwardedHost_fallsThroughToOrigin() {
		HttpServletRequest request = mockRequest(
				Map.of(
						"X-Forwarded-Host", " , ",
						"Origin", "https://origin.example.com"
				),
				"127.0.0.1"
		);

		assertEquals("origin.example.com", DomainUtils.extractDomain(request));
	}

	@Test
	void extractDomain_controlCharacterInForwardedHost_fallsThroughToOrigin() {
		HttpServletRequest request = mockRequest(
				Map.of(
						"X-Forwarded-Host", "evil\u0000host",
						"Origin", "https://origin.example.com"
				),
				"127.0.0.1"
		);

		assertEquals("origin.example.com", DomainUtils.extractDomain(request));
	}

    @Test
    void extractDomain_forwardedHostWithPath_fallsThroughToOrigin() {
        HttpServletRequest request = mockRequest(
                Map.of(
                        "X-Forwarded-Host", "evil.example.com/path",
                        "Origin", "https://origin.example.com"
                ),
                "127.0.0.1"
        );

        assertEquals("origin.example.com", DomainUtils.extractDomain(request));
    }

    @Test
    void extractDomain_blankForwardedHostEntry_usesNextEntry() {
		HttpServletRequest request = mockRequest(
				Map.of("X-Forwarded-Host", " , second.example.com"),
				"127.0.0.1"
		);

		assertEquals("second.example.com", DomainUtils.extractDomain(request));
	}

	private HttpServletRequest mockRequest(Map<String, String> headers, String remoteAddr) {
		HttpServletRequest request = mock(HttpServletRequest.class);
		headers.forEach((key, value) -> when(request.getHeader(key)).thenReturn(value));
		when(request.getRemoteAddr()).thenReturn(remoteAddr);
		return request;
	}
}
