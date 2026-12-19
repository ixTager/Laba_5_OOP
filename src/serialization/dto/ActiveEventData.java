package serialization.dto;

public final class ActiveEventData {
    private final String type;
    private final int strength;
    private final long remainingTime;
    private final int affectedModuleId;

    public ActiveEventData(String type, int strength, long remainingTime, int affectedModuleId) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Event type cannot be empty");
        if (strength < 0)
            throw new IllegalArgumentException("Event strength cannot be negative");
        if (remainingTime < 0)
            throw new IllegalArgumentException("Remaining time cannot be negative");
        if (affectedModuleId <= 0)
            throw new IllegalArgumentException("Affected module ID must be positive");

        this.type = type;
        this.strength = strength;
        this.remainingTime = remainingTime;
        this.affectedModuleId = affectedModuleId;
    }

    public String type() {
        return type;
    }

    public int strength() {
        return strength;
    }

    public long remainingTime() {
        return remainingTime;
    }

    public int affectedModuleId() {
        return affectedModuleId;
    }
}
