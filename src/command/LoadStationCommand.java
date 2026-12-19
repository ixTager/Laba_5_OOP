package command;

import serialization.StationLoader;
import serialization.StationMemento;
import station.Station;

import java.io.IOException;

public class LoadStationCommand implements Command {
    private final Station station;
    private final StationLoader stationLoader;
    private final String filename;

    public LoadStationCommand(Station station, String filename) {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be null or empty");

        this.station = station;
        this.stationLoader = new StationLoader();
        this.filename = filename;
    }

    @Override
    public void execute() {
        try {
            StationMemento memento = stationLoader.load(filename);
            station.restore(memento);
            System.out.println("Состояние станции загружено из " + filename);
        }
        catch (IOException e) {
            throw new RuntimeException("Не удалось загрузить состояние станции", e);
        }
    }
}
