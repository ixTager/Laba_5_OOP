package command;

public class LoadStationCommand implements Command {
    private final CommandReceiver receiver;
    private final String filename;

    public LoadStationCommand(CommandReceiver receiver, String filename) {
        if (receiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be null or empty");

        this.receiver = receiver;
        this.filename = filename;
    }

    @Override
    public void execute() {
        receiver.loadStation(filename);
        System.out.println("Состояние станции загружено из " + filename);
    }
}
