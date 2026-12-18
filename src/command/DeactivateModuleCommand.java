package command;

public class DeactivateModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleIndex;

    public DeactivateModuleCommand(CommandReceiver commandReceiver, int moduleIndex) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
        this.moduleIndex = moduleIndex;
    }

    @Override
    public void execute() {
        commandReceiver.deactivateModule(moduleIndex);
        System.out.println("Деактивирован модуль с индексом " + moduleIndex);
    }
}
