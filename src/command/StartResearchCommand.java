package command;

public class StartResearchCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleIndex;
    private final int efficiencyBonus;

    public StartResearchCommand(CommandReceiver commandReceiver, int moduleIndex, int efficiencyBonus) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (moduleIndex < 0)
            throw new IllegalArgumentException("Module index cannot be negative");
        if (efficiencyBonus <= 0)
            throw new IllegalArgumentException("Efficiency bonus must be positive");

        this.commandReceiver = commandReceiver;
        this.moduleIndex = moduleIndex;
        this.efficiencyBonus = efficiencyBonus;
    }

    @Override
    public void execute() {
        if (!commandReceiver.startResearch(moduleIndex, efficiencyBonus))
            System.out.println("Исследование не выполнено: действие запрещено окружением");
    }
}
