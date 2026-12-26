package br.com.iraquitantunoda.livrariatunoda.application.usecase;

import br.com.iraquitantunoda.livrariatunoda.application.dto.LoginRequest;
import br.com.iraquitantunoda.livrariatunoda.domain.exception.BusinessException;
import br.com.iraquitantunoda.livrariatunoda.domain.model.RefreshToken;
import br.com.iraquitantunoda.livrariatunoda.domain.model.User;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Email;
import br.com.iraquitantunoda.livrariatunoda.domain.repository.RefreshTokenRepository;
import br.com.iraquitantunoda.livrariatunoda.domain.repository.UserRepository;
import br.com.iraquitantunoda.livrariatunoda.domain.service.JwtService;
import br.com.iraquitantunoda.livrariatunoda.domain.service.PasswordEncoderService;
import br.com.iraquitantunoda.livrariatunoda.domain.service.TokenHashService;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.config.SecurityProperties;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginUseCase - Contenção de dados")
class LoginUseCaseTest {

    private static final String EMAIL_MARKER = "synthetic-login-marker@example.test";
    private static final String PASSWORD_MARKER = "SYNTHETIC-PASSWORD-MARKER-7d1e";
    private static final String STORED_HASH = "synthetic-stored-hash";
    private static final String ACCESS_TOKEN_MARKER = "SYNTHETIC-ACCESS-TOKEN-MARKER-4b2c";
    private static final String TOKEN_HASH_MARKER = "SYNTHETIC-TOKEN-HASH-MARKER-1a9f";

    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoderService passwordEncoder;

    @Mock
    private TokenHashService tokenHashService;

    private LoginUseCase useCase;
    private User user;

    @BeforeEach
    void setUp() {
        var securityProperties = new SecurityProperties();
        securityProperties.getJwt().setExpiration(3600);
        securityProperties.getRefreshToken().setExpirationDays(7);
        useCase = new LoginUseCase(
            userRepository,
            refreshTokenRepository,
            jwtService,
            passwordEncoder,
            tokenHashService,
            securityProperties
        );
        user = User.create("Admin", Email.of(EMAIL_MARKER), STORED_HASH);
    }

    @Test
    @DisplayName("Deve autenticar sem registrar email, senha ou tokens")
    void shouldAuthenticateWithoutLoggingCredentialsOrTokens() {
        when(userRepository.findByEmail(Email.of(EMAIL_MARKER))).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD_MARKER, STORED_HASH)).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn(ACCESS_TOKEN_MARKER);
        when(tokenHashService.hashToken(anyString())).thenReturn(TOKEN_HASH_MARKER);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        try (var logs = new LogCapture(LoginUseCase.class, Level.TRACE)) {
            var response = useCase.execute(new LoginRequest(EMAIL_MARKER, PASSWORD_MARKER));

            assertEquals(ACCESS_TOKEN_MARKER, response.accessToken());
            assertNotNull(response.refreshToken());
            assertTrue(logs.contains("Login bem-sucedido"));
            logs.assertNoSensitiveMarkers(
                EMAIL_MARKER,
                PASSWORD_MARKER,
                ACCESS_TOKEN_MARKER,
                TOKEN_HASH_MARKER,
                response.refreshToken()
            );
        }

        verify(refreshTokenRepository).revokeAllUserTokens(user.getId());
    }

    @Test
    @DisplayName("Deve ocultar credenciais em tentativa com senha incorreta")
    void shouldNotLogCredentialsOnWrongPassword() {
        when(userRepository.findByEmail(Email.of(EMAIL_MARKER))).thenReturn(Optional.of(user));
        when(passwordEncoder.matches(PASSWORD_MARKER, STORED_HASH)).thenReturn(false);

        try (var logs = new LogCapture(LoginUseCase.class, Level.TRACE)) {
            var exception = assertThrows(BusinessException.class,
                () -> useCase.execute(new LoginRequest(EMAIL_MARKER, PASSWORD_MARKER)));

            assertEquals("Credenciais invalidas", exception.getMessage());
            assertTrue(logs.contains("senha incorreta"));
            logs.assertNoSensitiveMarkers(EMAIL_MARKER, PASSWORD_MARKER, STORED_HASH);
        }
    }

    @Test
    @DisplayName("Deve ocultar email em tentativa com usuario inexistente")
    void shouldNotLogEmailOnUnknownUser() {
        when(userRepository.findByEmail(Email.of(EMAIL_MARKER))).thenReturn(Optional.empty());

        try (var logs = new LogCapture(LoginUseCase.class, Level.TRACE)) {
            var exception = assertThrows(BusinessException.class,
                () -> useCase.execute(new LoginRequest(EMAIL_MARKER, PASSWORD_MARKER)));

            assertEquals("Credenciais invalidas", exception.getMessage());
            assertFalse(logs.contains(EMAIL_MARKER));
            logs.assertNoSensitiveMarkers(EMAIL_MARKER, PASSWORD_MARKER);
        }
    }
}
