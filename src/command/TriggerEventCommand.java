package command;

public class TriggerEventCommand implements Command {
    private final CommandReceiver receiver;
    private final String type;
    private final int strength;
    private final long duration;
    private final int moduleIndex;

    public TriggerEventCommand(CommandReceiver receiver, String type,
                               int strength, long duration, int moduleIndex) {
        if (receiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (type == null || type.isBlank())
            throw new IllegalArgumentException("Event type cannot be empty");
        if (strength < 0)
            throw new IllegalArgumentException("Strength cannot be negative");
        if (duration < 0)
            throw new IllegalArgumentException("Duration cannot be negative");
        if (moduleIndex < 0)
            throw new IllegalArgumentException("Module index cannot be negative");

        this.receiver = receiver;
        this.type = type;
        this.strength = strength;
        this.duration = duration;
        this.moduleIndex = moduleIndex;
    }

    @Override
    public void execute() {
        receiver.triggerEvent(type, strength, duration, moduleIndex);
    }
}
