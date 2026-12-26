package br.com.iraquitantunoda.livrariatunoda.application.usecase;

import br.com.iraquitantunoda.livrariatunoda.application.dto.PaymentResponse;
import br.com.iraquitantunoda.livrariatunoda.application.mapper.PaymentDTOMapper;
import br.com.iraquitantunoda.livrariatunoda.application.service.PaymentGatewayServiceFactory;
import br.com.iraquitantunoda.livrariatunoda.domain.model.BookId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.Cart;
import br.com.iraquitantunoda.livrariatunoda.domain.model.Order;
import br.com.iraquitantunoda.livrariatunoda.domain.model.Payment;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.CartItem;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Money;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentGateway;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentMethod;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentStatus;
import br.com.iraquitantunoda.livrariatunoda.domain.repository.OrderRepository;
import br.com.iraquitantunoda.livrariatunoda.domain.repository.PaymentRepository;
import br.com.iraquitantunoda.livrariatunoda.domain.service.PaymentGatewayService;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProcessPaymentUseCase - Contenção de logs")
class ProcessPaymentUseCaseTest {

    private static final String PAYMENT_URL_MARKER =
        "https://private-payment-link.test/checkout/SYNTHETIC-PROCESS-URL-5f9b";

    @Mock
    private PaymentRepository paymentRepository;

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private PaymentGatewayServiceFactory gatewayFactory;

    @Mock
    private PaymentGatewayService gatewayService;

    @Mock
    private PaymentDTOMapper paymentDTOMapper;

    private ProcessPaymentUseCase useCase;
    private Order order;
    private Payment payment;

    @BeforeEach
    void setUp() {
        useCase = new ProcessPaymentUseCase(
            paymentRepository,
            orderRepository,
            gatewayFactory,
            paymentDTOMapper
        );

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
        when(paymentRepository.findById(payment.getId())).thenReturn(Optional.of(payment));
        when(orderRepository.findById(order.getId())).thenReturn(Optional.of(order));
        when(gatewayFactory.getService(PaymentGateway.MERCADO_PAGO)).thenReturn(gatewayService);
        when(gatewayService.createPaymentPreference(order, payment)).thenReturn(
            new PaymentGatewayService.PaymentPreference(
                "pref-123",
                PAYMENT_URL_MARKER,
                payment.getId().getValue()
            )
        );
        when(paymentRepository.save(any(Payment.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(paymentDTOMapper.toResponse(any(Payment.class))).thenReturn(new PaymentResponse(
            payment.getId().getValue(),
            order.getId().getValue(),
            BigDecimal.valueOf(49.90),
            "BRL",
            PaymentMethod.PIX,
            PaymentStatus.PENDING,
            PaymentGateway.MERCADO_PAGO,
            payment.getId().getValue(),
            null,
            LocalDateTime.now(),
            LocalDateTime.now()
        ));

        try (var logs = new LogCapture(ProcessPaymentUseCase.class, Level.TRACE)) {
            var response = useCase.execute(payment.getId().getValue());

            assertEquals(PAYMENT_URL_MARKER, response.paymentUrl());
            assertEquals(PaymentStatus.PENDING, payment.getStatus());
            assertTrue(logs.contains("Pagamento processado com sucesso"));
            logs.assertNoSensitiveMarkers(PAYMENT_URL_MARKER, "pref-123");
        }
    }
}
