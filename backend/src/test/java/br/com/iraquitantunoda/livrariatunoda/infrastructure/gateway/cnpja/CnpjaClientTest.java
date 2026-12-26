package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.cnpja;

import br.com.iraquitantunoda.livrariatunoda.domain.exception.BusinessException;
import br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.cnpja.config.CnpjaProperties;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.ExchangeFunction;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("CnpjaClient - Contenção de logs")
class CnpjaClientTest {

    private static final String BODY_MARKER = "SYNTHETIC-CNPJA-BODY-MARKER-3f7a";
    private static final String ERROR_MARKER = "SYNTHETIC-CNPJA-ERROR-MARKER-8b2d";

    private CnpjaProperties properties;

    @BeforeEach
    void setUp() {
        properties = new CnpjaProperties();
        properties.setBaseUrl("https://cnpja.test");
        properties.setZipEndpoint("/zip/{code}");
        properties.setToken("synthetic-cnpja-token");
        properties.setTimeoutSeconds(5);
    }

    @Test
    @DisplayName("Deve manter a resposta funcional sem registrar o corpo")
    void shouldNotLogResponseBodyOnSuccess() {
        try (var logs = new LogCapture(CnpjaClient.class, Level.DEBUG)) {
            var client = clientWith(request -> {
                assertEquals("/zip/01310-100", request.url().getPath());
                return Mono.just(jsonResponse(HttpStatus.OK, """
                    {"updated":"2026-01-01","code":"01310-100","municipality":3550308,
                     "street":"%s","number":null,"district":"Bela Vista","city":"São Paulo","state":"SP"}
                    """.formatted(BODY_MARKER)));
            });

            var response = client.fetchZip("01310-100");

            assertEquals(BODY_MARKER, response.street());
            logs.assertNoSensitiveMarkers(BODY_MARKER);
        }
    }

    @Test
    @DisplayName("Deve registrar apenas status e tipo de erro quando a API responder com falha")
    void shouldNotLogResponseBodyOnHttpError() {
        try (var logs = new LogCapture(CnpjaClient.class, Level.DEBUG)) {
            var client = clientWith(request -> Mono.just(jsonResponse(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "{\"error\":\"%s\",\"detail\":\"%s\"}".formatted(BODY_MARKER, ERROR_MARKER)
            )));

            var exception = assertThrows(BusinessException.class, () -> client.fetchZip("01310-100"));

            assertEquals("Falha ao consultar CEP", exception.getMessage());
            assertTrue(logs.contains("Erro ao consultar CNPJa"));
            assertTrue(logs.contains("status=500"));
            logs.assertNoSensitiveMarkers(BODY_MARKER, ERROR_MARKER);
        }
    }

    @Test
    @DisplayName("Deve registrar apenas o tipo quando ocorrer erro inesperado")
    void shouldNotLogExceptionMessageOnUnexpectedError() {
        try (var logs = new LogCapture(CnpjaClient.class, Level.DEBUG)) {
            var client = clientWith(request -> Mono.error(new IllegalStateException(ERROR_MARKER)));

            var exception = assertThrows(BusinessException.class, () -> client.fetchZip("01310-100"));

            assertEquals("Falha ao consultar CEP", exception.getMessage());
            assertFalse(exception.getMessage().contains(ERROR_MARKER));
            assertTrue(logs.contains("IllegalStateException"));
            logs.assertNoSensitiveMarkers(BODY_MARKER, ERROR_MARKER);
        }
    }

    private ClientResponse jsonResponse(HttpStatus status, String body) {
        return ClientResponse.create(status)
            .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
            .body(body)
            .build();
    }

    private CnpjaClient clientWith(ExchangeFunction exchangeFunction) {
        var webClient = WebClient.builder()
            .baseUrl(properties.getBaseUrl())
            .exchangeFunction(exchangeFunction)
            .build();
        return new CnpjaClient(webClient, properties);
    }
}
