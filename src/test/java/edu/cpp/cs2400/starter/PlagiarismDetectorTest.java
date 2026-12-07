
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlagiarismDetectorTest {

    @TempDir
    Path tempDir;

    private Document createDocument(
            String id, String content) {

        return new Document(
            id, id + ".txt", content
        );
    }

    @Test
    void testShingleSize() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        assertEquals(3, detector.getShingleSize());
    }

    @Test
    void testInvalidShingleSize() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new PlagiarismDetector(0)
        );
    }

    @Test
    void testIdenticalDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        Document first = createDocument(
            "A", "The ocean contains many species."
        );

        Document second = createDocument(
            "B", "The ocean contains many species."
        );

        ComparisonResult result =
            detector.compare(first, second);

        assertEquals(1.0, result.getSimilarity(), 0.0001);
        assertEquals(3, result.getIntersectionSize());
    }

    @Test
    void testUnrelatedDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        Document first = createDocument(
            "A", "Ocean animals swim underwater."
        );

        Document second = createDocument(
            "B", "Computers process digital information."
        );

        ComparisonResult result =
            detector.compare(first, second);

        assertEquals(0.0, result.getSimilarity(), 0.0001);
        assertTrue(result.getMatchingShingles().isEmpty());
    }

    @Test
    void testPartialOverlap() {

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        Document first = createDocument(
            "A", "a b c d"
        );

        Document second = createDocument(
            "B", "b c d e"
        );

        ComparisonResult result =
            detector.compare(first, second);

        assertEquals(0.5, result.getSimilarity(), 0.0001);

        assertEquals(
            Set.of("b c", "c d"),
            result.getMatchingShingles()
        );
    }

    @Test
    void testNormalizationIntegration() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        Document first = createDocument(
            "A", "The ocean contains many species."
        );

        Document second = createDocument(
            "B", "THE OCEAN, CONTAINS MANY SPECIES!"
        );

        ComparisonResult result =
            detector.compare(first, second);

        assertEquals(1.0, result.getSimilarity(), 0.0001);
    }

    @Test
    void testEmptyDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        Document first = createDocument("A", "");
        Document second = createDocument("B", "");

        ComparisonResult result =
            detector.compare(first, second);

        assertTrue(Double.isNaN(result.getSimilarity()));
    }

    @Test
    void testShortDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        Document first = createDocument("A", "hello");
        Document second = createDocument("B", "hello");

        ComparisonResult result =
            detector.compare(first, second);

        assertTrue(Double.isNaN(result.getSimilarity()));
    }

    @Test
    void testCollisionSafety() {

        PlagiarismDetector detector =
            new PlagiarismDetector(1);

        Document first = createDocument("A", "an");
        Document second = createDocument("B", "c0");

        assertEquals("an".hashCode(), "c0".hashCode());

        ComparisonResult result =
            detector.compare(first, second);

        assertEquals(0.0, result.getSimilarity(), 0.0001);
        assertTrue(result.getMatchingShingles().isEmpty());
    }

    @Test
    void testCompareFiles() throws IOException {

        Path firstPath = tempDir.resolve("first.txt");
        Path secondPath = tempDir.resolve("second.txt");

        Files.writeString(firstPath, "a b c d");
        Files.writeString(secondPath, "b c d e");

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        ComparisonResult result =
            detector.compareFiles(firstPath, secondPath);

        assertEquals(0.5, result.getSimilarity(), 0.0001);

        assertEquals(
            "first.txt",
            result.getFirstDocument().getSourceLabel()
        );
    }

    @Test
    void testCompareAll() {

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        List<Document> documents = List.of(
            createDocument("A", "a b c d"),
            createDocument("B", "a b c d"),
            createDocument("C", "x y z w"),
            createDocument("D", "b c d e")
        );

        List<ComparisonResult> results =
            detector.compareAll(documents);

        assertEquals(6, results.size());

        assertEquals(
            1.0,
            results.get(0).getSimilarity(),
            0.0001
        );

        assertEquals(
            0.0,
            results.get(1).getSimilarity(),
            0.0001
        );

        assertEquals(
            0.5,
            results.get(2).getSimilarity(),
            0.0001
        );
    }

    @Test
    void testInsufficientDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        assertThrows(
            IllegalArgumentException.class,
            () -> detector.compareAll(
                List.of(createDocument("A", "hello"))
            )
        );
    }

    @Test
    void testDuplicateDocumentIds() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        List<Document> documents = List.of(
            createDocument("A", "first text"),
            createDocument("A", "second text")
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> detector.compareAll(documents)
        );
    }

    @Test
    void testNullDocument() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        assertThrows(
            IllegalArgumentException.class,
            () -> detector.compare(
                null,
                createDocument("B", "sample text")
            )
        );
    }
}
