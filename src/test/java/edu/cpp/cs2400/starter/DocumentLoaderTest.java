
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class DocumentLoaderTest {

    @TempDir
    Path tempDir;

    @Test
    void testLoadValidFile() throws IOException {

        Path file = tempDir.resolve("essay.txt");

        Files.writeString(
            file, "Hello world", StandardCharsets.UTF_8
        );

        Document doc = DocumentLoader.load("DOC001", file);

        assertEquals("DOC001", doc.getId());
        assertEquals("essay.txt", doc.getSourceLabel());
        assertEquals("Hello world", doc.getContent());
    }

    @Test
    void testLoadEmptyFile() throws IOException {

        Path file = tempDir.resolve("empty.txt");

        Files.createFile(file);

        Document doc = DocumentLoader.load("DOC002", file);

        assertEquals("", doc.getContent());
    }

    @Test
    void testMissingFile() {

        Path file = tempDir.resolve("missing.txt");

        assertThrows(
            IOException.class,
            () -> DocumentLoader.load("DOC003", file)
        );
    }

    @Test
    void testNullPath() {

        assertThrows(
            IllegalArgumentException.class,
            () -> DocumentLoader.load("DOC004", null)
        );
    }

    @Test
    void testDirectoryInsteadOfFile() {

        assertThrows(
            IOException.class,
            () -> DocumentLoader.load("DOC005", tempDir)
        );
    }

    @Test
    void testUnicodeContent() throws IOException {

        Path file = tempDir.resolve("unicode.txt");

        String text = "México, español, café, niño";

        Files.writeString(
            file, text, StandardCharsets.UTF_8
        );

        Document doc = DocumentLoader.load("DOC006", file);

        assertEquals(text, doc.getContent());
    }
}
