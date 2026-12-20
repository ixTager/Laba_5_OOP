package serialization.dto;

public final class ModuleData {
    private final int id;
    private final String name;
    private final String type;
    private final int health;
    private final int maxHealth;
    private final boolean isActive;
    private final int positionIndex;
    private final int efficiency;
    private final int capacity;
    private final int energyReserve;
    private final int energyConsumption;

    public ModuleData(int id, String name, String type, int health, int maxHealth, boolean isActive,
                      int positionIndex, int efficiency, int capacity, int energyReserve,
                      int energyConsumption) {
        if (id <= 0)
            throw new IllegalArgumentException("Module ID must be positive");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Module name cannot be empty");
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Module type cannot be empty");
        if (maxHealth <= 0)
            throw new IllegalArgumentException("Max health must be positive");
        if (health < 0 || health > maxHealth)
            throw new IllegalArgumentException("Health must be between 0 and max health");
        if (positionIndex < 0)
            throw new IllegalArgumentException("Position index cannot be negative");
        if (efficiency < 0)
            throw new IllegalArgumentException("Efficiency cannot be negative");
        if (capacity < 0)
            throw new IllegalArgumentException("Capacity cannot be negative");
        if (energyReserve < 0 || energyReserve > capacity)
            throw new IllegalArgumentException("Module energy must be between 0 and capacity");
        if (energyConsumption < 0)
            throw new IllegalArgumentException("Energy consumption cannot be negative");

        this.id = id;
        this.name = name;
        this.type = type;
        this.health = health;
        this.maxHealth = maxHealth;
        this.isActive = isActive;
        this.positionIndex = positionIndex;
        this.efficiency = efficiency;
        this.capacity = capacity;
        this.energyReserve = energyReserve;
        this.energyConsumption = energyConsumption;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public int getHealth() {
        return health;
    }

    public int getMaxHealth() {
        return maxHealth;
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

    public int getEnergyReserve() {
        return energyReserve;
    }

    public int getEnergyConsumption() {
        return energyConsumption;
    }
}
