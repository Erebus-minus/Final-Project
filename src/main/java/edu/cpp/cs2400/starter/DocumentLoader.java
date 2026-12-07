
package edu.cpp.cs2400.starter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

public final class DocumentLoader {

    private DocumentLoader() {
    }

    public static Document load(String id, Path path)
            throws IOException {

        if (path == null) {
            throw new IllegalArgumentException(
                "File path cannot be null."
            );
        }

        if (!Files.isRegularFile(path)) {
            throw new IOException(
                "Invalid or missing file: " + path
            );
        }

        String content = Files.readString(
            path, StandardCharsets.UTF_8
        );

        String sourceLabel = path.getFileName().toString();

        return new Document(id, sourceLabel, content);
    }
}
