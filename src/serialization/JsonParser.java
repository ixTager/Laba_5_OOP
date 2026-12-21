package serialization;

import java.util.*;

public final class JsonParser {
    private final String json;
    private int position;

    private JsonParser(String json) {
        if (json == null)
            throw new IllegalArgumentException("JSON cannot be null");

        this.json = json;
    }

    private boolean isDigit(char value) {
        return value >= '0' && value <= '9';
    }

    public static Object parse(String json) {
        JsonParser parser = new JsonParser(json);
        Object result = parser.parseValue();

        parser.skipWhitespace();

        if (parser.position != parser.json.length())
            throw parser.error("Unexpected characters after JSON value");

        return result;
    }

    private Object parseValue() {
        skipWhitespace();

        if (position >= json.length())
            throw error("Unexpected end of JSON");

        char current = json.charAt(position);

        switch (current) {
            case '{':
                return parseObject();
            case '[':
                return parseArray();
            case '"':
                return parseString();
            case 't':
                return parseLiteral("true", true);
            case 'f':
                return parseLiteral("false", false);
            case 'n':
                return parseLiteral("null", null);
            default:
                if (current == '-' || isDigit(current))
                    return parseNumber();

                throw error("Unexpected character");
        }
    }

    private Map<String, Object> parseObject() {
        Map<String, Object> object = new LinkedHashMap<>();

        position++;

        skipWhitespace();

        if (consume('}'))
            return object;

        while (true) {
            skipWhitespace();

            if (position >= json.length() || json.charAt(position) != '"')
                throw error("Expected object key");

            String key = parseString();

            skipWhitespace();

            if (!consume(':'))
                throw error("Expected ':' after object key");

            Object value = parseValue();

            if (object.containsKey(key))
                throw error("Duplicate object key: " + key);

            object.put(key, value);

            skipWhitespace();

            if (consume('}'))
                return object;

            if (!consume(','))
                throw error("Expected ',' or '}'");
        }
    }

    private List<Object> parseArray() {
        List<Object> array = new ArrayList<>();
        position++;

        skipWhitespace();

        if (consume(']'))
            return array;

        while (true) {
            array.add(parseValue());

            skipWhitespace();

            if (consume(']'))
                return array;

            if (!consume(','))
                throw error("Expected ',' or ']'");
        }
    }

    private String parseString() {
        if (!consume('"'))
            throw error("Expected string");

        StringBuilder result = new StringBuilder();

        while (position < json.length()) {
            char current = json.charAt(position++);

            if (current == '"')
                return result.toString();

            if (current == '\\') {
                if (position >= json.length())
                    throw error("Invalid escape sequence");

                char escaped = json.charAt(position++);

                switch (escaped) {
                    case '"':
                    case '\\':
                    case '/':
                        result.append(escaped);
                        break;
                    case 'b':
                        result.append('\b');
                        break;
                    case 'f':
                        result.append('\f');
                        break;
                    case 'n':
                        result.append('\n');
                        break;
                    case 'r':
                        result.append('\r');
                        break;
                    case 't':
                        result.append('\t');
                        break;
                    case 'u':
                        result.append(parseUnicode());
                        break;
                    default:
                        throw error("Invalid escape sequence");
                }
            }
            else {
                if (current < 0x20)
                    throw error("Unescaped control character");

                result.append(current);
            }
        }

        throw error("Unterminated string");
    }

    private char parseUnicode() {
        if (position + 4 > json.length())
            throw error("Incomplete Unicode escape");

        String hex = json.substring(position, position + 4);

        try {
            char result = (char) Integer.parseInt(hex, 16);
            position += 4;
            return result;
        }
        catch (NumberFormatException e) {
            throw error("Invalid Unicode escape");
        }
    }

    private Object parseNumber() {
        int start = position;

        consume('-');

        if (consume('0')) {
            if (position < json.length() && isDigit(json.charAt(position)))
                throw error("Leading zero in number");
        }
        else {
            if (position >= json.length() || !isDigitOneToNine(json.charAt(position)))
                throw error("Invalid number");

            while (position < json.length() && isDigit(json.charAt(position)))
                position++;
        }

        boolean decimal = false;

        if (consume('.')) {
            decimal = true;

            if (position >= json.length() || !isDigit(json.charAt(position)))
                throw error("Invalid decimal number");

            while (position < json.length() && isDigit(json.charAt(position)))
                position++;
        }

        if (position < json.length() && (json.charAt(position) == 'e' || json.charAt(position) == 'E')) {
            decimal = true;
            position++;

            if (position < json.length()
                    && (json.charAt(position) == '+' || json.charAt(position) == '-'))
                position++;

            if (position >= json.length() || !isDigit(json.charAt(position)))
                throw error("Invalid exponent");

            while (position < json.length() && isDigit(json.charAt(position)))
                position++;
        }

        String number = json.substring(start, position);

        try {
            if (decimal) {
                double result = Double.parseDouble(number);

                if (!Double.isFinite(result))
                    throw error("Number is out of range");

                return result;
            }

            return Long.parseLong(number);
        }
        catch (NumberFormatException e) {
            throw error("Number is out of range");
        }
    }

    private Object parseLiteral(String literal, Object value) {
        if (!json.startsWith(literal, position))
            throw error("Invalid literal");

        position += literal.length();
        return value;
    }

    private void skipWhitespace() {
        while (position < json.length() && (json.charAt(position) == ' ' || json.charAt(position) == '\n'
                || json.charAt(position) == '\r' || json.charAt(position) == '\t')) {
            position++;
        }
    }

    private boolean consume(char expected) {
        if (position < json.length() && json.charAt(position) == expected) {
            position++;
            return true;
        }

        return false;
    }

    private boolean isDigitOneToNine(char value) {
        return value >= '1' && value <= '9';
    }

    private IllegalArgumentException error(String message) {
        return new IllegalArgumentException(message + " at position " + position);
    }
}
