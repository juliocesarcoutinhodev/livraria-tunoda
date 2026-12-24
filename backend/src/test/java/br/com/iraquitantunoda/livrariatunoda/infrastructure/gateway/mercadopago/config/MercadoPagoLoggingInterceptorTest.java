package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.config;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.mock.http.client.MockClientHttpRequest;
import org.springframework.mock.http.client.MockClientHttpResponse;

import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("MercadoPagoLoggingInterceptor - Testes")
class MercadoPagoLoggingInterceptorTest {

    private static final String TOKEN_MARKER = "SYNTHETIC-AUTH-TOKEN-MARKER-9f3c";
    private static final String HEADER_MARKER = "SYNTHETIC-HEADER-MARKER-7b21";
    private static final String QUERY_MARKER = "SYNTHETIC-QUERY-MARKER-4d0a";
    private static final String REQUEST_BODY_MARKER = "SYNTHETIC-REQUEST-BODY-MARKER-5e12";
    private static final String RESPONSE_BODY_MARKER = "SYNTHETIC-RESPONSE-BODY-MARKER-3c88";
    private static final String RESPONSE_HEADER_MARKER = "SYNTHETIC-RESPONSE-HEADER-MARKER-2a77";
    private static final String ERROR_MARKER = "SYNTHETIC-ERROR-MESSAGE-MARKER-6c44";

    private final MercadoPagoLoggingInterceptor interceptor = new MercadoPagoLoggingInterceptor();
    private Logger logger;
    private Level previousLevel;
    private ListAppender<ILoggingEvent> appender;

    @BeforeEach
    void setUp() {
        logger = (Logger) LoggerFactory.getLogger(MercadoPagoLoggingInterceptor.class);
        previousLevel = logger.getLevel();
        appender = new ListAppender<>();
        appender.start();
        logger.addAppender(appender);
        logger.setLevel(Level.DEBUG);
    }

    @AfterEach
    void tearDown() {
        logger.detachAppender(appender);
        appender.stop();
        logger.setLevel(previousLevel);
    }

    @Test
    @DisplayName("Deve registrar apenas metadados seguros e preservar o corpo da resposta")
    void shouldLogOnlySafeMetadataOnSuccess() throws Exception {
        var uri = URI.create("https://api.mercadopago.com/checkout/preferences?trace=" + QUERY_MARKER);
        var request = new MockClientHttpRequest(HttpMethod.POST, uri);
        request.getHeaders().set("Authorization", "Bearer " + TOKEN_MARKER);
        request.getHeaders().set("X-Synthetic-Header", HEADER_MARKER);
        var requestBody = ("{\"payer\":{\"email\":\"" + REQUEST_BODY_MARKER + "\"}}")
            .getBytes(StandardCharsets.UTF_8);
        request.getBody().write(requestBody);

        var responseBody = "{\"id\":\"" + RESPONSE_BODY_MARKER + "\"}";
        var response = new MockClientHttpResponse(responseBody.getBytes(StandardCharsets.UTF_8), HttpStatus.CREATED);
        response.getHeaders().set("X-Synthetic-Response", RESPONSE_HEADER_MARKER);
        response.getHeaders().set("Set-Cookie", "session=" + RESPONSE_HEADER_MARKER);

        var sentBody = new byte[1][];
        var returned = interceptor.intercept(request, requestBody, (req, body) -> {
            sentBody[0] = body;
            return response;
        });

        assertSame(response, returned);
        assertArrayEquals(requestBody, sentBody[0]);
        assertEquals(responseBody, new String(returned.getBody().readAllBytes(), StandardCharsets.UTF_8));

        var logs = messages();
        assertTrue(logs.stream().anyMatch(message ->
            message.contains("Mercado Pago request")
                && message.contains("method=POST")
                && message.contains("path=/checkout/preferences")
                && message.contains("status=201")
        ));
        assertNoMarkerLeaked(logs);
    }

    @Test
    @DisplayName("Deve registrar apenas metadados seguros em falha de comunicação")
    void shouldLogOnlySafeMetadataOnFailure() {
        var uri = URI.create("https://api.mercadopago.com/v1/payments/123?trace=" + QUERY_MARKER);
        var request = new MockClientHttpRequest(HttpMethod.GET, uri);
        request.getHeaders().set("Authorization", "Bearer " + TOKEN_MARKER);
        request.getHeaders().set("X-Synthetic-Header", HEADER_MARKER);
        var failure = new IOException(ERROR_MARKER);

        var thrown = assertThrows(IOException.class, () ->
            interceptor.intercept(request, new byte[0], (req, body) -> {
                throw failure;
            }));

        assertSame(failure, thrown);
        var logs = messages();
        assertTrue(logs.stream().anyMatch(message ->
            message.contains("Mercado Pago request failed")
                && message.contains("method=GET")
                && message.contains("path=/v1/payments/123")
                && message.contains("error=IOException")
        ));
        assertNoMarkerLeaked(logs);
    }

    @Test
    @DisplayName("Não deve registrar nada quando o nível DEBUG estiver desabilitado")
    void shouldNotLogWhenDebugIsDisabled() throws Exception {
        logger.setLevel(Level.INFO);
        var request = new MockClientHttpRequest(HttpMethod.POST, URI.create("https://api.mercadopago.com/checkout/preferences"));
        var response = new MockClientHttpResponse(new byte[0], HttpStatus.OK);

        interceptor.intercept(request, new byte[0], (req, body) -> response);

        assertTrue(appender.list.isEmpty());
    }

    private List<String> messages() {
        return appender.list.stream()
            .map(ILoggingEvent::getFormattedMessage)
            .toList();
    }

    private void assertNoMarkerLeaked(List<String> logs) {
        var allLogs = String.join("\n", logs);
        for (var marker : List.of(
            TOKEN_MARKER,
            HEADER_MARKER,
            QUERY_MARKER,
            REQUEST_BODY_MARKER,
            RESPONSE_BODY_MARKER,
            RESPONSE_HEADER_MARKER,
            ERROR_MARKER
        )) {
            assertTrue(!allLogs.contains(marker), "Marcador sensível encontrado nos logs: " + marker);
        }
        assertTrue(!allLogs.contains("Authorization"), "Cabeçalho Authorization não deve aparecer nos logs");
        assertTrue(!allLogs.contains("Bearer"), "Token Bearer não deve aparecer nos logs");
        assertTrue(!allLogs.contains("Set-Cookie"), "Cabeçalho de resposta não deve aparecer nos logs");
    }
}
