package br.com.iraquitantunoda.livrariatunoda.infrastructure.security;

import br.com.iraquitantunoda.livrariatunoda.domain.model.User;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Email;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.UserRole;
import br.com.iraquitantunoda.livrariatunoda.domain.service.JwtService;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.service.CookieService;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtAuthenticationFilter - Contenção de dados")
class JwtAuthenticationFilterTest {

    private static final String EMAIL_MARKER = "synthetic-filter-marker@example.test";
    private static final String TOKEN_MARKER = "SYNTHETIC-BEARER-TOKEN-MARKER-3c8d";
    private static final String ERROR_MARKER = "SYNTHETIC-FILTER-ERROR-MARKER-5b7a";

    @Mock
    private JwtService jwtService;

    @Mock
    private CookieService cookieService;

    private JwtAuthenticationFilter filter;

    @BeforeEach
    void setUp() {
        filter = new JwtAuthenticationFilter(jwtService, cookieService);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Deve autenticar via header sem registrar o token")
    void shouldAuthenticateViaHeaderWithoutLoggingToken() throws Exception {
        var user = User.create("Admin", Email.of(EMAIL_MARKER), "synthetic-stored-hash");
        when(jwtService.validateToken(TOKEN_MARKER)).thenReturn(true);
        when(jwtService.extractUserId(TOKEN_MARKER)).thenReturn(user.getId());
        when(jwtService.extractRole(TOKEN_MARKER)).thenReturn(UserRole.ADMIN);

        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + TOKEN_MARKER);
        var called = new boolean[1];
        FilterChain chain = (req, res) -> called[0] = true;

        try (var logs = new LogCapture(JwtAuthenticationFilter.class, Level.TRACE)) {
            filter.doFilter(request, new MockHttpServletResponse(), chain);

            assertTrue(called[0]);
            var authentication = SecurityContextHolder.getContext().getAuthentication();
            assertNotNull(authentication);
            assertEquals(user.getId(), authentication.getPrincipal());
            assertTrue(logs.contains("Token JWT extraido do header Authorization"));
            assertTrue(logs.contains("Usuario autenticado via JWT"));
            logs.assertNoSensitiveMarkers(TOKEN_MARKER, "Bearer", EMAIL_MARKER);
        }
    }

    @Test
    @DisplayName("Deve ocultar token e mensagem da exceção em falha de processamento")
    void shouldHideTokenAndExceptionMessageOnFailure() throws Exception {
        when(jwtService.validateToken(TOKEN_MARKER))
            .thenThrow(new IllegalStateException(ERROR_MARKER));

        var request = new MockHttpServletRequest();
        request.addHeader("Authorization", "Bearer " + TOKEN_MARKER);
        var called = new boolean[1];
        FilterChain chain = (req, res) -> called[0] = true;

        try (var logs = new LogCapture(JwtAuthenticationFilter.class, Level.TRACE)) {
            filter.doFilter(request, new MockHttpServletResponse(), chain);

            assertTrue(called[0]);
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            assertTrue(logs.contains("Erro ao processar token JWT: IllegalStateException"));
            logs.assertNoSensitiveMarkers(TOKEN_MARKER, ERROR_MARKER, EMAIL_MARKER);
        }
    }

    @Test
    @DisplayName("Deve ocultar token extraido do cookie quando invalido")
    void shouldNotLogCookieTokenWhenInvalid() throws Exception {
        when(cookieService.getAccessToken(org.mockito.ArgumentMatchers.any()))
            .thenReturn(Optional.of(TOKEN_MARKER));
        when(jwtService.validateToken(TOKEN_MARKER)).thenReturn(false);

        var request = new MockHttpServletRequest();
        var called = new boolean[1];
        FilterChain chain = (req, res) -> called[0] = true;

        try (var logs = new LogCapture(JwtAuthenticationFilter.class, Level.TRACE)) {
            filter.doFilter(request, new MockHttpServletResponse(), chain);

            assertTrue(called[0]);
            assertNull(SecurityContextHolder.getContext().getAuthentication());
            assertTrue(logs.contains("Token JWT extraido do cookie"));
            assertTrue(logs.contains("Token JWT invalido"));
            logs.assertNoSensitiveMarkers(TOKEN_MARKER, EMAIL_MARKER);
        }
    }
}
