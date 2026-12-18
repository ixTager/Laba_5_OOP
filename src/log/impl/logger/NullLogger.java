package log.impl.logger;

import log.ILogger;
import log.ILogFormatter;
import log.LogEvent;

public class NullLogger implements ILogger {

    @Override
    public void log(LogEvent event) {}

    @Override
    public void logFormatted(String message) {}

    @Override
    public void setFormatter(ILogFormatter logFormatter) {}
}
