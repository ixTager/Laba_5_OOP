
package serialization.dto;

public final class EnvironmentData {
    private final String type;
    private final int hazardLevel;
    private final double temperature;
    private final double radiationLevel;

    public EnvironmentData(String type, int hazardLevel, double temperature, double radiationLevel) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Environment type cannot be empty");
        if (hazardLevel < 0 || hazardLevel > 100)
            throw new IllegalArgumentException("Invalid hazard level");
        if (radiationLevel < 0)
            throw new IllegalArgumentException("Radiation level cannot be negative");

        this.type = type;
        this.hazardLevel = hazardLevel;
        this.temperature = temperature;
        this.radiationLevel = radiationLevel;
    }

    public String type() {
        return type;
    }

    public int hazardLevel() {
        return hazardLevel;
    }

    public double temperature() {
        return temperature;
    }

    public double radiationLevel() {
        return radiationLevel;
    }
}
