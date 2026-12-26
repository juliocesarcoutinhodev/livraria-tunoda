package br.com.iraquitantunoda.livrariatunoda.infrastructure.security;

import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Handlers de segurança - Contenção de dados")
class SecurityHandlersTest {

    private static final String ERROR_MARKER = "SYNTHETIC-SECURITY-ERROR-MARKER-1e6c";
    private static final String CORRELATION_ID = "synthetic-correlation-123";

    @AfterEach
    void tearDown() {
        MDC.clear();
    }

    @Test
    @DisplayName("Entry point 401 deve ocultar mensagem interna da exceção")
    void authenticationEntryPointShouldHideExceptionMessage() throws Exception {
        MDC.put("requestId", CORRELATION_ID);
        var handler = new CustomAuthenticationEntryPoint();
        var request = new MockHttpServletRequest("GET", "/api/user/me");
        var response = new MockHttpServletResponse();
        var exception = new BadCredentialsException(ERROR_MARKER);

        try (var logs = new LogCapture(CustomAuthenticationEntryPoint.class, Level.TRACE)) {
            handler.commence(request, response, exception);

            assertTrue(response.getContentAsString().contains("Autenticacao necessaria"));
            assertFalse(response.getContentAsString().contains(ERROR_MARKER));
            assertTrue(logs.contains("BadCredentialsException"));
            assertTrue(logs.contains("/api/user/me"));
            logs.assertNoSensitiveMarkers(ERROR_MARKER);
        }
        assertEquals(401, response.getStatus());
    }

    @Test
    @DisplayName("Handler 403 deve ocultar mensagem interna da exceção")
    void accessDeniedHandlerShouldHideExceptionMessage() throws Exception {
        MDC.put("requestId", CORRELATION_ID);
        var handler = new CustomAccessDeniedHandler();
        var request = new MockHttpServletRequest("GET", "/api/admin/books");
        var response = new MockHttpServletResponse();
        var exception = new AccessDeniedException(ERROR_MARKER);

        try (var logs = new LogCapture(CustomAccessDeniedHandler.class, Level.TRACE)) {
            handler.handle(request, response, exception);

            assertTrue(response.getContentAsString().contains("Acesso negado"));
            assertFalse(response.getContentAsString().contains(ERROR_MARKER));
            assertTrue(logs.contains("AccessDeniedException"));
            assertTrue(logs.contains("/api/admin/books"));
            logs.assertNoSensitiveMarkers(ERROR_MARKER);
        }
        assertEquals(403, response.getStatus());
    }
}
