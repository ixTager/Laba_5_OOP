package handler;

import command.Command;
import command.CommandReceiver;
import command.SaveStationCommand;

public class SaveStationHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public SaveStationHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("save"))
            return passToNext(input);

        if (parts.length != 2)
            throw new IllegalArgumentException("Usage: save <filename>");

        return new SaveStationCommand(commandReceiver, parts[1]);
    }
}
