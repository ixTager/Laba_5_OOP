package handler;

import command.Command;
import command.CommandReceiver;
import command.RepairModuleCommand;

public class RepairHandler extends Handler {
    private static final int REPAIR_AMOUNT = 10;

    private final CommandReceiver commandReceiver;

    public RepairHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        int moduleIndex;

        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("repair"))
            return passToNext(input);

        if (parts.length != 2)
            throw new IllegalArgumentException("Usage: repair <index>");

        try {
            moduleIndex = Integer.parseInt(parts[1]);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Module index must be an integer", e);
        }

        if (moduleIndex < 0)
            throw new IllegalArgumentException("Module index cannot be negative");

        return new RepairModuleCommand(commandReceiver,moduleIndex, REPAIR_AMOUNT);
    }
}