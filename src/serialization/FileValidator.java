package serialization;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Collectors;
import java.util.zip.CRC32;

public final class FileValidator {
    public static final String SIGNATURE = "STATION_SAVE_V1";
    public static final String CHECKSUM_PREFIX = "CHECKSUM:";
    private static final int SUPPORTED_VERSION = StationMemento.CURRENT_VERSION;

    private FileValidator() {}

    public static boolean validateSignature(String signature) {
        return SIGNATURE.equals(signature);
    }

    public static boolean validateVersion(int version) {
        return version == SUPPORTED_VERSION;
    }

    public static String calculateChecksum(String data) {
        CRC32 crc32 = new CRC32();
        crc32.update(data.getBytes(StandardCharsets.UTF_8));

        return String.format("%08x", crc32.getValue());
    }

    public static boolean validateChecksum(String data, String checksum) {
        if (data == null || checksum == null)
            return false;

        try {
            CRC32 crc32 = new CRC32();
            crc32.update(data.getBytes(StandardCharsets.UTF_8));

            return crc32.getValue() == Long.parseLong(checksum.trim(), 16);
        }
        catch (NumberFormatException e) {
            return false;
        }
    }

    public static String readFile(String filename) throws IOException {
        if (filename == null || filename.isEmpty())
            throw new IOException("Filename cannot be null or empty");

        Path path = Path.of(filename);

        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return reader.lines().collect(Collectors.joining("\n"));
        }
    }

    public static String check(String fileContent) throws IOException {
        if (fileContent == null)
            throw new IOException("File content cannot be null");

        String[] parts = fileContent.split("\n", 3);

        if (parts.length != 3)
            return "Invalid save file format";

        if (!validateSignature(parts[0].replace("\r", "")))
            return "Invalid file signature";

        String checksumLine = parts[1].replace("\r", "");

        if (!checksumLine.startsWith(CHECKSUM_PREFIX))
            return "Missing checksum";

        if (!validateChecksum(parts[2], checksumLine.substring(CHECKSUM_PREFIX.length())))
            return "Checksum validation failed";

        try {
            StationMemento memento = StationSerializer.deserialize(parts[2]);

            if (!validateVersion(memento.getVersion()))
                return "Unsupported save version: " + memento.getVersion();
        }
        catch (RuntimeException e) {
            return "Invalid save structure: " + e.getMessage();
        }

        return null;
    }

    public static boolean validate(String filename) {
        if (filename == null || filename.isBlank())
            return false;

        try {
            Path path = Path.of(filename);

            if (!Files.isRegularFile(path) || !Files.isReadable(path))
                return false;

            return check(readFile(filename)) == null;
        }
        catch (IOException | RuntimeException e) {
            return false;
        }
    }
}
