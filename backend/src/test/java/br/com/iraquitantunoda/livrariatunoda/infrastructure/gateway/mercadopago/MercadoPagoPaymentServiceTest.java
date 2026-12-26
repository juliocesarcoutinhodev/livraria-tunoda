package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago;

import br.com.iraquitantunoda.livrariatunoda.domain.model.BookId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.Cart;
import br.com.iraquitantunoda.livrariatunoda.domain.model.CartId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.Order;
import br.com.iraquitantunoda.livrariatunoda.domain.model.Payment;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.CartItem;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Money;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentGateway;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentMethod;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.config.MercadoPagoProperties;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.dto.MercadoPagoPreferenceRequest;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.dto.MercadoPagoPreferenceResponse;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MercadoPagoPaymentService - Contenção de logs")
class MercadoPagoPaymentServiceTest {

    private static final String PAYMENT_URL_MARKER =
        "https://private-payment-link.test/checkout/SYNTHETIC-URL-MARKER-7a3c";

    @Mock
    private MercadoPagoClient client;

    private MercadoPagoProperties properties;
    private MercadoPagoPaymentService service;
    private Order order;
    private Payment payment;

    @BeforeEach
    void setUp() {
        properties = new MercadoPagoProperties();
        properties.setSuccessUrl("https://frontend.test/success");
        properties.setFailureUrl("https://frontend.test/failure");
        properties.setPendingUrl("https://frontend.test/pending");
        properties.setNotificationUrl("https://api.test/webhooks/mercadopago");
        properties.setStatementDescriptor("Livraria Tunoda");
        service = new MercadoPagoPaymentService(client, properties);

        var cart = Cart.create();
        cart.addItem(CartItem.create(
            BookId.generate(),
            "Clean Code",
            1,
            Money.brl(BigDecimal.valueOf(49.90))
        ));
        order = Order.createFromCart(
            cart, "Cliente", "cliente@example.test", "11999999999",
            "Rua A", "123", null, "Centro", "Sao Paulo", "SP", "01000-000"
        );
        payment = Payment.create(order, PaymentMethod.PIX, PaymentGateway.MERCADO_PAGO);
    }

    @Test
    @DisplayName("Deve retornar URL de pagamento sem registrá-la no log")
    void shouldNotLogPaymentUrl() {
        stubPreferenceResponse();

        try (var logs = new LogCapture(MercadoPagoPaymentService.class, Level.TRACE)) {
            var preference = service.createPaymentPreference(order, payment);

            assertEquals(PAYMENT_URL_MARKER, preference.paymentUrl());
            assertEquals("pref-123", preference.id());
            assertTrue(logs.contains("Criando preferência de pagamento"));
            logs.assertNoSensitiveMarkers("pref-123");
            logs.assertNoSensitiveMarkers(PAYMENT_URL_MARKER);
        }
    }

    @Test
    @DisplayName("Deve enviar auto_return approved quando configurado")
    void shouldSendAutoReturnWhenConfigured() {
        properties.setAutoReturn(" approved ");
        stubPreferenceResponse();
        var captor = ArgumentCaptor.forClass(MercadoPagoPreferenceRequest.class);

        service.createPaymentPreference(order, payment);

        verify(client).createPreference(captor.capture());
        assertEquals("approved", captor.getValue().autoReturn());
    }

    @Test
    @DisplayName("Não deve enviar auto_return quando a configuração estiver em branco")
    void shouldNotSendAutoReturnWhenBlank() {
        properties.setAutoReturn("  ");
        stubPreferenceResponse();
        var captor = ArgumentCaptor.forClass(MercadoPagoPreferenceRequest.class);

        service.createPaymentPreference(order, payment);

        verify(client).createPreference(captor.capture());
        assertNull(captor.getValue().autoReturn());
    }

    private void stubPreferenceResponse() {
        var response = new MercadoPagoPreferenceResponse(
            "pref-123",
            PAYMENT_URL_MARKER,
            null,
            payment.getId().getValue(),
            "2026-01-13T15:00:00.000-03:00"
        );
        when(client.createPreference(any())).thenReturn(response);
    }
}
