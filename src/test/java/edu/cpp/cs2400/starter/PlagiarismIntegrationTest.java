
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class PlagiarismIntegrationTest {

    @TempDir
    Path tempDir;

    private Document document(String id, String content) {

        return new Document(
            id,
            id + ".txt",
            content
        );
    }

    @Test
    void testIdenticalDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        String text =
            "The ocean contains many species of marine life.";

        ComparisonResult result = detector.compare(
            document("A", text),
            document("B", text)
        );

        assertEquals(
            1.0, result.getSimilarity(), 0.0001
        );

        assertEquals(
            result.getFirstShingleCount(),
            result.getIntersectionSize()
        );
    }

    @Test
    void testUnrelatedDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        ComparisonResult result = detector.compare(
            document("A",
                "Marine animals live beneath ocean waves."),
            document("B",
                "Computer networks exchange encrypted messages.")
        );

        assertEquals(
            0.0, result.getSimilarity(), 0.0001
        );

        assertTrue(
            result.getMatchingShingles().isEmpty()
        );
    }

    @Test
    void testPartialCopying() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        ComparisonResult result = detector.compare(
            document("A",
                "The ocean contains many species."),
            document("B",
                "The ocean contains many fish.")
        );

        assertEquals(
            0.5, result.getSimilarity(), 0.0001
        );

        assertEquals(
            Set.of(
                "the ocean contains",
                "ocean contains many"
            ),
            result.getMatchingShingles()
        );
    }

    @Test
    void testReorderedParagraphs() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        String paragraph1 =
            "The ocean contains many species of marine life.";

        String paragraph2 =
            "Computer networks allow devices to exchange information.";

        String paragraph3 =
            "Mountain ecosystems support diverse plants and animals.";

        String original =
            paragraph1 + "\n\n" +
            paragraph2 + "\n\n" +
            paragraph3;

        String reordered =
            paragraph3 + "\n\n" +
            paragraph1 + "\n\n" +
            paragraph2;

        ComparisonResult result = detector.compare(
            document("A", original),
            document("B", reordered)
        );

        assertEquals(
            18.0 / 22.0, result.getSimilarity(), 0.0001
        );
    }

    @Test
    void testParaphrasingLimitation() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        ComparisonResult result = detector.compare(
            document("A",
                "The ocean contains many species of marine life."),
            document("B",
                "Numerous aquatic organisms inhabit Earth's seas.")
        );

        assertEquals(
            0.0, result.getSimilarity(), 0.0001
        );
    }

    @Test
    void testRepeatedPhrases() {

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        ComparisonResult result = detector.compare(
            document("A", "a b a b a b"),
            document("B", "a b")
        );

        assertEquals(2, result.getFirstShingleCount());
        assertEquals(1, result.getSecondShingleCount());
        assertEquals(1, result.getIntersectionSize());

        assertEquals(
            0.5, result.getSimilarity(), 0.0001
        );
    }

    @Test
    void testCommonBoilerplateLimitation() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        String boilerplate =
            "This assignment was submitted in accordance "
            + "with the course requirements.";

        ComparisonResult result = detector.compare(
            document("A", boilerplate + " Apples."),
            document("B", boilerplate + " Computers.")
        );

        assertEquals(
            0.8, result.getSimilarity(), 0.0001
        );
    }

    @Test
    void testUnicodeEquivalence() {

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        ComparisonResult result = detector.compare(
            document("A", "CAFÉ México niño"),
            document("B", "cafe\u0301 Me\u0301xico nin\u0303o")
        );

        assertEquals(
            1.0, result.getSimilarity(), 0.0001
        );
    }

    @Test
    void testPunctuationAndWhitespace() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        ComparisonResult result = detector.compare(
            document("A",
                "The ocean contains many species."),
            document("B",
                "THE,\n OCEAN!   CONTAINS\t MANY SPECIES?")
        );

        assertEquals(
            1.0, result.getSimilarity(), 0.0001
        );
    }

    @Test
    void testEmptyDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        ComparisonResult result = detector.compare(
            document("A", ""),
            document("B", "   ")
        );

        assertTrue(
            Double.isNaN(result.getSimilarity())
        );

        String report =
            ReportGenerator.generate(result, 10);

        assertTrue(
            report.contains("Jaccard similarity: N/A")
        );
    }

    @Test
    void testOneEmptyDocument() {

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        ComparisonResult result = detector.compare(
            document("A", ""),
            document("B", "The ocean contains fish.")
        );

        assertEquals(
            0.0, result.getSimilarity(), 0.0001
        );

        String report =
            ReportGenerator.generate(result, 10);

        assertTrue(
            report.contains(
                "Warning: One document contains no shingles."
            )
        );
    }

    @Test
    void testShortDocuments() {

        PlagiarismDetector detector =
            new PlagiarismDetector(5);

        ComparisonResult result = detector.compare(
            document("A", "hello world"),
            document("B", "hello world")
        );

        assertEquals(0, result.getFirstShingleCount());
        assertEquals(0, result.getSecondShingleCount());

        assertTrue(
            Double.isNaN(result.getSimilarity())
        );
    }

    @Test
    void testHashCollisionProtection() {

        PlagiarismDetector detector =
            new PlagiarismDetector(1);

        assertEquals(
            "an".hashCode(),
            "c0".hashCode()
        );

        ComparisonResult result = detector.compare(
            document("A", "an"),
            document("B", "c0")
        );

        assertEquals(
            0.0, result.getSimilarity(), 0.0001
        );

        assertTrue(
            result.getMatchingShingles().isEmpty()
        );
    }

    @Test
    void testConfigurableShingleSize() {

        Document first =
            document("A", "a b c d");

        Document second =
            document("B", "d c b a");

        ComparisonResult unigramResult =
            new PlagiarismDetector(1)
                .compare(first, second);

        ComparisonResult bigramResult =
            new PlagiarismDetector(2)
                .compare(first, second);

        assertEquals(
            1.0, unigramResult.getSimilarity(), 0.0001
        );

        assertEquals(
            0.0, bigramResult.getSimilarity(), 0.0001
        );
    }

    @Test
    void testCompleteFilePipeline() throws IOException {

        Path firstPath = tempDir.resolve("first.txt");
        Path secondPath = tempDir.resolve("second.txt");

        Files.writeString(
            firstPath,
            "a b c d",
            StandardCharsets.UTF_8
        );

        Files.writeString(
            secondPath,
            "b c d e",
            StandardCharsets.UTF_8
        );

        PlagiarismDetector detector =
            new PlagiarismDetector(2);

        ComparisonResult result =
            detector.compareFiles(firstPath, secondPath);

        String report =
            ReportGenerator.generate(result, 10);

        Path reportPath =
            tempDir.resolve("report.txt");

        Files.writeString(
            reportPath,
            report,
            StandardCharsets.UTF_8
        );

        String savedReport = Files.readString(
            reportPath,
            StandardCharsets.UTF_8
        );

        assertEquals(report, savedReport);

        assertTrue(savedReport.contains("first.txt"));
        assertTrue(savedReport.contains("second.txt"));
        assertTrue(savedReport.contains("50.00%"));
        assertTrue(savedReport.contains("1. b c"));
        assertTrue(savedReport.contains("2. c d"));
    }

    @Test
    void testSampleDemonstration() throws IOException {

        List<Document> documents = List.of(
            DocumentLoader.load(
                "DOC1", Path.of("data/document1.txt")
            ),
            DocumentLoader.load(
                "DOC2", Path.of("data/document2.txt")
            ),
            DocumentLoader.load(
                "DOC3", Path.of("data/document3.txt")
            ),
            DocumentLoader.load(
                "DOC4", Path.of("data/document4.txt")
            )
        );

        PlagiarismDetector detector =
            new PlagiarismDetector(3);

        List<ComparisonResult> results =
            detector.compareAll(documents);

        assertEquals(6, results.size());

        assertEquals(
            1.0, results.get(0).getSimilarity(), 0.0001
        );

        assertEquals(
            0.0, results.get(1).getSimilarity(), 0.0001
        );

        double partialSimilarity =
            results.get(2).getSimilarity();

        assertTrue(partialSimilarity > 0.0);
        assertTrue(partialSimilarity < 1.0);

        String report =
            ReportGenerator.generateAll(results, 10);

        assertTrue(
            report.contains("TOTAL COMPARISONS: 6")
        );
    }
}
