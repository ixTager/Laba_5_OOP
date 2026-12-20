package serialization;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class StationLoader {
    public StationMemento load(String filename) throws IOException {
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be empty");
        if (!FileValidator.validate(filename))
            throw new IllegalArgumentException("Save file validation failed");

        String fileContent = Files.readString(Path.of(filename), StandardCharsets.UTF_8);

        String[] parts = fileContent.split("\n", 3);

        if (parts.length != 3)
            throw new IllegalArgumentException("Invalid save file format");

        String signature = parts[0].replace("\r", "");
        String checksumLine = parts[1].replace("\r", "");
        String json = parts[2];

        if (!FileValidator.validateSignature(signature))
            throw new IllegalArgumentException("Invalid file signature");

        if (!checksumLine.startsWith("CHECKSUM:"))
            throw new IllegalArgumentException("Missing checksum");

        String checksum = checksumLine.substring("CHECKSUM:".length());

        if (!FileValidator.validateChecksum(json, checksum))
            throw new IllegalArgumentException("Checksum validation failed");

        StationMemento memento = StationSerializer.deserialize(json);

        if (!FileValidator.validateVersion(memento.getVersion()))
            throw new IllegalArgumentException("Unsupported save version");

        return memento;
    }
}
