package serialization;

import java.nio.charset.StandardCharsets;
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
}
