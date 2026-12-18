package log.impl.formatter;

import log.ILogFormatter;
import log.LogEvent;

public class CsvFormatter implements ILogFormatter {
    private String replaceToSpace(String value) {
        if (value == null)
            return "";

        return value
                .replace(';', ' ')
                .replace('\n', ' ')
                .replace('\r', ' ');
    }

    @Override
    public String format(LogEvent event) {
        if (event == null)
            throw new IllegalArgumentException("Event cannot be null");

        return String.format("%s;%s;%s;%s",
                replaceToSpace(event.getTimestamp() == null ? null : event.getTimestamp().toString()),
                replaceToSpace(event.getLevel()),
                replaceToSpace(event.getSource()),
                replaceToSpace(event.getMessage()));
    }
}
