package handler;

import command.Command;
import command.HelpCommand;

public class HelpHandler extends Handler {

    @Override
    public Command handle(String input) {
        if (input == null || input.isBlank())
            return passToNext(input);

        String[] parts = input.trim().split("\\s+");

        if (!parts[0].equalsIgnoreCase("help"))
            return passToNext(input);

        if (parts.length != 1)
            throw new IllegalArgumentException("Usage: help");

        return new HelpCommand();
    }
}