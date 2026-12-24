package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;

/**
 * Interceptor de diagnóstico para chamadas ao Mercado Pago.
 * Registra apenas metadados seguros (método, caminho, status e duração).
 * Cabeçalhos e corpos não são registrados para evitar exposição de credenciais e dados pessoais.
 */
@Slf4j
public class MercadoPagoLoggingInterceptor implements ClientHttpRequestInterceptor {

    @Override
    public ClientHttpResponse intercept(
        HttpRequest request,
        byte[] body,
        ClientHttpRequestExecution execution
    ) throws IOException {

        if (!log.isDebugEnabled()) {
            return execution.execute(request, body);
        }

        var startedAt = System.nanoTime();
        var method = request.getMethod().name();
        var path = request.getURI().getPath();

        try {
            var response = execution.execute(request, body);

            log.debug(
                "Mercado Pago request: method={} path={} status={} durationMs={}",
                method,
                path,
                response.getStatusCode().value(),
                elapsedMs(startedAt)
            );

            return response;
        } catch (IOException | RuntimeException e) {
            log.debug(
                "Mercado Pago request failed: method={} path={} durationMs={} error={}",
                method,
                path,
                elapsedMs(startedAt),
                e.getClass().getSimpleName()
            );
            throw e;
        }
    }

    private long elapsedMs(long startedAt) {
        return (System.nanoTime() - startedAt) / 1_000_000;
    }
}
