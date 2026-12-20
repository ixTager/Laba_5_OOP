package serialization.dto;

import java.time.Instant;

public final class StationStateData {
    private final int maxModules;
    private final int currentModules;
    private final int environmentType;
    private final Instant saveTimestamp;

    public StationStateData(int maxModules, int currentModules, int environmentType,
                            Instant saveTimestamp) {
        if (maxModules <= 0)
            throw new IllegalArgumentException("Maximum modules must be positive");
        if (currentModules < 0 || currentModules > maxModules)
            throw new IllegalArgumentException("Invalid module count");
        if (saveTimestamp == null)
            throw new IllegalArgumentException("Save timestamp cannot be null");

        this.maxModules = maxModules;
        this.currentModules = currentModules;
        this.environmentType = environmentType;
        this.saveTimestamp = saveTimestamp;
    }

    public int maxModules() {
        return maxModules;
    }

    public int currentModules() {
        return currentModules;
    }

    public int environmentType() {
        return environmentType;
    }

    public Instant saveTimestamp() {
        return saveTimestamp;
    }
}