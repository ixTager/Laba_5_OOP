
package serialization.dto;

public final class ActiveEventData {
    private final String type;
    private final int strength;
    private final long remainingTime;
    private final int affectedModuleIndex;

    public ActiveEventData(String type, int strength, long remainingTime, int affectedModuleIndex) {
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Event type cannot be empty");
        if (strength < 0)
            throw new IllegalArgumentException("Event strength cannot be negative");
        if (remainingTime < 0)
            throw new IllegalArgumentException("Remaining time cannot be negative");
        if (affectedModuleIndex < 0)
            throw new IllegalArgumentException("Affected module index cannot be negative");

        this.type = type;
        this.strength = strength;
        this.remainingTime = remainingTime;
        this.affectedModuleIndex = affectedModuleIndex;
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

    public int affectedModuleIndex() {
        return affectedModuleIndex;
    }
}