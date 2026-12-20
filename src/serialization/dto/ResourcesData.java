package serialization.dto;

public final class ResourcesData {
    private final int energy;
    private final int oxygen;
    private final int safetyLevel;
    private final int fuel;
    private final int water;

    public ResourcesData(int energy, int oxygen, int safetyLevel, int fuel, int water) {
        if (energy < 0 || oxygen < 0 || fuel < 0 || water < 0)
            throw new IllegalArgumentException("Resources cannot be negative");
        if (safetyLevel < 0 || safetyLevel > 100)
            throw new IllegalArgumentException("Invalid safety level");

        this.energy = energy;
        this.oxygen = oxygen;
        this.safetyLevel = safetyLevel;
        this.fuel = fuel;
        this.water = water;
    }

    public int energy() {
        return energy;
    }

    public int oxygen() {
        return oxygen;
    }

    public int safetyLevel() {
        return safetyLevel;
    }

    public int fuel() {
        return fuel;
    }

    public int water() {
        return water;
    }
}