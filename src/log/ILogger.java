package log;

public interface ILogger {
    void log(LogEvent event);
    void logFormatted(String message);
    void setFormatter(ILogFormatter logFormatter);
}