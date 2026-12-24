package br.com.iraquitantunoda.livrariatunoda.infrastructure.persistence.mapper;

import br.com.iraquitantunoda.livrariatunoda.domain.model.OrderId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.Payment;
import br.com.iraquitantunoda.livrariatunoda.domain.model.PaymentId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Money;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentGateway;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentMethod;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.PaymentStatus;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.persistence.entity.PaymentEntity;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertEquals;

class PaymentMapperTest {

    private final PaymentMapper mapper = new PaymentMapperImpl();

    @Test
    @DisplayName("Deve limpar rejectionReason na entidade quando pagamento for aprovado")
    void shouldClearRejectionReasonWhenPaymentIsApproved() {
        var paymentId = PaymentId.generate();
        var orderId = OrderId.generate();
        var now = LocalDateTime.now();
        var payment = Payment.reconstitute(
            paymentId,
            orderId,
            Money.brl(BigDecimal.valueOf(49.90)),
            PaymentMethod.CREDIT_CARD,
            PaymentGateway.MERCADO_PAGO,
            now,
            PaymentStatus.APPROVED,
            "external-ref",
            null,
            now
        );
        var entity = new PaymentEntity(
            paymentId.getValue(),
            orderId.getValue(),
            BigDecimal.valueOf(49.90),
            "BRL",
            PaymentMethod.CREDIT_CARD,
            PaymentStatus.REJECTED,
            PaymentGateway.MERCADO_PAGO,
            "external-ref",
            "cc_rejected_other_reason",
            now,
            now,
            null
        );

        mapper.updateEntity(entity, payment);

        assertEquals(PaymentStatus.APPROVED, entity.getStatus());
        assertNull(entity.getRejectionReason());
    }
}
