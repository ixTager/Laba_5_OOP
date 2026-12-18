package log;

import log.impl.formatter.TextFormatter;

public class Logger implements ILogger {

    private ILogFormatter formatter;

    public Logger() {
        this.formatter = new TextFormatter();
    }

    @Override
    public void log(LogEvent event) {
        if (event == null)
            throw new IllegalArgumentException("Event cannot be null");

        String formattedMessage = formatter.format(event);
        write(formattedMessage);
    }

    @Override
    public void logFormatted(String message) {
        if (message == null)
            throw new IllegalArgumentException("Message cannot be null");

        write(message);
    }

    @Override
    public void setFormatter(ILogFormatter logFormatter) {
        if (logFormatter == null)
            throw new IllegalArgumentException("LogFormatter cannot be null");

        this.formatter = logFormatter;
    }

    protected void write(String message) {}
}
