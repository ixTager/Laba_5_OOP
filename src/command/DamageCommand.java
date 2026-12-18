package command;

public class DamageCommand implements Command {
    private final CommandReceiver receiver;
    private final int moduleIndex;
    private final int amount;

    public DamageCommand(CommandReceiver receiver, int moduleIndex, int amount) {
        if (receiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.receiver = receiver;
        this.moduleIndex = moduleIndex;
        this.amount = amount;
    }

    @Override
    public void execute() {
        receiver.damageModule(moduleIndex, amount);
    }
}