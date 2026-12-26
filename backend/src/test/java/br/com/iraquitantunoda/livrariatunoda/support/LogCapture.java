package br.com.iraquitantunoda.livrariatunoda.support;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.classic.spi.ThrowableProxyUtil;
import ch.qos.logback.core.read.ListAppender;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Captura eventos de log de uma classe em testes, incluindo mensagens de
 * excecoes anexadas (stacktrace), para validar a ausencia de marcadores sensiveis.
 */
public final class LogCapture implements AutoCloseable {

    private final Logger logger;
    private final Level previousLevel;
    private final ListAppender<ILoggingEvent> appender;

    public LogCapture(Class<?> loggerType, Level level) {
        this.logger = (Logger) LoggerFactory.getLogger(loggerType);
        this.previousLevel = logger.getLevel();
        this.appender = new ListAppender<>();
        this.appender.start();
        this.logger.addAppender(this.appender);
        this.logger.setLevel(level);
    }

    public List<String> messages() {
        return appender.list.stream()
            .map(ILoggingEvent::getFormattedMessage)
            .toList();
    }

    public String fullOutput() {
        return appender.list.stream()
            .map(this::render)
            .collect(Collectors.joining("\n"));
    }

    public boolean contains(String fragment) {
        return fullOutput().contains(fragment);
    }

    public boolean awaitContains(String fragment, long timeoutMillis) {
        long deadline = System.nanoTime() + timeoutMillis * 1_000_000L;
        while (System.nanoTime() < deadline) {
            if (contains(fragment)) {
                return true;
            }
            try {
                Thread.sleep(10);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return contains(fragment);
            }
        }
        return contains(fragment);
    }

    public void assertNoSensitiveMarkers(String... markers) {
        String output = fullOutput();
        for (String marker : markers) {
            if (output.contains(marker)) {
                throw new AssertionError("Marcador sensivel encontrado nos logs: " + marker);
            }
        }
    }

    private String render(ILoggingEvent event) {
        var rendered = new StringBuilder(event.getFormattedMessage());
        if (event.getThrowableProxy() != null) {
            rendered.append('\n')
                .append(ThrowableProxyUtil.asString(event.getThrowableProxy()));
        }
        return rendered.toString();
    }

    @Override
    public void close() {
        logger.detachAppender(appender);
        appender.stop();
        logger.setLevel(previousLevel);
    }
}
