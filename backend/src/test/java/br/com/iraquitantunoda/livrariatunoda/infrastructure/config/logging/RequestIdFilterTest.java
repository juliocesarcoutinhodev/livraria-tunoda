package br.com.iraquitantunoda.livrariatunoda.infrastructure.config.logging;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("RequestIdFilter - Contenção de dados")
class RequestIdFilterTest {

    private static final String UUID_PATTERN =
        "[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}";

    private final RequestIdFilter filter = new RequestIdFilter();

    @Test
    @DisplayName("Deve preservar requestId seguro no MDC e limpar ao final")
    void shouldKeepSafeRequestIdAndClearMdc() throws Exception {
        var request = new MockHttpServletRequest();
        request.addHeader("X-Request-ID", "synthetic-request-123");
        var captured = new String[1];
        FilterChain chain = (req, res) -> captured[0] = MDC.get("requestId");

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        assertEquals("synthetic-request-123", captured[0]);
        assertNull(MDC.get("requestId"));
    }

    @Test
    @DisplayName("Deve substituir requestId com caracteres inseguros por UUID")
    void shouldReplaceUnsafeRequestId() throws Exception {
        var unsafe = "SYNTHETIC-REQUEST-ID-MARKER\nFORGED-LINE";
        var request = new MockHttpServletRequest();
        request.addHeader("X-Request-ID", unsafe);
        var captured = new String[1];
        FilterChain chain = (req, res) -> captured[0] = MDC.get("requestId");

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        assertNotEquals(unsafe, captured[0]);
        assertFalse(captured[0].contains("SYNTHETIC-REQUEST-ID-MARKER"));
        assertTrue(captured[0].matches(UUID_PATTERN));
        assertNull(MDC.get("requestId"));
    }
}
