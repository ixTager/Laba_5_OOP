package command;

public class SaveStationCommand implements Command {
    private final CommandReceiver receiver;
    private final String filename;

    public SaveStationCommand(CommandReceiver receiver, String filename) {
        if (receiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be empty");

        this.receiver = receiver;
        this.filename = filename;
    }

    @Override
    public void execute() {
        receiver.saveStation(filename);
        System.out.println("Состояние станции сохранено в " + filename);
    }
}
