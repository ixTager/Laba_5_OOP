package handler;

import command.Command;
import command.CommandReceiver;
import command.MoveModuleCommand;

public class MoveHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public MoveHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        int fromIndex;
        int toIndex;

        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("move"))
            return passToNext(input);

        if (parts.length != 3)
            throw new IllegalArgumentException("Usage: move <fromIndex> <toIndex>");

        try {
            fromIndex = Integer.parseInt(parts[1]);
            toIndex = Integer.parseInt(parts[2]);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Indexes must be integers", e);
        }

        if (fromIndex < 0 || toIndex < 0)
            throw new IllegalArgumentException("Indexes cannot be negative");

        return new MoveModuleCommand(commandReceiver, fromIndex, toIndex);
    }
}