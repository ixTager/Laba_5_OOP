package handler;

import command.Command;
import command.CommandReceiver;
import command.StatusCommand;

public class StatusHandler extends Handler {
    private final CommandReceiver commandReceiver;

    public StatusHandler(CommandReceiver commandReceiver) {
        if (commandReceiver == null)
            throw new IllegalArgumentException("CommandReceiver cannot be null");

        this.commandReceiver = commandReceiver;
    }

    @Override
    public Command handle(String input) {
        Integer moduleId = null;
        
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("status"))
            return passToNext(input);

        if (parts.length > 2)
            throw new IllegalArgumentException("Usage: status [index]");

        if (parts.length == 2) {
            try {
                moduleId = Integer.parseInt(parts[1]);
            }
            catch (NumberFormatException e) {
                throw new IllegalArgumentException("Module index must be an integer", e);
            }

            if (moduleId < 0)
                throw new IllegalArgumentException("Module index cannot be negative");
        }

        return new StatusCommand(commandReceiver, moduleId);
    }
}