package br.com.iraquitantunoda.livrariatunoda.infrastructure.config.logging;

import br.com.iraquitantunoda.livrariatunoda.support.LogCapture;
import ch.qos.logback.classic.Level;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("CriticalOperationsLoggingAspect - Contenção de dados")
class CriticalOperationsLoggingAspectTest {

    private static final String ARG_MARKER = "SYNTHETIC-ARG-MARKER-4e8a";
    private static final String ERROR_MARKER = "SYNTHETIC-ASPECT-ERROR-MARKER-2b6c";

    private final CriticalOperationsLoggingAspect aspect = new CriticalOperationsLoggingAspect();

    @Test
    @DisplayName("Deve registrar apenas classe, método e duração no sucesso")
    void shouldLogOnlyMetadataOnSuccess() throws Throwable {
        var joinPoint = joinPointReturning("resultado");

        try (var logs = new LogCapture(CriticalOperationsLoggingAspect.class, Level.TRACE)) {
            var result = aspect.logCriticalOperation(joinPoint);

            assertEquals("resultado", result);
            assertTrue(logs.contains("CreatePaymentUseCase.execute"));
            assertTrue(logs.contains("Operação crítica concluída com sucesso"));
            logs.assertNoSensitiveMarkers(ARG_MARKER);
        }
    }

    @Test
    @DisplayName("Deve ocultar argumentos e mensagem de exceção em falha")
    void shouldHideArgumentsAndExceptionMessageOnFailure() throws Throwable {
        var exception = new IllegalStateException(ERROR_MARKER);
        var joinPoint = joinPointThrowing(exception);

        try (var logs = new LogCapture(CriticalOperationsLoggingAspect.class, Level.TRACE)) {
            var thrown = assertThrows(IllegalStateException.class, () -> aspect.logCriticalOperation(joinPoint));

            assertSame(exception, thrown);
            assertTrue(logs.contains("CreatePaymentUseCase.execute"));
            assertTrue(logs.contains("IllegalStateException"));
            assertTrue(logs.contains("Erro na operação crítica"));
            logs.assertNoSensitiveMarkers(ARG_MARKER, ERROR_MARKER);
            assertTrue(logs.fullOutput().trim().lines().noneMatch(line -> line.contains("at br.com")));
        }
    }

    private ProceedingJoinPoint joinPointReturning(Object result) throws Throwable {
        var joinPoint = mock(ProceedingJoinPoint.class);
        var signature = mock(Signature.class);
        when(signature.getName()).thenReturn("execute");
        when(signature.getDeclaringType()).thenReturn((Class) CreatePaymentUseCase.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getArgs()).thenReturn(new Object[]{new SensitiveArgument()});
        when(joinPoint.proceed()).thenReturn(result);
        return joinPoint;
    }

    private ProceedingJoinPoint joinPointThrowing(Throwable exception) throws Throwable {
        var joinPoint = mock(ProceedingJoinPoint.class);
        var signature = mock(Signature.class);
        when(signature.getName()).thenReturn("execute");
        when(signature.getDeclaringType()).thenReturn((Class) CreatePaymentUseCase.class);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(joinPoint.getArgs()).thenReturn(new Object[]{new SensitiveArgument()});
        when(joinPoint.proceed()).thenThrow(exception);
        return joinPoint;
    }

    private static final class SensitiveArgument {
        @Override
        public String toString() {
            return ARG_MARKER;
        }
    }

    private static final class CreatePaymentUseCase {
    }
}
