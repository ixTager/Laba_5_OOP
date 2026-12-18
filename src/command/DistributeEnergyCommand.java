package command;

public class DistributeEnergyCommand implements Command {
    private final CommandReceiver commandReceiver;
    private final int moduleIndex;
    private final int percent;

    public DistributeEnergyCommand(CommandReceiver commandReceiver, int moduleIndex, int percent) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");
        if (moduleIndex < 0)
            throw new IllegalArgumentException("Module index cannot be negative");
        if (percent < 1 || percent > 100)
            throw new IllegalArgumentException("Percent must be between 1 and 100");

        this.commandReceiver = commandReceiver;
        this.moduleIndex = moduleIndex;
        this.percent = percent;
    }

    @Override
    public void execute() {
        if (commandReceiver.distributeEnergy(moduleIndex, percent))
            System.out.println("Модулю с индексом " + moduleIndex + " выдано " + percent
                    + "% его ёмкости из резерва станции");
        else
            System.out.println("Энергия не распределена: в резерве станции недостаточно энергии "
                    + "или у модуля нет свободной ёмкости");
    }
}
