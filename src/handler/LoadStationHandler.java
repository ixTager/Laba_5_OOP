
package handler;

import command.Command;
import command.LoadStationCommand;
import station.Station;

public class LoadStationHandler extends Handler {
    private final Station station;

    public LoadStationHandler(Station station) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");

        this.station = station;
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

        return new LoadStationCommand(station, parts[1]);
    }
}
