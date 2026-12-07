
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ReportGeneratorTest {

    private final Document first =
        new Document("A", "first.txt", "a b c d");

    private final Document second =
        new Document("B", "second.txt", "b c d e");

    private ComparisonResult createResult() {

        return new ComparisonResult(
            first,
            second,
            2,
            3,
            3,
            Set.of("b c", "c d")
        );
    }

    @Test
    void testDocumentInformation() {

        String report =
            ReportGenerator.generate(createResult(), 10);

        assertTrue(report.contains("A - first.txt"));
        assertTrue(report.contains("B - second.txt"));
        assertTrue(report.contains("Shingle size: 2"));
    }

    @Test
    void testSimilarityFormatting() {

        String report =
            ReportGenerator.generate(createResult(), 10);

        assertTrue(
            report.contains("Jaccard similarity: 50.00%")
        );
    }

    @Test
    void testShingleCounts() {

        String report =
            ReportGenerator.generate(createResult(), 10);

        assertTrue(report.contains("Unique shingles (A): 3"));
        assertTrue(report.contains("Unique shingles (B): 3"));
        assertTrue(report.contains("Matching shingles: 2"));
        assertTrue(report.contains("Union size: 4"));
    }

    @Test
    void testMatchingEvidence() {

        String report =
            ReportGenerator.generate(createResult(), 10);

        assertTrue(report.contains("1. b c"));
        assertTrue(report.contains("2. c d"));
    }

    @Test
    void testEvidenceLimit() {

        String report =
            ReportGenerator.generate(createResult(), 1);

        assertTrue(report.contains("1. b c"));
        assertFalse(report.contains("2. c d"));

        assertTrue(
            report.contains("1 additional matching shingles.")
        );
    }

    @Test
    void testZeroEvidenceLimit() {

        String report =
            ReportGenerator.generate(createResult(), 0);

        assertFalse(report.contains("1. b c"));

        assertTrue(
            report.contains("2 additional matching shingles.")
        );
    }

    @Test
    void testUndefinedSimilarity() {

        ComparisonResult result = new ComparisonResult(
            first, second, 3, 0, 0, Set.of()
        );

        String report =
            ReportGenerator.generate(result, 10);

        assertTrue(report.contains("Jaccard similarity: N/A"));

        assertTrue(
            report.contains(
                "Insufficient shingles for comparison."
            )
        );
    }

    @Test
    void testNoMatchingEvidence() {

        ComparisonResult result = new ComparisonResult(
            first, second, 2, 3, 3, Set.of()
        );

        String report =
            ReportGenerator.generate(result, 10);

        assertTrue(report.contains("0.00%"));

        assertTrue(
            report.contains("No matching shingles found.")
        );
    }

    @Test
    void testSimilarityBar() {

        String report =
            ReportGenerator.generate(createResult(), 10);

        assertTrue(
            report.contains("[##########----------]")
        );
    }

    @Test
    void testDisclaimer() {

        String report =
            ReportGenerator.generate(createResult(), 10);

        assertTrue(
            report.contains("does not establish plagiarism")
        );
    }

    @Test
    void testNegativeEvidenceLimit() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ReportGenerator.generate(createResult(), -1)
        );
    }

    @Test
    void testNullResult() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ReportGenerator.generate(null, 10)
        );
    }

    @Test
    void testMultipleResultsSorted() {

        ComparisonResult low = new ComparisonResult(
            first, second, 2, 3, 3, Set.of()
        );

        ComparisonResult high = new ComparisonResult(
            first, second, 2, 3, 3,
            Set.of("a b", "b c", "c d")
        );

        String report = ReportGenerator.generateAll(
            List.of(low, high), 10
        );

        assertTrue(report.contains("TOTAL COMPARISONS: 2"));

        assertTrue(
            report.indexOf("Jaccard similarity: 100.00%")
            <
            report.indexOf("Jaccard similarity: 0.00%")
        );
    }

    @Test
    void testUndefinedSimilaritySortedLast() {

        ComparisonResult undefined = new ComparisonResult(
            first, second, 3, 0, 0, Set.of()
        );

        ComparisonResult valid = createResult();

        String report = ReportGenerator.generateAll(
            List.of(undefined, valid), 10
        );

        assertTrue(
            report.indexOf("Jaccard similarity: 50.00%")
            <
            report.indexOf("Jaccard similarity: N/A")
        );
    }

    @Test
    void testOriginalListUnchanged() {

        ComparisonResult low = new ComparisonResult(
            first, second, 2, 3, 3, Set.of()
        );

        ComparisonResult high = createResult();

        List<ComparisonResult> results =
            new ArrayList<>(List.of(low, high));

        ReportGenerator.generateAll(results, 10);

        assertSame(low, results.get(0));
        assertSame(high, results.get(1));
    }

    @Test
    void testOneEmptyIndexWarning() {

        ComparisonResult result = new ComparisonResult(
            first, second, 2, 0, 3, Set.of()
        );

        String report =
            ReportGenerator.generate(result, 10);

        assertTrue(
            report.contains(
                "Warning: One document contains no shingles."
            )
        );
    }
}
