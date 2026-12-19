package serialization.dto;

public final class EnvironmentData {
    private final String type;

    public EnvironmentData(String type) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Environment type cannot be empty");

        this.type = type;
    }

    public String type() {
        return type;
    }
}

