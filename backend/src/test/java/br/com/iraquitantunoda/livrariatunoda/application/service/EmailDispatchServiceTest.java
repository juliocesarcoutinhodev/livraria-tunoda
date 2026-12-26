package br.com.iraquitantunoda.livrariatunoda.application.service;

import br.com.iraquitantunoda.livrariatunoda.domain.exception.EmailSendException;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.EmailMessage;
import br.com.iraquitantunoda.livrariatunoda.domain.service.EmailSender;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;

@DisplayName("EmailDispatchService - Contenção de dados")
class EmailDispatchServiceTest {

    private static final String EMAIL_MARKER = "synthetic-dispatch-marker@example.test";
    private static final String SUBJECT_MARKER = "SYNTHETIC-DISPATCH-SUBJECT-5b6e";
    private static final String BODY_MARKER = "SYNTHETIC-DISPATCH-BODY-8d3a";
    private static final String ERROR_MARKER = "SYNTHETIC-DISPATCH-ERROR-2f4c";

    @Test
    @DisplayName("Deve ocultar conteúdo do email e detalhes da exceção em falha assíncrona")
    void shouldLogOnlyExceptionClassOnAsyncFailure() {
        var emailSender = mock(EmailSender.class);
        var message = EmailMessage.ofText(EMAIL_MARKER, SUBJECT_MARKER, BODY_MARKER);
        doThrow(new EmailSendException("Falha", new RuntimeException(ERROR_MARKER)))
            .when(emailSender).send(message);

        var service = new EmailDispatchService(emailSender);

        try (var logs = new LogCapture(EmailDispatchService.class, Level.TRACE)) {
            service.sendAsync(message);

            assertTrue(logs.awaitContains("Erro ao enviar email. Error: EmailSendException", 2000));
            logs.assertNoSensitiveMarkers(EMAIL_MARKER, SUBJECT_MARKER, BODY_MARKER, ERROR_MARKER);
        } finally {
            service.shutdown();
        }
    }
}
