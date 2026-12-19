package serialization.dto;

import java.time.Instant;
import java.util.Set;

public final class StationStateData {
    private final int maxModules;
    private final int currentModules;
    private final int totalDamage;
    private final int damageEvents;
    private final int activations;
    private final int moduleEnergyConsumed;
    private final int stationEnergyConsumed;
    private final Set<Integer> destroyedModuleIds;
    private final Instant savedAt;

    public StationStateData(int maxModules, int currentModules, int totalDamage, int damageEvents,
                            int activations, int moduleEnergyConsumed, int stationEnergyConsumed,
                            Set<Integer> destroyedModuleIds, Instant savedAt) {
        if (maxModules <= 0)
            throw new IllegalArgumentException("Maximum modules must be positive");
        if (currentModules < 0 || currentModules > maxModules)
            throw new IllegalArgumentException("Invalid module count");
        if (totalDamage < 0 || damageEvents < 0 || activations < 0
                || moduleEnergyConsumed < 0 || stationEnergyConsumed < 0)
            throw new IllegalArgumentException("Statistics cannot be negative");
        if (destroyedModuleIds == null)
            throw new IllegalArgumentException("Destroyed module IDs cannot be null");
        if (savedAt == null)
            throw new IllegalArgumentException("Save timestamp cannot be null");

        this.maxModules = maxModules;
        this.currentModules = currentModules;
        this.totalDamage = totalDamage;
        this.damageEvents = damageEvents;
        this.activations = activations;
        this.moduleEnergyConsumed = moduleEnergyConsumed;
        this.stationEnergyConsumed = stationEnergyConsumed;
        this.destroyedModuleIds = Set.copyOf(destroyedModuleIds);
        this.savedAt = savedAt;
    }

    public int maxModules() {
        return maxModules;
    }

    public int currentModules() {
        return currentModules;
    }

    public int totalDamage() {
        return totalDamage;
    }

    public int damageEvents() {
        return damageEvents;
    }

    public int activations() {
        return activations;
    }

    public int moduleEnergyConsumed() {
        return moduleEnergyConsumed;
    }

    public int stationEnergyConsumed() {
        return stationEnergyConsumed;
    }

    public Set<Integer> destroyedModuleIds() {
        return destroyedModuleIds;
    }

    public Instant savedAt() {
        return savedAt;
    }
}
