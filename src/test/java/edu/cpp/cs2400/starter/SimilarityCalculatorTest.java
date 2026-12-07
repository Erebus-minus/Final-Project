
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import java.util.Set;

class SimilarityCalculatorTest {

    private ShingleIndex createIndex(String... shingles) {

        ShingleIndex index = new ShingleIndex();

        index.addAll(List.of(shingles));

        return index;
    }

    @Test
    void testIdenticalIndexes() {

        ShingleIndex first = createIndex("a b", "b c");
        ShingleIndex second = createIndex("a b", "b c");

        assertEquals(
            1.0,
            SimilarityCalculator.calculate(first, second),
            0.0001
        );
    }

    @Test
    void testUnrelatedIndexes() {

        ShingleIndex first = createIndex("a b", "b c");
        ShingleIndex second = createIndex("x y", "y z");

        assertEquals(
            0.0,
            SimilarityCalculator.calculate(first, second),
            0.0001
        );
    }

    @Test
    void testPartialSimilarity() {

        ShingleIndex first = createIndex("a b", "b c", "c d");
        ShingleIndex second = createIndex("b c", "c d", "d e");

        assertEquals(
            0.5,
            SimilarityCalculator.calculate(first, second),
            0.0001
        );
    }

    @Test
    void testIntersectionSize() {

        ShingleIndex first = createIndex("a", "b", "c");
        ShingleIndex second = createIndex("b", "c", "d");

        assertEquals(
            2,
            SimilarityCalculator.intersectionSize(first, second)
        );
    }

    @Test
    void testUnionSize() {

        ShingleIndex first = createIndex("a", "b", "c");
        ShingleIndex second = createIndex("b", "c", "d");

        assertEquals(
            4L,
            SimilarityCalculator.unionSize(first, second)
        );
    }

    @Test
    void testBothIndexesEmpty() {

        ShingleIndex first = createIndex();
        ShingleIndex second = createIndex();

        assertTrue(
            Double.isNaN(
                SimilarityCalculator.calculate(first, second)
            )
        );
    }

    @Test
    void testOneIndexEmpty() {

        ShingleIndex first = createIndex();
        ShingleIndex second = createIndex("hello world");

        assertEquals(
            0.0,
            SimilarityCalculator.calculate(first, second),
            0.0001
        );
    }

    @Test
    void testSymmetricSimilarity() {

        ShingleIndex first = createIndex("a", "b", "c", "d");
        ShingleIndex second = createIndex("b", "c");

        assertEquals(
            SimilarityCalculator.calculate(first, second),
            SimilarityCalculator.calculate(second, first),
            0.0001
        );
    }

    @Test
    void testDuplicateShingles() {

        ShingleIndex first = createIndex("a", "a", "b");
        ShingleIndex second = createIndex("a", "b");

        assertEquals(
            1.0,
            SimilarityCalculator.calculate(first, second),
            0.0001
        );
    }

    @Test
    void testHashCollisionDoesNotAffectSimilarity() {

        ShingleIndex first = createIndex("an");
        ShingleIndex second = createIndex("c0");

        assertEquals("an".hashCode(), "c0".hashCode());

        assertEquals(
            0.0,
            SimilarityCalculator.calculate(first, second),
            0.0001
        );
    }

    @Test
    void testNullIndex() {

        ShingleIndex index = createIndex("hello");

        assertThrows(
            IllegalArgumentException.class,
            () -> SimilarityCalculator.calculate(null, index)
        );

        assertThrows(
            IllegalArgumentException.class,
            () -> SimilarityCalculator.calculate(index, null)
        );
    }

    @Test
    void testCompleteAlgorithmIntegration() {

        String firstText = "The ocean contains many species.";
        String secondText = "THE OCEAN contains many species!";

        ShingleIndex first = new ShingleIndex();
        ShingleIndex second = new ShingleIndex();

        first.addAll(
            ShingleGenerator.generate(
                TextNormalizer.tokenize(firstText), 3
            )
        );

        second.addAll(
            ShingleGenerator.generate(
                TextNormalizer.tokenize(secondText), 3
            )
        );

        assertEquals(
            1.0,
            SimilarityCalculator.calculate(first, second),
            0.0001
        );
    }

    @Test
    void testFindMatchingShingles() {

        ShingleIndex first =
            createIndex("a b", "b c", "c d");

        ShingleIndex second =
            createIndex("b c", "c d", "d e");

        assertEquals(
            Set.of("b c", "c d"),
            SimilarityCalculator.findMatchingShingles(
                first, second
            )
        );
    }

    @Test
    void testFindNoMatchingShingles() {

        ShingleIndex first = createIndex("a b");
        ShingleIndex second = createIndex("x y");

        assertTrue(
            SimilarityCalculator.findMatchingShingles(
                first, second
            ).isEmpty()
        );
    }

    @Test
    void testMatchingEvidenceRejectsCollision() {

        ShingleIndex first = createIndex("an");
        ShingleIndex second = createIndex("c0");

        assertEquals("an".hashCode(), "c0".hashCode());

        assertTrue(
            SimilarityCalculator.findMatchingShingles(
                first, second
            ).isEmpty()
        );
    }
}
