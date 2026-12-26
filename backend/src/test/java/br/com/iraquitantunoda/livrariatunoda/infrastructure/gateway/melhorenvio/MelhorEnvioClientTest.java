package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio;

import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.config.MelhorEnvioProperties;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.dto.MelhorEnvioCalculateRequest;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.melhorenvio.dto.MelhorEnvioCalculateResponse;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("MelhorEnvioClient - Contenção de logs")
class MelhorEnvioClientTest {

    private static final String ERROR_MARKER = "SYNTHETIC-MELHOR-ENVIO-OPTION-ERROR-3e7a";
    private static final String EXCEPTION_MARKER = "SYNTHETIC-MELHOR-ENVIO-EXCEPTION-9b1d";

    @Mock
    private RestTemplate restTemplate;

    private MelhorEnvioClient client;
    private MelhorEnvioCalculateRequest request;

    @BeforeEach
    void setUp() {
        var properties = new MelhorEnvioProperties();
        properties.setCalculateEndpoint("/api/v2/me/shipment/calculate");
        client = new MelhorEnvioClient(restTemplate, properties);
        request = new MelhorEnvioCalculateRequest(
            new MelhorEnvioCalculateRequest.FromAddress("03295-000"),
            new MelhorEnvioCalculateRequest.ToAddress("01310-100"),
            List.of(new MelhorEnvioCalculateRequest.Product(
                "book-1", 15, 2, 20, 0.5, BigDecimal.valueOf(49.90), 1
            ))
        );
    }

    @Test
    @DisplayName("Deve ocultar detalhe de erro retornado em uma opção")
    void shouldNotLogOptionErrorMessage() {
        var valid = option("1", "PAC", null);
        var invalid = option("2", "SEDEX", ERROR_MARKER);
        when(restTemplate.postForObject(
            eq("/api/v2/me/shipment/calculate"),
            eq(request),
            eq(MelhorEnvioCalculateResponse[].class)
        )).thenReturn(new MelhorEnvioCalculateResponse[]{valid, invalid});

        try (var logs = new LogCapture(MelhorEnvioClient.class, Level.TRACE)) {
            var result = client.calculate(request);

            assertEquals(1, result.size());
            assertEquals("1", result.get(0).id());
            assertTrue(logs.contains("1 opções com erro"));
            assertTrue(logs.contains("Serviço: SEDEX"));
            logs.assertNoSensitiveMarkers(ERROR_MARKER);
        }
    }

    @Test
    @DisplayName("Deve registrar apenas o tipo da exceção em falha de integração")
    void shouldNotLogRestClientExceptionMessage() {
        when(restTemplate.postForObject(any(String.class), any(), any(Class.class)))
            .thenThrow(new RestClientException(EXCEPTION_MARKER));

        try (var logs = new LogCapture(MelhorEnvioClient.class, Level.TRACE)) {
            assertThrows(RestClientException.class, () -> client.calculate(request));

            assertTrue(logs.contains("RestClientException"));
            logs.assertNoSensitiveMarkers(EXCEPTION_MARKER);
        }
    }

    private MelhorEnvioCalculateResponse option(String id, String name, String error) {
        return new MelhorEnvioCalculateResponse(
            id,
            name,
            BigDecimal.valueOf(20.00),
            null,
            BigDecimal.ZERO,
            "BRL",
            5,
            null,
            0,
            null,
            null,
            null,
            new MelhorEnvioCalculateResponse.Company(1, "Correios", null),
            error
        );
    }
}
