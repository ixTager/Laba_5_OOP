package log.impl.formatter;

import log.ILogFormatter;

public class FormatterFactory {
    public static ILogFormatter createFormatter(String type) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Formatter type cannot be null or empty");

        return switch (type.trim().toLowerCase()) {
            case "text" -> new TextFormatter();
            case "json" -> new JsonFormatter();
            case "csv" -> new CsvFormatter();
            default ->
                    throw new IllegalArgumentException("Unknown formatter type: " + type);
        };
    }
}
