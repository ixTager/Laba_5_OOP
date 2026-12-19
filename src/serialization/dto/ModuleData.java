package serialization.dto;

import module.ModuleState;

public final class ModuleData {
    private final int id;
    private final String type;
    private final String name;
    private final int efficiency;
    private final int energyReserve;
    private final ModuleState state;
    private final int durability;
    private final int maxDurability;
    private final int energyConsumption;
    private final int capacity;
    private final int position;

    public ModuleData(int id, String type, String name, int efficiency, int energyReserve,
                      ModuleState state, int durability, int maxDurability, int energyConsumption,
                      int capacity, int position) {
        if (id <= 0)
            throw new IllegalArgumentException("Module ID must be positive");
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Module type cannot be empty");
        if (name == null || name.isBlank())
            throw new IllegalArgumentException("Module name cannot be empty");
        if (state == null)
            throw new IllegalArgumentException("Module state cannot be null");
        if (efficiency < 0)
            throw new IllegalArgumentException("Efficiency cannot be negative");
        if (maxDurability <= 0 || durability < 0 || durability > maxDurability)
            throw new IllegalArgumentException("Invalid durability");
        if (energyConsumption < 0 || capacity < 0 || energyReserve < 0 || energyReserve > capacity)
            throw new IllegalArgumentException("Invalid energy parameters");
        if (position < 0)
            throw new IllegalArgumentException("Position cannot be negative");

        this.id = id;
        this.type = type;
        this.name = name;
        this.efficiency = efficiency;
        this.energyReserve = energyReserve;
        this.state = state;
        this.durability = durability;
        this.maxDurability = maxDurability;
        this.energyConsumption = energyConsumption;
        this.capacity = capacity;
        this.position = position;
    }

    public int getId() {
        return id;
    }

    public String getType() {
        return type;
    }

    public String getName() {
        return name;
    }

    public int getEfficiency() {
        return efficiency;
    }

    public int getEnergyReserve() {
        return energyReserve;
    }

    public ModuleState getState() {
        return state;
    }

    public int getDurability() {
        return durability;
    }

    public int getMaxDurability() {
        return maxDurability;
    }

    public int getEnergyConsumption() {
        return energyConsumption;
    }

    public int getCapacity() {
        return capacity;
    }

    public int position() {
        return position;
    }
}
