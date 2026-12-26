package br.com.iraquitantunoda.livrariatunoda.infrastructure.config.logging;

import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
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
        request.addHeader("X-Request-ID", "5c95ffbb-42e6-4cfe-b48f-20f91269a938");
        var captured = new String[1];
        FilterChain chain = (req, res) -> captured[0] = MDC.get("requestId");

        filter.doFilter(request, new MockHttpServletResponse(), chain);

        assertEquals("5c95ffbb-42e6-4cfe-b48f-20f91269a938", captured[0]);
        assertNull(MDC.get("requestId"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"SYNTHETIC-REQUEST-ID-MARKER\nFORGED-LINE", "SYNTHETIC-REQUEST-ID-MARKER", "12345678901"})
    @DisplayName("Deve substituir requestId fora do formato UUID")
    void shouldReplaceUnsafeRequestId(String unsafe) throws Exception {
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
