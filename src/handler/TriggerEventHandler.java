package handler;

import command.Command;
import command.CommandReceiver;
import command.TriggerEventCommand;

public class TriggerEventHandler extends Handler {
    private static final int DEFAULT_STRENGTH = 3;
    private static final long DEFAULT_DURATION = 5;
    private static final int DEFAULT_MODULE_INDEX = 0;

    private final CommandReceiver commandReceiver;

    public TriggerEventHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("trigger"))
            return passToNext(input);

        String usage = "Usage: trigger event <type> [strength] [duration] [moduleIndex]";

        if (parts.length < 3 || parts.length > 6 || !parts[1].equalsIgnoreCase("event"))
            throw new IllegalArgumentException(usage);

        try {
            int strength = parts.length > 3 ? Integer.parseInt(parts[3]) : DEFAULT_STRENGTH;
            long duration = parts.length > 4 ? Long.parseLong(parts[4]) : DEFAULT_DURATION;
            int moduleIndex = parts.length > 5 ? Integer.parseInt(parts[5]) : DEFAULT_MODULE_INDEX;

            return new TriggerEventCommand(commandReceiver, parts[2], strength, duration, moduleIndex);
        }
        catch (NumberFormatException e) {
            throw new IllegalArgumentException("Strength, duration and module index must be integers", e);
        }
    }
}