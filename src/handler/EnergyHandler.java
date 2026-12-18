package handler;

import command.Command;
import command.CommandReceiver;
import command.DistributeEnergyCommand;

public class EnergyHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public EnergyHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        int moduleId;
        int percent;

        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("energy"))
            return passToNext(input);

        if (parts.length != 3)
            throw new IllegalArgumentException("Usage: energy <index> <percent>");

        try {
            moduleId = Integer.parseInt(parts[1]);
            percent = Integer.parseInt(parts[2]);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Module index and percent must be integers", e);
        }

        if (moduleId < 0)
            throw new IllegalArgumentException("Module index cannot be negative");
        if (percent <= 0 || percent > 100)
            throw new IllegalArgumentException("Percent must be between 1 and 100");

        return new DistributeEnergyCommand(commandReceiver, moduleId, percent);
    }
}