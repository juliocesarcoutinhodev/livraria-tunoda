package br.com.iraquitantunoda.livrariatunoda.infrastructure.config.logging;

import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.MDC;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Filtro para adicionar requestId ao MDC (Mapped Diagnostic Context).
 * O requestId permite rastrear todas as operacoes de uma requisicao nos logs.
 */
@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 10)
public class RequestIdFilter implements Filter {

    private static final String REQUEST_ID_HEADER = "X-Request-ID";
    private static final String MDC_REQUEST_ID_KEY = "requestId";
    private static final Pattern SAFE_REQUEST_ID = Pattern.compile(
        "[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;

        try {
            // Aceita somente requestId com formato seguro; caso contrario gera um novo
            String requestId = httpRequest.getHeader(REQUEST_ID_HEADER);
            if (requestId == null || !SAFE_REQUEST_ID.matcher(requestId).matches()) {
                requestId = UUID.randomUUID().toString();
            }

            // Adiciona ao MDC para estar disponivel em todos os logs
            MDC.put(MDC_REQUEST_ID_KEY, requestId);

            chain.doFilter(request, response);
        } finally {
            // Limpa o MDC ao final da requisicao
            MDC.remove(MDC_REQUEST_ID_KEY);
        }
    }
}

