package log.impl.logger;

import log.Logger;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public class FileLogger extends Logger {
    private final Path filePath;
    private boolean failureReported = false;

    public FileLogger() {
        this(Path.of("station.log"));
    }

    public FileLogger(Path filePath) {
        if (filePath == null)
            throw new IllegalArgumentException("FilePath cannot be null");

        this.filePath = filePath;

        try (BufferedWriter ignored = openWriter()) {}
        catch (IOException e) {
            throw new IllegalArgumentException("Cannot open log file: " + filePath, e);
        }
    }

    private BufferedWriter openWriter() throws IOException {
        return Files.newBufferedWriter(filePath, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    @Override
    protected void write(String message) {
        try (BufferedWriter writer = openWriter()) {
            writer.write(message);
            writer.newLine();
        }
        catch (IOException e) {
            if (!failureReported) {
                System.err.println("Log write failed (" + filePath + "): " + e.getMessage());
                failureReported = true;
            }
            return;
        }

        failureReported = false;
    }
}
