package br.com.iraquitantunoda.livrariatunoda.infrastructure.config.health;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.actuate.health.Status;
import org.springframework.context.ApplicationContext;

import javax.sql.DataSource;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@DisplayName("Health indicators - Contenção de dados")
class HealthIndicatorsTest {

    private static final String ERROR_MARKER = "SYNTHETIC-HEALTH-ERROR-MARKER-8c4a";

    @Test
    @DisplayName("Deve expor apenas o tipo da exceção no health da aplicação")
    void applicationHealthShouldExposeOnlyExceptionClass() {
        var context = mock(ApplicationContext.class);
        when(context.getBeanDefinitionCount()).thenThrow(new IllegalStateException(ERROR_MARKER));

        var health = new ApplicationHealthIndicator(context).health();

        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("IllegalStateException", health.getDetails().get("error"));
        assertFalse(health.toString().contains(ERROR_MARKER));
    }

    @Test
    @DisplayName("Deve expor apenas o tipo da exceção no health do banco")
    void databaseHealthShouldExposeOnlyExceptionClass() throws Exception {
        var dataSource = mock(DataSource.class);
        when(dataSource.getConnection()).thenThrow(new SQLException(ERROR_MARKER));

        var health = new DatabaseHealthIndicator(dataSource).health();

        assertEquals(Status.DOWN, health.getStatus());
        assertEquals("SQLException", health.getDetails().get("error"));
        assertFalse(health.toString().contains(ERROR_MARKER));
    }
}
