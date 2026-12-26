package br.com.iraquitantunoda.livrariatunoda.infrastructure.security;

import br.com.iraquitantunoda.livrariatunoda.domain.model.User;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Email;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.config.SecurityProperties;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("JwtServiceImpl - Contenção de dados")
class JwtServiceImplTest {

    private static final String EMAIL_MARKER = "synthetic-jwt-marker@example.test";
    private static final String SECRET_MARKER =
        "SYNTHETIC-JWT-SECRET-MARKER-0123456789abcdef0123456789abcdef";
    private static final String INVALID_TOKEN_MARKER = "SYNTHETIC-INVALID-JWT-MARKER-6d2b";

    private JwtServiceImpl jwtService;
    private User user;

    @BeforeEach
    void setUp() {
        var properties = new SecurityProperties();
        properties.getJwt().setSecret(SECRET_MARKER);
        properties.getJwt().setExpiration(3600);
        jwtService = new JwtServiceImpl(properties);
        user = User.create("Admin", Email.of(EMAIL_MARKER), "synthetic-stored-hash");
    }

    @Test
    @DisplayName("Deve gerar token sem registrar email, segredo ou token")
    void shouldGenerateTokenWithoutLoggingSensitiveValues() {
        try (var logs = new LogCapture(JwtServiceImpl.class, Level.TRACE)) {
            var token = jwtService.generateAccessToken(user);

            assertNotNull(token);
            assertEquals(EMAIL_MARKER, jwtService.extractEmail(token));
            assertTrue(logs.contains("Gerando access token"));
            logs.assertNoSensitiveMarkers(EMAIL_MARKER, SECRET_MARKER, token);
        }
    }

    @Test
    @DisplayName("Deve ocultar token inválido e detalhes internos ao validar")
    void shouldNotLogInvalidTokenOrJwtExceptionMessage() {
        try (var logs = new LogCapture(JwtServiceImpl.class, Level.TRACE)) {
            assertFalse(jwtService.validateToken(INVALID_TOKEN_MARKER));

            assertTrue(logs.contains("Token invalido"));
            assertTrue(logs.contains("MalformedJwtException"));
            logs.assertNoSensitiveMarkers(INVALID_TOKEN_MARKER, EMAIL_MARKER, SECRET_MARKER);
        }
    }
}
