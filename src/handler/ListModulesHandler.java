package handler;

import command.Command;
import command.CommandReceiver;
import command.StatusCommand;

public class ListModulesHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public ListModulesHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("list_modules"))
            return passToNext(input);

        if (parts.length != 1)
            throw new IllegalArgumentException("Usage: list_modules");

        return new StatusCommand(commandReceiver, null);
    }
}