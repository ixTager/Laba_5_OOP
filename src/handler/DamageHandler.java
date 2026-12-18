package handler;

import command.Command;
import command.CommandReceiver;
import command.DamageCommand;

public class DamageHandler extends Handler {
    private static final int DAMAGE_AMOUNT = 20;

    private final CommandReceiver commandReceiver;

    public DamageHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("damage"))
            return passToNext(input);
        if (parts.length != 2)
            throw new IllegalArgumentException("Usage: damage <index>");

        int moduleIndex;

        try {
            moduleIndex = Integer.parseInt(parts[1]);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Module index must be an integer", e);
        }

        if (moduleIndex < 0)
            throw new IllegalArgumentException("Module index cannot be negative");

        return new DamageCommand(commandReceiver, moduleIndex, DAMAGE_AMOUNT);
    }
}