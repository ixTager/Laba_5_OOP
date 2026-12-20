package serialization;

import java.io.IOException;

public class StationLoader {
    public StationMemento load(String filename) throws IOException {
        if (filename == null || filename.isBlank())
            throw new IllegalArgumentException("Filename cannot be empty");

        String fileContent = FileValidator.readFile(filename);

        String problem = FileValidator.check(fileContent);

        if (problem != null)
            throw new IllegalArgumentException("Save file validation failed: " + problem);

        String[] parts = fileContent.split("\n", 3);
        String checksum = parts[1].replace("\r", "").substring(FileValidator.CHECKSUM_PREFIX.length());

        return StationSerializer.deserialize(parts[2]).withChecksum(checksum);
    }
}
