package br.com.iraquitantunoda.livrariatunoda.application.usecase;

import br.com.iraquitantunoda.livrariatunoda.application.dto.SendTestEmailRequest;
import br.com.iraquitantunoda.livrariatunoda.application.service.EmailDispatchService;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.EmailMessage;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

@DisplayName("SendTestEmailUseCase - Contenção de dados")
class SendTestEmailUseCaseTest {

    private static final String EMAIL_MARKER = "synthetic-test-marker@example.test";
    private static final String SUBJECT_MARKER = "SYNTHETIC-SEND-TEST-SUBJECT-9a7c";
    private static final String BODY_MARKER = "SYNTHETIC-SEND-TEST-BODY-1e6b";

    @Test
    @DisplayName("Deve enfileirar email sem registrar destinatário, assunto ou corpo")
    void shouldQueueEmailWithoutLoggingContent() {
        var dispatchService = mock(EmailDispatchService.class);
        var useCase = new SendTestEmailUseCase(dispatchService);
        var request = new SendTestEmailRequest(EMAIL_MARKER, SUBJECT_MARKER, BODY_MARKER);

        try (var logs = new LogCapture(SendTestEmailUseCase.class, Level.TRACE)) {
            var response = useCase.execute(request);

            assertEquals("QUEUED", response.status());
            assertTrue(logs.contains("Solicitado envio de email de teste"));
            logs.assertNoSensitiveMarkers(EMAIL_MARKER, SUBJECT_MARKER, BODY_MARKER);
        }

        var captor = ArgumentCaptor.forClass(EmailMessage.class);
        verify(dispatchService).sendAsync(captor.capture());
        assertEquals(EMAIL_MARKER, captor.getValue().getTo().getValue());
        assertEquals(SUBJECT_MARKER, captor.getValue().getSubject());
        assertEquals(BODY_MARKER, captor.getValue().getBody());
    }
}
