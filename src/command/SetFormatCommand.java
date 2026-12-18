package command;

public class SetFormatCommand implements Command {
    private final CommandReceiver receiver;
    private final String format;

    public SetFormatCommand(CommandReceiver receiver, String format) {
        if (receiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.receiver = receiver;
        this.format = format;
    }

    @Override
    public void execute() {
        receiver.setFormat(format);
    }
}