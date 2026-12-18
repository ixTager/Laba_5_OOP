package command;

public class StatusCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final Integer moduleIndex;

    public StatusCommand(CommandReceiver commandReceiver, Integer moduleIndex) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleIndex = moduleIndex;
    }

    @Override
    public void execute() {
        String status = commandReceiver.getStatus(moduleIndex);

        if (moduleIndex == null)
            System.out.println(status);
        else
            System.out.println("Статус модуля с индексом " + moduleIndex + " - " + status);
    }
}
