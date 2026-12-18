package command;

public class MoveModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int fromIndex;
    private final int toIndex;

    public MoveModuleCommand(CommandReceiver commandReceiver, int fromIndex, int toIndex) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (fromIndex < 0 || toIndex < 0)
            throw new IllegalArgumentException("Indexes cannot be negative");

        this.commandReceiver = commandReceiver;
        this.fromIndex = fromIndex;
        this.toIndex = toIndex;
    }

    @Override
    public void execute() {
        commandReceiver.moveModule(fromIndex, toIndex);
        System.out.println("Модуль перемещён: позиция " + fromIndex + " -> " + toIndex);
    }
}
