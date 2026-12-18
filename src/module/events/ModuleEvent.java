package module.events;

import java.time.Instant;

public class ModuleEvent {
    private final ModuleEventType type;
    private final Instant timestamp;
    private final int moduleId;
    private final int amount;

    public ModuleEvent(ModuleEventType type, int moduleId, int amount) {
        this.type = type;
        this.moduleId = moduleId;
        this.amount = amount;
        this.timestamp = Instant.now();
    }

    public ModuleEventType getType() {
        return type;
    }

    public int getModuleId() {
        return moduleId;
    }

    public int getAmount() {
        return amount;
    }

    public Instant getTimestamp() {
        return timestamp;
    }
}