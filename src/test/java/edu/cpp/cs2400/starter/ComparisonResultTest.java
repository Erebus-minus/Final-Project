
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ComparisonResultTest {

    private final Document first =
        new Document("A", "first.txt", "Sample text");

    private final Document second =
        new Document("B", "second.txt", "Other text");

    @Test
    void testComparisonResult() {

        ComparisonResult result = new ComparisonResult(
            first, second, 3, 6, 6,
            Set.of("a b c", "b c d", "c d e", "d e f")
        );

        assertEquals(first, result.getFirstDocument());
        assertEquals(second, result.getSecondDocument());

        assertEquals(3, result.getShingleSize());
        assertEquals(6, result.getFirstShingleCount());
        assertEquals(6, result.getSecondShingleCount());

        assertEquals(4, result.getIntersectionSize());
        assertEquals(8L, result.getUnionSize());

        assertEquals(0.5, result.getSimilarity(), 0.0001);

        assertEquals(
            50.0,
            result.getSimilarityPercentage(),
            0.0001
        );
    }

    @Test
    void testIdenticalShingleSets() {

        ComparisonResult result = new ComparisonResult(
            first, second, 1, 2, 2,
            Set.of("hello", "world")
        );

        assertEquals(1.0, result.getSimilarity(), 0.0001);
    }

    @Test
    void testNoMatchingShingles() {

        ComparisonResult result = new ComparisonResult(
            first, second, 3, 5, 5, Set.of()
        );

        assertEquals(0.0, result.getSimilarity(), 0.0001);
    }

    @Test
    void testEmptyComparison() {

        ComparisonResult result = new ComparisonResult(
            first, second, 3, 0, 0, Set.of()
        );

        assertTrue(Double.isNaN(result.getSimilarity()));
    }

    @Test
    void testDefensiveCopy() {

        Set<String> evidence = new HashSet<>();

        evidence.add("a b c");

        ComparisonResult result = new ComparisonResult(
            first, second, 3, 2, 2, evidence
        );

        evidence.clear();

        assertEquals(1, result.getIntersectionSize());
    }

    @Test
    void testUnmodifiableEvidence() {

        ComparisonResult result = new ComparisonResult(
            first, second, 3, 2, 2, Set.of("a b c")
        );

        assertThrows(
            UnsupportedOperationException.class,
            () -> result.getMatchingShingles().clear()
        );
    }

    @Test
    void testInvalidIntersection() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new ComparisonResult(
                first, second, 1, 1, 2,
                Set.of("a", "b")
            )
        );
    }

    @Test
    void testInvalidShingleSize() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new ComparisonResult(
                first, second, 0, 2, 2, Set.of()
            )
        );
    }

    @Test
    void testNegativeShingleCount() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new ComparisonResult(
                first, second, 3, -1, 2, Set.of()
            )
        );
    }

    @Test
    void testNullDocument() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new ComparisonResult(
                null, second, 3, 2, 2, Set.of()
            )
        );
    }

    @Test
    void testNullEvidence() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new ComparisonResult(
                first, second, 3, 2, 2, null
            )
        );
    }
}
