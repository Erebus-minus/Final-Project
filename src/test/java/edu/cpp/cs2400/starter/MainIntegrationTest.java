
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class MainIntegrationTest {

    @TempDir
    Path tempDir;

    private String runApplication(String input) {

        InputStream originalInput = System.in;
        PrintStream originalOutput = System.out;

        ByteArrayInputStream simulatedInput =
            new ByteArrayInputStream(
                input.getBytes(StandardCharsets.UTF_8)
            );

        ByteArrayOutputStream capturedOutput =
            new ByteArrayOutputStream();

        try {

            System.setIn(simulatedInput);

            System.setOut(
                new PrintStream(
                    capturedOutput,
                    true,
                    StandardCharsets.UTF_8
                )
            );

            Main.main(new String[0]);

            return capturedOutput.toString(
                StandardCharsets.UTF_8
            );

        } finally {

            System.setIn(originalInput);
            System.setOut(originalOutput);
        }
    }

    @Test
    void testApplicationExit() {

        String output = runApplication("6\n");

        assertTrue(
            output.contains("PLAGIARISM DETECTION SYSTEM")
        );

        assertTrue(
            output.contains("Thank you for using")
        );
    }

    @Test
    void testInvalidMenuChoice() {

        String output =
            runApplication("hello\n6\n");

        assertTrue(
            output.contains("Invalid choice")
        );
    }

    @Test
    void testSampleDemo() {

        String output = runApplication(
            "4\n3\n5\n10\n3\nn\n6\n"
        );

        assertTrue(
            output.contains("TOTAL COMPARISONS: 6")
        );

        assertTrue(
            output.contains("Jaccard similarity: 100.00%")
        );

        assertTrue(
            output.contains("Jaccard similarity: 0.00%")
        );
    }

    @Test
    void testInvalidShingleSize() {

        String output = runApplication(
            "4\n0\nhello\n3\n6\n"
        );

        assertTrue(
            output.contains("Value must be at least 1")
        );

        assertTrue(
            output.contains("Invalid integer")
        );

        assertTrue(
            output.contains("Shingle size updated to 3")
        );
    }

    @Test
    void testMissingFile() {

        String missingPath =
            tempDir.resolve("missing.txt").toString();

        String output = runApplication(
            "1\n" +
            missingPath + "\n" +
            missingPath + "\n" +
            "6\n"
        );

        assertTrue(
            output.contains("File error:")
        );

        assertTrue(
            output.contains("Thank you for using")
        );
    }

    @Test
    void testReportExport() throws IOException {

        Path first = tempDir.resolve("first.txt");
        Path second = tempDir.resolve("second.txt");
        Path report = tempDir.resolve("report.txt");

        Files.writeString(first, "a b c d");
        Files.writeString(second, "b c d e");

        String output = runApplication(
            "4\n2\n" +
            "5\n10\n" +
            "1\n" +
            first + "\n" +
            second + "\n" +
            "y\n" +
            report + "\n" +
            "4\n3\n" +
            "6\n"
        );

        assertTrue(Files.exists(report));

        String savedReport = Files.readString(report);

        assertTrue(
            savedReport.contains("50.00%")
        );

        assertTrue(
            output.contains("Report saved to:")
        );
    }

    @Test
    void testPreventFileOverwrite() throws IOException {

        Path first = tempDir.resolve("first.txt");
        Path second = tempDir.resolve("second.txt");

        Files.writeString(first, "a b c d");
        Files.writeString(second, "b c d e");

        String output = runApplication(
            "4\n2\n" +
            "1\n" +
            first + "\n" +
            second + "\n" +
            "y\n" +
            first + "\n" +
            "4\n3\n" +
            "6\n"
        );

        assertEquals(
            "a b c d",
            Files.readString(first)
        );

        assertTrue(
            output.contains("File error:")
        );
    }

    @Test
    void testEndOfInput() {

        String output = runApplication("");

        assertTrue(
            output.contains("Thank you for using")
        );
    }
}
