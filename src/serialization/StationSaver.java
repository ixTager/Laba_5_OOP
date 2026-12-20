package serialization;

import station.Station;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;

public class StationSaver {
    private String calculateChecksum(String data) {
        CRC32 crc32 = new CRC32();
        crc32.update(data.getBytes(StandardCharsets.UTF_8));

        return Long.toHexString(crc32.getValue());
    }

    public void save(Station station, String filename) throws IOException {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");

        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be empty");

        StationMemento memento = station.createMemento();
        String data = StationSerializer.serialize(memento);

        String checksum = calculateChecksum(data);

        String fileContent = "STATION_SAVE_V1\n" + "CHECKSUM:" + checksum + "\n" + data;

        Files.writeString(Path.of(filename), fileContent, StandardCharsets.UTF_8);
    }
}