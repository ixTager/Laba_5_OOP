package serialization;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.zip.CRC32;

public final class FileValidator {
    private static final String SIGNATURE = "STATION_SAVE_V1";
    private static final int SUPPORTED_VERSION = 1;

    private FileValidator() {}

    public static boolean validateSignature(String signature) {
        return SIGNATURE.equals(signature);
    }

    public static boolean validateVersion(int version) {
        return version == SUPPORTED_VERSION;
    }

    public static boolean validateChecksum(String data, String checksum) {
        if (data == null || checksum == null)
            return false;

        CRC32 crc32 = new CRC32();
        crc32.update(data.getBytes(StandardCharsets.UTF_8));

        String calculatedChecksum = Long.toHexString(crc32.getValue());

        return calculatedChecksum.equalsIgnoreCase(checksum);
    }

    public static boolean validate(String filename) {
        if (filename == null || filename.isBlank())
            return false;

        try {
            Path path = Path.of(filename);

            if (!Files.isRegularFile(path) || !Files.isReadable(path))
                return false;

            String fileContent = Files.readString(path, StandardCharsets.UTF_8);
            String[] parts = fileContent.split("\n", 3);

            if (parts.length != 3)
                return false;

            String signature = parts[0].replace("\r", "");
            String checksumLine = parts[1].replace("\r", "");
            String json = parts[2];

            if (!validateSignature(signature))
                return false;

            if (!checksumLine.startsWith("CHECKSUM:"))
                return false;

            String checksum = checksumLine.substring("CHECKSUM:".length());

            if (!validateChecksum(json, checksum))
                return false;

            StationMemento memento = StationSerializer.deserialize(json);

            return validateVersion(memento.getVersion());
        }
        catch (IOException | RuntimeException e) {
            return false;
        }
    }
}
