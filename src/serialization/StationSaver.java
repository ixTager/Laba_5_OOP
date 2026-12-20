package serialization;

import station.Station;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

public class StationSaver {
    public void save(Station station, String filename) throws IOException {
        if (station == null)
            throw new IllegalArgumentException("Station cannot be null");

        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be empty");

        save(station.createMemento(), filename);
    }

    public void save(StationMemento memento, String filename) throws IOException {
        if (memento == null)
            throw new IllegalArgumentException("Memento cannot be null");

        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be empty");

        String data = StationSerializer.serialize(memento);
        String checksum = FileValidator.calculateChecksum(data);

        Path target = Path.of(filename).toAbsolutePath();
        Path temp = target.resolveSibling(target.getFileName() + ".tmp");

        try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
            writer.write(FileValidator.SIGNATURE);
            writer.write("\n");
            writer.write(FileValidator.CHECKSUM_PREFIX + checksum);
            writer.write("\n");
            writer.write(data);
        }
        catch (IOException | RuntimeException e) {
            Files.deleteIfExists(temp);
            throw e;
        }

        try {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        }
        catch (AtomicMoveNotSupportedException e) {
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
