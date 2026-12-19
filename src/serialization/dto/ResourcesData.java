package serialization.dto;

public final class ResourcesData {
    private final int stationEnergy;
    private final int oxygenLevel;
    private final int safetyLevel;

    public ResourcesData(int stationEnergy, int oxygenLevel, int safetyLevel) {
        if (stationEnergy < 0)
            throw new IllegalArgumentException("Station energy cannot be negative");
        if (oxygenLevel < -1 || oxygenLevel > 100)
            throw new IllegalArgumentException("Invalid oxygen level");
        if (safetyLevel < 0 || safetyLevel > 100)
            throw new IllegalArgumentException("Invalid safety level");

        this.stationEnergy = stationEnergy;
        this.oxygenLevel = oxygenLevel;
        this.safetyLevel = safetyLevel;
    }

    public int stationEnergy() {
        return stationEnergy;
    }

    public int oxygenLevel() {
        return oxygenLevel;
    }

    public int safetyLevel() {
        return safetyLevel;
    }
}
