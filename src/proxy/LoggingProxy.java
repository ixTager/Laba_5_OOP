package proxy;

import log.ILogFormatter;
import log.ILogger;
import log.LogEvent;
import log.impl.formatter.FormatterFactory;
import log.impl.formatter.TextFormatter;
import log.impl.logger.ConsoleLogger;
import log.impl.logger.FileLogger;
import log.impl.logger.NullLogger;

public class LoggingProxy implements ILogger {
    private ILogger currentLogger_;
    private ILogFormatter formatter_;

    public LoggingProxy(ILogger logger) {
        if (logger == null)
            throw new IllegalArgumentException("Logger is null");

        this.currentLogger_ = logger;
        this.formatter_ = new TextFormatter();
    }

    private void write(String message) {
        try {
            currentLogger_.logFormatted(message);
        }
        catch (RuntimeException e) {
            System.err.println("Logging failed: " + e.getMessage());
        }
    }

    @Override
    public void log(LogEvent event) {
        if (event == null)
            throw new IllegalArgumentException("Event cannot be null");

        write(formatter_.format(event));
    }

    @Override
    public void logFormatted(String message) {
        if (message == null)
            throw new IllegalArgumentException("Message cannot be null");

        write(message);
    }

    @Override
    public void setFormatter(ILogFormatter formatter) {
        if (formatter == null)
            throw new IllegalArgumentException("Formatter is null");

        this.formatter_ = formatter;
    }

    public void setFormatterFromString(String type) {
        this.formatter_ = FormatterFactory.createFormatter(type);
    }

    public void setLogger(ILogger logger) {
        if (logger == null)
            throw new IllegalArgumentException("Logger is null");

        this.currentLogger_ = logger;
    }

    public void setLoggerFromString(String type) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Logger type cannot be null or empty");

        switch (type.trim().toLowerCase()) {
            case "console" -> setLogger(new ConsoleLogger());
            case "file" -> setLogger(new FileLogger());
            case "null" -> setLogger(new NullLogger());
            default ->
                    throw new IllegalArgumentException("Unknown logger type: " + type);
        }
    }
}
