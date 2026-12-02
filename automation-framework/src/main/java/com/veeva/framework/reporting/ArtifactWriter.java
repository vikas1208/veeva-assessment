package com.veeva.framework.reporting;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ArtifactWriter {
    private ArtifactWriter() {
    }

    public static Path writeText(String fileName, String content) {
        return write(fileName, content);
    }

    public static Path writeCsv(String fileName, String csvContent) {
        return write(fileName, csvContent);
    }

    private static Path write(String fileName, String content) {
        Path outputDirectory = Path.of("target", "artifacts");
        try {
            Files.createDirectories(outputDirectory);
            Path file = outputDirectory.resolve(fileName);
            Files.writeString(file, content, StandardCharsets.UTF_8);
            return file;
        } catch (IOException exception) {
            throw new IllegalStateException("Unable to write artifact " + fileName, exception);
        }
    }
}
