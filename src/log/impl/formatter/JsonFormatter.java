package log.impl.formatter;

import log.ILogFormatter;
import log.LogEvent;

public class JsonFormatter implements ILogFormatter {

    @Override
    public String format(LogEvent event) {
        if (event == null)
            throw new IllegalArgumentException("Event cannot be null");

        String strPattern = "{\"timestamp\":%s,\"level\":%s,\"source\":%s,\"message\":%s}";
        return String.format(strPattern,
                toJson(event.getTimestamp() == null ? null : event.getTimestamp().toString()),
                toJson(event.getLevel()),
                toJson(event.getSource()),
                toJson(event.getMessage()));
    }

    private String toJson(String value) {
        if (value == null)
            return "null";

        StringBuilder result = new StringBuilder("\"");

        for (char c : value.toCharArray()) {
            switch (c) {
                case '"' -> result.append("\\\"");
                case '\\' -> result.append("\\\\");
                case '\b' -> result.append("\\b");
                case '\f' -> result.append("\\f");
                case '\n' -> result.append("\\n");
                case '\r' -> result.append("\\r");
                case '\t' -> result.append("\\t");
                default -> {
                    if (c < 0x20)
                        result.append(String.format("\\u%04x", (int) c));
                    else
                        result.append(c);
                }
            }
        }

        return result.append('"').toString();
    }
}
