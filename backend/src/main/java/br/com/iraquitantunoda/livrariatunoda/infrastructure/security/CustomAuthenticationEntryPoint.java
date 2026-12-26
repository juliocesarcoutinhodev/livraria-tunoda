package br.com.iraquitantunoda.livrariatunoda.infrastructure.security;

import br.com.iraquitantunoda.livrariatunoda.infrastructure.web.support.RequestPathSanitizer;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Entry point customizado para tratar nao autenticado (401 Unauthorized).
 * Retorna resposta JSON padronizada quando usuario nao esta autenticado.
 */
@Slf4j
@Component
public class CustomAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void commence(
        HttpServletRequest request,
        HttpServletResponse response,
        AuthenticationException authException
    ) throws IOException, ServletException {

        String correlationId = MDC.get("requestId");
        if (correlationId == null) {
            correlationId = "no-correlation-id";
        }
        String path = RequestPathSanitizer.sanitize(request);

        log.warn("[{}] Tentativa de acesso nao autenticado ao endpoint: {} - Error: {}",
                 correlationId,
                 path,
                 authException.getClass().getSimpleName());

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.UNAUTHORIZED.value());

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.UNAUTHORIZED.value());
        body.put("error", "Unauthorized");
        body.put("message", "Autenticacao necessaria. Por favor, faca login");
        body.put("path", path);
        body.put("correlationId", correlationId);

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}

