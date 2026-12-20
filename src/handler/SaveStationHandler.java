package handler;

import command.Command;
import command.SaveStationCommand;
import station.Station;

public class SaveStationHandler extends Handler {
    private final Station station;

    public SaveStationHandler(Station station) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");

        this.station = station;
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

        return new SaveStationCommand(station, parts[1]);
    }
}
