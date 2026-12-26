package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio;

import br.com.iraquitantunoda.livrariatunoda.domain.exception.BusinessException;
import br.com.iraquitantunoda.livrariatunoda.domain.model.BookId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.CartId;
import br.com.iraquitantunoda.livrariatunoda.domain.model.ShippingQuote;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Money;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.ShippingItem;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.ShippingOption;
import br.com.iraquitantunoda.livrariatunoda.domain.model.vo.Weight;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.config.MelhorEnvioProperties;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.dto.MelhorEnvioCalculateResponse;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MelhorEnvioShippingCalculator - Testes")
class MelhorEnvioShippingCalculatorTest {

    @Mock
    private MelhorEnvioClient client;

    private MelhorEnvioProperties properties;
    private MelhorEnvioShippingCalculator calculator;

    @BeforeEach
    void setUp() {
        properties = new MelhorEnvioProperties();
        properties.setFromPostalCode("03295-000");
        properties.setDefaultWidth(15);
        properties.setDefaultHeight(2);
        properties.setDefaultLength(20);
        properties.setAllowedCarriers(List.of("Correios"));
        properties.setAllowedServices(List.of("PAC", "SEDEX"));

        calculator = new MelhorEnvioShippingCalculator(client, properties);
    }

    @Test
    @DisplayName("Deve manter somente PAC e SEDEX dos Correios")
    void shouldKeepOnlyCorreiosPacAndSedex() {
        when(client.calculate(any())).thenReturn(List.of(
            response("1", "PAC", "Correios", BigDecimal.valueOf(17.89), 8),
            response("2", "SEDEX", "Correios", BigDecimal.valueOf(20.41), 4),
            response("3", ".Package", "Jadlog", BigDecimal.valueOf(17.65), 10),
            response("4", ".Com", "Jadlog", BigDecimal.valueOf(16.14), 9)
        ));

        var result = calculator.calculate(createQuote());

        assertEquals(2, result.getOptions().size());
        assertEquals("PAC", result.getOptions().get(0).getServiceCode());
        assertEquals("Correios", result.getOptions().get(0).getCompany());
        assertEquals("SEDEX", result.getOptions().get(1).getServiceCode());
        assertEquals("Correios", result.getOptions().get(1).getCompany());
    }

    @Test
    @DisplayName("Deve lançar exceção quando não houver opções permitidas")
    void shouldThrowExceptionWhenNoAllowedOptions() {
        var postalCodeMarker = "98765-432";
        when(client.calculate(any())).thenReturn(List.of(
            response("3", ".Package", "Jadlog", BigDecimal.valueOf(17.65), 10)
        ));

        try (var logs = new LogCapture(MelhorEnvioShippingCalculator.class, Level.TRACE)) {
            var exception = assertThrows(BusinessException.class,
                () -> calculator.calculate(createQuote(postalCodeMarker)));

            assertEquals("Nenhuma opção de frete disponível para o CEP informado", exception.getMessage());
            assertFalse(exception.getMessage().contains(postalCodeMarker));
            logs.assertNoSensitiveMarkers(postalCodeMarker);
        }
    }

    @Test
    @DisplayName("Deve ocultar CEP de destino nos logs de sucesso")
    void shouldNotLogDestinationPostalCodeOnSuccess() {
        var postalCodeMarker = "98765-432";
        when(client.calculate(any())).thenReturn(List.of(
            response("1", "PAC", "Correios", BigDecimal.valueOf(17.89), 8)
        ));

        try (var logs = new LogCapture(MelhorEnvioShippingCalculator.class, Level.TRACE)) {
            var result = calculator.calculate(createQuote(postalCodeMarker));

            assertEquals(1, result.getOptions().size());
            assertTrue(logs.contains("Calculando frete para cotação"));
            logs.assertNoSensitiveMarkers(postalCodeMarker);
        }
    }

    @Test
    @DisplayName("Deve ocultar mensagem de exceção inesperada no cálculo")
    void shouldNotLogUnexpectedExceptionMessage() {
        var errorMarker = "SYNTHETIC-MELHOR-ENVIO-ERROR-MARKER-8c2f";
        when(client.calculate(any())).thenThrow(new IllegalStateException(errorMarker));

        try (var logs = new LogCapture(MelhorEnvioShippingCalculator.class, Level.TRACE)) {
            var exception = assertThrows(RuntimeException.class,
                () -> calculator.calculate(createQuote("01310-100")));

            assertEquals("Falha ao calcular frete", exception.getMessage());
            assertFalse(exception.getMessage().contains(errorMarker));
            assertTrue(logs.contains("IllegalStateException"));
            logs.assertNoSensitiveMarkers(errorMarker);
        }
    }

    private ShippingQuote createQuote() {
        return createQuote("01310-100");
    }

    private ShippingQuote createQuote(String postalCode) {
        var items = List.of(ShippingItem.create(
            BookId.generate(),
            "Clean Code",
            1,
            Weight.kilograms(BigDecimal.ONE),
            Money.brl(BigDecimal.valueOf(49.90))
        ));

        var temporaryOption = ShippingOption.create(
            "PENDING",
            "Aguardando cálculo de frete",
            Money.brl(BigDecimal.ZERO),
            1,
            "PENDING",
            "PENDING"
        );

        return ShippingQuote.create(CartId.generate(), postalCode, items, List.of(temporaryOption));
    }

    private MelhorEnvioCalculateResponse response(
        String id,
        String name,
        String companyName,
        BigDecimal price,
        int deliveryTime
    ) {
        return new MelhorEnvioCalculateResponse(
            id,
            name,
            price,
            null,
            BigDecimal.ZERO,
            "BRL",
            deliveryTime,
            null,
            0,
            null,
            null,
            null,
            new MelhorEnvioCalculateResponse.Company(1, companyName, null),
            null
        );
    }
}
