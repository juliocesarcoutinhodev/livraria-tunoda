package br.com.iraquitantunoda.livrariatunoda.infrastructure.email;

import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.EmailMessage;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.mail.MailProperties;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.beans.factory.ObjectProvider;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@DisplayName("GmailEmailService - Contenção de dados")
class GmailEmailServiceTest {

    private static final String FROM_MARKER = "synthetic-from-marker@example.test";
    private static final String TO_MARKER = "synthetic-to-marker@example.test";
    private static final String SUBJECT_MARKER = "SYNTHETIC-GMAIL-SUBJECT-MARKER-7e2f";
    private static final String BODY_MARKER = "SYNTHETIC-GMAIL-BODY-MARKER-4a9c";

    @Test
    @DisplayName("Deve enviar email sem registrar destinatário, assunto ou corpo")
    @SuppressWarnings("unchecked")
    void shouldSendEmailWithoutLoggingContent() throws Exception {
        var mailSender = mock(JavaMailSender.class);
        var mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        ObjectProvider<JavaMailSender> provider = mock(ObjectProvider.class);
        when(provider.getObject()).thenReturn(mailSender);

        var properties = new MailProperties();
        properties.setUsername(FROM_MARKER);
        var service = new GmailEmailService(provider, properties);
        var message = EmailMessage.ofText(TO_MARKER, SUBJECT_MARKER, BODY_MARKER);

        try (var logs = new LogCapture(GmailEmailService.class, Level.TRACE)) {
            service.send(message);

            assertTrue(logs.contains("Email enviado com sucesso"));
            logs.assertNoSensitiveMarkers(FROM_MARKER, TO_MARKER, SUBJECT_MARKER, BODY_MARKER);
        }

        verify(mailSender).send(mimeMessage);
        assertEquals(SUBJECT_MARKER, mimeMessage.getSubject());
        assertEquals(TO_MARKER, mimeMessage.getAllRecipients()[0].toString());
    }
}
