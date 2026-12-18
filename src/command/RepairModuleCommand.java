package command;

public class RepairModuleCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleIndex;
    private final int amount;

    public RepairModuleCommand(CommandReceiver commandReceiver, int moduleIndex, int amount) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (amount <= 0)
            throw new IllegalArgumentException("Amount must be positive");

        this.commandReceiver = commandReceiver;
        this.moduleIndex = moduleIndex;
        this.amount = amount;
    }


    @Override
    public void execute() {
        if (!commandReceiver.repairModule(moduleIndex, amount))
            System.out.println("Ремонт не выполнен: модуль с индексом " + moduleIndex +
                    " не повреждён или действие запрещено окружением");
    }
}
