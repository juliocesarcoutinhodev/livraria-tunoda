package br.com.iraquitantunoda.livrariatunoda.infrastructure.gateway.mercadopago.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.time.Duration;

/**
 * Configuração do RestTemplate para chamadas ao Mercado Pago.
 */
@Configuration
@Slf4j
public class MercadoPagoRestTemplateConfig {

    @Bean(name = "mercadoPagoRestTemplate")
    public RestTemplate mercadoPagoRestTemplate(
        RestTemplateBuilder builder,
        MercadoPagoProperties properties
    ) {
        var timeout = Duration.ofSeconds(properties.getTimeoutSeconds());

        return builder
            .rootUri(properties.getBaseUrl())
            .connectTimeout(timeout)
            .readTimeout(timeout)
            .defaultHeader("Accept", "application/json")
            .defaultHeader("Content-Type", "application/json")
            .defaultHeader("Authorization", "Bearer " + properties.getAccessToken())
            .requestFactory(SimpleClientHttpRequestFactory::new)
            .interceptors(new MercadoPagoLoggingInterceptor())
            .build();
    }
}
