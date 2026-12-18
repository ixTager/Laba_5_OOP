package handler;

import command.Command;
import command.CommandReceiver;
import command.SetFormatCommand;

public class SetFormatHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public SetFormatHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("set_format"))
            return passToNext(input);

        if (parts.length != 2)
            throw new IllegalArgumentException("Usage: set_format <text|json|csv>");

        String format = parts[1].toLowerCase();

        if (!format.equals("text") && !format.equals("json") && !format.equals("csv"))
            throw new IllegalArgumentException("Unknown format: " + format);

        return new SetFormatCommand(commandReceiver, format);
    }
}