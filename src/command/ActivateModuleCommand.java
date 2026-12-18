package command;

public class ActivateModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleIndex;

    public ActivateModuleCommand(CommandReceiver commandReceiver, int moduleIndex) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleIndex = moduleIndex;
    }

    @Override
    public void execute() {
        commandReceiver.activateModule(moduleIndex);
        System.out.println("Активирован модуль с индексом " + moduleIndex);
    }
}
