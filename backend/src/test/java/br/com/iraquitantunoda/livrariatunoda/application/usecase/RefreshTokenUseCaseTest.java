package br.com.iraquitantunoda.livrariatunoda.application.usecase;

import br.com.iraquitantunoda.livrariatunoda.application.dto.RefreshTokenRequest;
import br.com.iraquitantunoda.livrariatunoda.domain.exception.BusinessException;
import br.com.iraquitantunoda.livrariatunoda.domain.model.RefreshToken;
import br.com.iraquitantunoda.livrariatunoda.domain.model.RefreshTokenId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.User;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Email;
import br.com.iraquitantunoda.livrariatunoda.domain.repository.RefreshTokenRepository;
import br.com.iraquitantunoda.livrariatunoda.domain.repository.UserRepository;
import br.com.iraquitantunoda.livrariatunoda.domain.service.JwtService;
import br.com.iraquitantunoda.livrariatunoda.domain.service.TokenHashService;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.config.SecurityProperties;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RefreshTokenUseCase - Contenção de dados")
class RefreshTokenUseCaseTest {

    private static final String EMAIL_MARKER = "synthetic-refresh-marker@example.test";
    private static final String RAW_TOKEN_MARKER = "SYNTHETIC-REFRESH-TOKEN-MARKER-9e3f";
    private static final String HASH_MARKER = "SYNTHETIC-REFRESH-HASH-MARKER-2c7d";
    private static final String NEW_HASH_MARKER = "SYNTHETIC-NEW-HASH-MARKER-5a1b";
    private static final String ACCESS_TOKEN_MARKER = "SYNTHETIC-NEW-ACCESS-TOKEN-MARKER-8f4e";

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private TokenHashService tokenHashService;

    private RefreshTokenUseCase useCase;
    private User user;

    @BeforeEach
    void setUp() {
        var securityProperties = new SecurityProperties();
        securityProperties.getJwt().setExpiration(3600);
        securityProperties.getRefreshToken().setExpirationDays(7);
        useCase = new RefreshTokenUseCase(
            refreshTokenRepository,
            userRepository,
            jwtService,
            tokenHashService,
            securityProperties
        );
        user = User.create("Admin", Email.of(EMAIL_MARKER), "synthetic-stored-hash");
    }

    @Test
    @DisplayName("Deve renovar tokens sem registrar token, hash ou email")
    void shouldRenewTokensWithoutLoggingSensitiveValues() {
        var oldToken = activeToken(user.getId());
        when(tokenHashService.hashToken(anyString())).thenReturn(HASH_MARKER, NEW_HASH_MARKER);
        when(refreshTokenRepository.findByTokenHash(HASH_MARKER)).thenReturn(Optional.of(oldToken));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));
        when(jwtService.generateAccessToken(user)).thenReturn(ACCESS_TOKEN_MARKER);
        when(refreshTokenRepository.save(any(RefreshToken.class)))
            .thenAnswer(invocation -> invocation.getArgument(0));

        try (var logs = new LogCapture(RefreshTokenUseCase.class, Level.TRACE)) {
            var response = useCase.execute(new RefreshTokenRequest(RAW_TOKEN_MARKER));

            assertEquals(ACCESS_TOKEN_MARKER, response.accessToken());
            assertNotNull(response.refreshToken());
            assertTrue(logs.contains("Tokens renovados com sucesso"));
            logs.assertNoSensitiveMarkers(
                EMAIL_MARKER,
                RAW_TOKEN_MARKER,
                HASH_MARKER,
                NEW_HASH_MARKER,
                ACCESS_TOKEN_MARKER,
                response.refreshToken()
            );
        }

        var captor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository, times(2)).save(captor.capture());
        List<RefreshToken> savedTokens = captor.getAllValues();
        assertEquals(RAW_TOKEN_MARKER, savedTokens.get(0).getToken());
        assertTrue(savedTokens.get(0).isRevoked());
        assertEquals(NEW_HASH_MARKER, savedTokens.get(1).getTokenHash());
    }

    @Test
    @DisplayName("Deve ocultar token recebido quando não encontrado")
    void shouldNotLogRawTokenWhenNotFound() {
        when(tokenHashService.hashToken(RAW_TOKEN_MARKER)).thenReturn(HASH_MARKER);
        when(refreshTokenRepository.findByTokenHash(HASH_MARKER)).thenReturn(Optional.empty());

        try (var logs = new LogCapture(RefreshTokenUseCase.class, Level.TRACE)) {
            var exception = assertThrows(BusinessException.class,
                () -> useCase.execute(new RefreshTokenRequest(RAW_TOKEN_MARKER)));

            assertEquals("Refresh token invalido", exception.getMessage());
            assertTrue(logs.contains("refresh token invalido"));
            logs.assertNoSensitiveMarkers(RAW_TOKEN_MARKER, HASH_MARKER, EMAIL_MARKER);
        }
    }

    @Test
    @DisplayName("Deve ocultar email e token ao detectar reuso de token revogado")
    void shouldNotLogTokenOrEmailOnReuseDetection() {
        var revokedToken = RefreshToken.reconstitute(
            RefreshTokenId.generate(),
            user.getId(),
            RAW_TOKEN_MARKER,
            HASH_MARKER,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(1),
            true
        );
        when(tokenHashService.hashToken(RAW_TOKEN_MARKER)).thenReturn(HASH_MARKER);
        when(refreshTokenRepository.findByTokenHash(HASH_MARKER)).thenReturn(Optional.of(revokedToken));

        try (var logs = new LogCapture(RefreshTokenUseCase.class, Level.TRACE)) {
            var exception = assertThrows(BusinessException.class,
                () -> useCase.execute(new RefreshTokenRequest(RAW_TOKEN_MARKER)));

            assertTrue(exception.getMessage().contains("Token invalido"));
            assertTrue(logs.contains("ALERTA DE SEGURANCA"));
            logs.assertNoSensitiveMarkers(RAW_TOKEN_MARKER, HASH_MARKER, EMAIL_MARKER);
        }

        verify(refreshTokenRepository).revokeAllUserTokens(user.getId());
    }

    @Test
    @DisplayName("Deve registrar identificador do usuário, não email, quando bloqueado")
    void shouldLogUserIdInsteadOfEmailWhenUserBlocked() {
        user.block();
        var token = activeToken(user.getId());
        when(tokenHashService.hashToken(RAW_TOKEN_MARKER)).thenReturn(HASH_MARKER);
        when(refreshTokenRepository.findByTokenHash(HASH_MARKER)).thenReturn(Optional.of(token));
        when(userRepository.findById(user.getId())).thenReturn(Optional.of(user));

        try (var logs = new LogCapture(RefreshTokenUseCase.class, Level.TRACE)) {
            var exception = assertThrows(BusinessException.class,
                () -> useCase.execute(new RefreshTokenRequest(RAW_TOKEN_MARKER)));

            assertTrue(exception.getMessage().contains("Usuario bloqueado"));
            assertTrue(logs.contains(user.getId().getValue()));
            assertFalse(logs.contains(EMAIL_MARKER));
            logs.assertNoSensitiveMarkers(RAW_TOKEN_MARKER, HASH_MARKER, EMAIL_MARKER);
        }
    }

    private RefreshToken activeToken(br.com.iraquitantunoda.livrariatunoda.domain.model.UserId userId) {
        return RefreshToken.reconstitute(
            RefreshTokenId.generate(),
            userId,
            RAW_TOKEN_MARKER,
            HASH_MARKER,
            LocalDateTime.now(),
            LocalDateTime.now().plusDays(1),
            false
        );
    }
}
