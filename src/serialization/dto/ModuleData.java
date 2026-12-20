package serialization.dto;

public final class ModuleData {
    private final String type;
    private final int health;
    private final boolean isActive;
    private final int positionIndex;
    private final int efficiency;
    private final int capacity;

    public ModuleData(String type, int health, boolean isActive,
                      int positionIndex, int efficiency, int capacity) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Module type cannot be empty");
        if (health < 0)
            throw new IllegalArgumentException("Health cannot be negative");
        if (positionIndex < 0)
            throw new IllegalArgumentException("Position index cannot be negative");
        if (efficiency < 0)
            throw new IllegalArgumentException("Efficiency cannot be negative");
        if (capacity < 0)
            throw new IllegalArgumentException("Capacity cannot be negative");

        this.type = type;
        this.health = health;
        this.isActive = isActive;
        this.positionIndex = positionIndex;
        this.efficiency = efficiency;
        this.capacity = capacity;
    }

    public String getType() {
        return type;
    }

    public int getHealth() {
        return health;
    }

    public boolean isActive() {
        return isActive;
    }

    public int getPositionIndex() {
        return positionIndex;
    }

    public int getEfficiency() {
        return efficiency;
    }

    public int getCapacity() {
        return capacity;
    }
}