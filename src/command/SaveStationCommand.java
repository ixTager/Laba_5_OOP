package command;

import serialization.StationSaver;
import station.Station;

import java.io.IOException;

public class SaveStationCommand implements Command {
    private final Station station;
    private final StationSaver stationSaver;
    private final String filename;

    public SaveStationCommand(Station station, String filename) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be empty");

        this.station = station;
        this.stationSaver = new StationSaver();
        this.filename = filename;
    }

    @Override
    public void execute() {
        try {
            stationSaver.save(station, filename);
            System.out.println("Состояние станции сохранено в " + filename);
        }
        catch (IOException e) {
            throw new RuntimeException("Не удалось сохранить состояние станции", e);
        }
    }
}
