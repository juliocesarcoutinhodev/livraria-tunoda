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
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Handler customizado para tratar acesso negado (403 Forbidden).
 * Retorna resposta JSON padronizada quando usuario nao tem permissao.
 */
@Slf4j
@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public void handle(
        HttpServletRequest request,
        HttpServletResponse response,
        AccessDeniedException accessDeniedException
    ) throws IOException, ServletException {

        String correlationId = MDC.get("requestId");
        if (correlationId == null) {
            correlationId = "no-correlation-id";
        }
        String path = RequestPathSanitizer.sanitize(request);

        log.warn("[{}] Acesso negado para usuario ao endpoint: {} - Error: {}",
                 correlationId,
                 path,
                 accessDeniedException.getClass().getSimpleName());

        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setStatus(HttpStatus.FORBIDDEN.value());

        Map<String, Object> body = new HashMap<>();
        body.put("timestamp", LocalDateTime.now().toString());
        body.put("status", HttpStatus.FORBIDDEN.value());
        body.put("error", "Forbidden");
        body.put("message", "Acesso negado. Voce nao tem permissao para acessar este recurso");
        body.put("path", path);
        body.put("correlationId", correlationId);

        objectMapper.writeValue(response.getOutputStream(), body);
    }
}

