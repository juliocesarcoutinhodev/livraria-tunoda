package br.com.iraquitantunoda.livrariatunoda.infrastructure.email;

import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.EmailMessage;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MockEmailService - Contenção de dados")
class MockEmailServiceTest {

    private static final String EMAIL_MARKER = "synthetic-email-marker@example.test";
    private static final String SUBJECT_MARKER = "SYNTHETIC-SUBJECT-MARKER-1a2b";
    private static final String BODY_MARKER = "SYNTHETIC-BODY-MARKER-3c4d";

    private final MockEmailService service = new MockEmailService();

    @Test
    @DisplayName("Deve registrar apenas o formato sem conteúdo do email")
    void shouldNotLogEmailContent() {
        var message = EmailMessage.ofText(EMAIL_MARKER, SUBJECT_MARKER, BODY_MARKER);

        try (var logs = new LogCapture(MockEmailService.class, Level.TRACE)) {
            assertDoesNotThrow(() -> service.send(message));

            assertTrue(logs.contains("Email mock enviado. Formato: TEXTO"));
            logs.assertNoSensitiveMarkers(EMAIL_MARKER, SUBJECT_MARKER, BODY_MARKER);
        }
    }
}
