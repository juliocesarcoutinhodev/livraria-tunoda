package br.com.iraquitantunoda.livrariatunoda.infrastructure.exception;

import br.com.iraquitantunoda.livrariatunoda.domain.exception.BusinessException;
import br.com.iraquitantunoda.livrariatunoda.domain.exception.ResourceNotFoundException;
import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.MethodParameter;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("GlobalExceptionHandler - Contenção de dados em erros")
class GlobalExceptionHandlerTest {

    private static final String ERROR_MARKER = "SYNTHETIC-HANDLER-ERROR-MARKER-9c4e";
    private static final String VALUE_MARKER = "SYNTHETIC-REJECTED-VALUE-MARKER-7d1f";
    private static final String CEP_MARKER = "SYNTHETIC-CEP-MARKER-3f8b";

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @Test
    @DisplayName("Deve ocultar mensagem interna de erro inesperado em resposta e log")
    void shouldHideUnexpectedExceptionDetails() {
        var request = request("/api/test");
        var exception = new IllegalStateException(ERROR_MARKER);

        try (var logs = new LogCapture(GlobalExceptionHandler.class, Level.TRACE)) {
            var response = handler.handleGeneral(exception, request);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals(
                "Ocorreu um erro inesperado. Por favor, tente novamente mais tarde.",
                response.getBody().message()
            );
            assertFalse(response.getBody().message().contains(ERROR_MARKER));
            assertTrue(logs.contains("IllegalStateException"));
            assertFalse(logs.fullOutput().contains("java.lang.IllegalStateException"));
            logs.assertNoSensitiveMarkers(ERROR_MARKER);
        }
    }

    @Test
    @DisplayName("Deve manter mensagem pública de regra de negócio sem registrá-la no log")
    void shouldKeepPublicBusinessMessageOutOfLogs() {
        var request = request("/api/books/1");
        var exception = new BusinessException("Livro não está disponível");

        try (var logs = new LogCapture(GlobalExceptionHandler.class, Level.TRACE)) {
            var response = handler.handleBusiness(exception, request);

            assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
            assertEquals("Livro não está disponível", response.getBody().message());
            assertTrue(logs.contains("BusinessException"));
            assertFalse(logs.contains("Livro não está disponível"));
        }
    }

    @Test
    @DisplayName("Deve manter mensagem pública de recurso não encontrado sem registrá-la no log")
    void shouldKeepPublicNotFoundMessageOutOfLogs() {
        var request = request("/api/orders/1");
        var exception = new ResourceNotFoundException("Pedido não encontrado");

        try (var logs = new LogCapture(GlobalExceptionHandler.class, Level.TRACE)) {
            var response = handler.handleResourceNotFound(exception, request);

            assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
            assertEquals("Pedido não encontrado", response.getBody().message());
            assertTrue(logs.contains("ResourceNotFoundException"));
            assertFalse(logs.contains("Pedido não encontrado"));
        }
    }

    @Test
    @DisplayName("Deve ocultar valor rejeitado em erro de validação")
    void shouldNotExposeRejectedValueOnValidationError() throws Exception {
        var request = request("/api/auth/login");
        var body = new Object();
        var bindingResult = new BeanPropertyBindingResult(body, "loginRequest");
        bindingResult.addError(new FieldError(
            "loginRequest",
            "email",
            VALUE_MARKER,
            false,
            null,
            null,
            "Email invalido"
        ));
        Method method = DummyController.class.getDeclaredMethod("handle", Object.class);
        var exception = new MethodArgumentNotValidException(new MethodParameter(method, 0), bindingResult);

        try (var logs = new LogCapture(GlobalExceptionHandler.class, Level.TRACE)) {
            var response = handler.handleValidation(exception, request);

            assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
            assertNotNull(response.getBody());
            assertEquals("Email invalido", response.getBody().errors().get(0).message());
            logs.assertNoSensitiveMarkers(VALUE_MARKER);
            assertFalse(logs.contains(VALUE_MARKER));
        }
    }

    @Test
    @DisplayName("Deve ocultar detalhes internos de violação de integridade")
    void shouldNotExposeDataIntegrityDetails() {
        var request = request("/api/admin/books");
        var exception = new DataIntegrityViolationException(
            "Duplicate entry '" + VALUE_MARKER + "' for key 'uk_books_isbn'"
        );

        try (var logs = new LogCapture(GlobalExceptionHandler.class, Level.TRACE)) {
            var response = handler.handleDataIntegrityViolation(exception, request);

            assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
            assertEquals("ISBN já cadastrado no sistema", response.getBody().message());
            assertFalse(response.getBody().message().contains(VALUE_MARKER));
            logs.assertNoSensitiveMarkers(VALUE_MARKER);
        }
    }

    @Test
    @DisplayName("Deve mascarar CEP no caminho de erro e no log")
    void shouldMaskCepPathInErrorAndLog() {
        var request = request("/api/public/cep/" + CEP_MARKER);
        var exception = new BusinessException("CEP inválido");

        try (var logs = new LogCapture(GlobalExceptionHandler.class, Level.TRACE)) {
            var response = handler.handleBusiness(exception, request);

            assertEquals(HttpStatus.UNPROCESSABLE_ENTITY, response.getStatusCode());
            assertEquals("/api/public/cep/{cep}", response.getBody().path());
            assertTrue(logs.contains("/api/public/cep/{cep}"));
            logs.assertNoSensitiveMarkers(CEP_MARKER);
        }
    }

    @Test
    @DisplayName("Deve mascarar documento em caminho de erro e no log")
    void shouldMaskCpfPathInErrorAndLog() {
        var cpfMarker = "000.000.000-00";
        var request = request("/api/customers/" + cpfMarker);
        var exception = new IllegalStateException(ERROR_MARKER);

        try (var logs = new LogCapture(GlobalExceptionHandler.class, Level.TRACE)) {
            var response = handler.handleGeneral(exception, request);

            assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
            assertEquals("/api/customers/{cpf}", response.getBody().path());
            assertTrue(logs.contains("/api/customers/{cpf}"));
            logs.assertNoSensitiveMarkers(cpfMarker, ERROR_MARKER);
        }
    }

    private MockHttpServletRequest request(String path) {
        var request = new MockHttpServletRequest("POST", path);
        request.setRequestURI(path);
        return request;
    }

    private static class DummyController {
        void handle(Object request) {
        }
    }
}
