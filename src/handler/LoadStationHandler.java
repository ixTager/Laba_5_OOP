package handler;

import command.Command;
import command.CommandReceiver;
import command.LoadStationCommand;

public class LoadStationHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public LoadStationHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("load"))
            return passToNext(input);

        if (parts.length != 2)
            throw new IllegalArgumentException("Usage: load <filename>");

        return new LoadStationCommand(commandReceiver, parts[1]);
    }
}
