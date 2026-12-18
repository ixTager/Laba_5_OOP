package handler;

import command.Command;
import command.CommandReceiver;
import command.SetLoggerCommand;

public class SetLoggerHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public SetLoggerHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+", 3);

        if (!parts[0].equalsIgnoreCase("set_logger"))
            return passToNext(input);

        if (parts.length < 2)
            throw new IllegalArgumentException("Usage: set_logger <console|file|null> [filePath]");

        String type = parts[1];

        if (type.equalsIgnoreCase("file")) {
            if (parts.length != 3)
                throw new IllegalArgumentException("Usage: set_logger file <filePath>");

            return new SetLoggerCommand(commandReceiver, type, parts[2]);
        }

        if (parts.length != 2)
            throw new IllegalArgumentException("Usage: set_logger <console|null>");

        if (!type.equalsIgnoreCase("console") && !type.equalsIgnoreCase("null"))
            throw new IllegalArgumentException("Unknown logger type: " + type);

        return new SetLoggerCommand(commandReceiver, type, null);
    }
}