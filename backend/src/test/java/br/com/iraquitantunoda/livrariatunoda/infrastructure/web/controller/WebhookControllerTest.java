package br.com.iraquitantunoda.livrariatunoda.infrastructure.web.controller;

import br.com.iraquitantunoda.livrariatunoda.application.usecase.ProcessMercadoPagoWebhookUseCase;
import br.com.iraquitantunoda.livrariatunoda.domain.exception.ResourceNotFoundException;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.dto.MercadoPagoWebhookEvent;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
@DisplayName("WebhookController - Contenção de dados")
class WebhookControllerTest {

    private static final String PAYLOAD_MARKER = "SYNTHETIC-WEBHOOK-PAYLOAD-MARKER-4c7e";
    private static final String ERROR_MARKER = "SYNTHETIC-WEBHOOK-ERROR-MARKER-1f9a";

    @Mock
    private ProcessMercadoPagoWebhookUseCase processMercadoPagoWebhookUseCase;

    @Test
    @DisplayName("Deve processar webhook sem registrar campos do payload")
    void shouldProcessPaymentEventWithoutLoggingPayload() {
        var controller = new WebhookController(processMercadoPagoWebhookUseCase);
        var event = paymentEvent(PAYLOAD_MARKER);

        try (var logs = new LogCapture(WebhookController.class, Level.TRACE)) {
            var response = controller.handleMercadoPagoWebhook(event, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            verify(processMercadoPagoWebhookUseCase).execute(PAYLOAD_MARKER);
            assertTrue(logs.contains("Webhook processado com sucesso"));
            logs.assertNoSensitiveMarkers(PAYLOAD_MARKER);
        }
    }

    @Test
    @DisplayName("Deve ignorar evento não-pagamento sem registrar o payload")
    void shouldIgnoreNonPaymentEventWithoutLoggingPayload() {
        var controller = new WebhookController(processMercadoPagoWebhookUseCase);
        var event = new MercadoPagoWebhookEvent(
            1L,
            true,
            PAYLOAD_MARKER,
            PAYLOAD_MARKER,
            1L,
            PAYLOAD_MARKER,
            PAYLOAD_MARKER,
            new MercadoPagoWebhookEvent.Data(PAYLOAD_MARKER)
        );

        try (var logs = new LogCapture(WebhookController.class, Level.TRACE)) {
            var response = controller.handleMercadoPagoWebhook(event, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(logs.contains("Evento ignorado"));
            logs.assertNoSensitiveMarkers(PAYLOAD_MARKER);
        }
    }

    @Test
    @DisplayName("Deve ocultar detalhes da exceção ao processar webhook")
    void shouldHideExceptionDetailsOnProcessingFailure() {
        var controller = new WebhookController(processMercadoPagoWebhookUseCase);
        var event = paymentEvent(PAYLOAD_MARKER);
        doThrow(new ResourceNotFoundException(ERROR_MARKER))
            .when(processMercadoPagoWebhookUseCase).execute(PAYLOAD_MARKER);

        try (var logs = new LogCapture(WebhookController.class, Level.TRACE)) {
            var response = controller.handleMercadoPagoWebhook(event, null, null);

            assertEquals(HttpStatus.OK, response.getStatusCode());
            assertTrue(logs.contains("ResourceNotFoundException"));
            logs.assertNoSensitiveMarkers(PAYLOAD_MARKER, ERROR_MARKER);
        }
    }

    private MercadoPagoWebhookEvent paymentEvent(String payloadMarker) {
        return new MercadoPagoWebhookEvent(
            1L,
            true,
            "payment",
            payloadMarker,
            1L,
            payloadMarker,
            payloadMarker,
            new MercadoPagoWebhookEvent.Data(payloadMarker)
        );
    }
}
