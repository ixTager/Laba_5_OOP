package command;

public class SetLoggerCommand implements Command {
    private final CommandReceiver receiver;
    private final String type;
    private final String filePath;

    public SetLoggerCommand(CommandReceiver receiver, String type, String filePath) {
        if (receiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.receiver = receiver;
        this.type = type;
        this.filePath = filePath;
    }

    @Override
    public void execute() {
        receiver.setLogger(type, filePath);
    }
}