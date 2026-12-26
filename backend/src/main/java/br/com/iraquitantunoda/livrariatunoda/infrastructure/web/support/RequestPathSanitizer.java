package br.com.iraquitantunoda.livrariatunoda.infrastructure.web.support;

import jakarta.servlet.http.HttpServletRequest;

import java.util.regex.Pattern;

/**
 * Sanitiza o caminho da requisição antes de registrá-lo em logs ou devolvê-lo
 * em respostas de erro, mascarando dados de endereço/documento em rotas.
 */
public final class RequestPathSanitizer {

    public static final String CEP_ROUTE = "/api/public/cep/{cep}";

    private static final String CEP_PREFIX = "/api/public/cep/";
    private static final Pattern CPF_SEGMENT =
        Pattern.compile("(?<=/)\\d{3}\\.?\\d{3}\\.?\\d{3}-?\\d{2}(?=/|$)");
    private static final Pattern CEP_SEGMENT =
        Pattern.compile("(?<=/)\\d{5}-?\\d{3}(?=/|$)");

    private RequestPathSanitizer() {
    }

    public static String sanitize(HttpServletRequest request) {
        return sanitize(request.getRequestURI());
    }

    public static String sanitize(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }
        if (path.startsWith(CEP_PREFIX)) {
            return CEP_ROUTE;
        }
        var sanitized = CPF_SEGMENT.matcher(path).replaceAll("{cpf}");
        return CEP_SEGMENT.matcher(sanitized).replaceAll("{cep}");
    }
}
