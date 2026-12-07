
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ShingleGeneratorTest {

    @Test
    void testGenerateTrigrams() {

        List<String> tokens = List.of(
            "the", "ocean", "contains",
            "many", "species"
        );

        List<String> expected = List.of(
            "the ocean contains",
            "ocean contains many",
            "contains many species"
        );

        assertEquals(
            expected,
            ShingleGenerator.generate(tokens, 3)
        );
    }

    @Test
    void testGenerateBigrams() {

        assertEquals(
            List.of("a b", "b c", "c d"),
            ShingleGenerator.generate(
                List.of("a", "b", "c", "d"), 2
            )
        );
    }

    @Test
    void testGenerateUnigrams() {

        List<String> tokens = List.of("a", "b", "c");

        assertEquals(
            tokens,
            ShingleGenerator.generate(tokens, 1)
        );
    }

    @Test
    void testShingleSizeEqualsTokenCount() {

        assertEquals(
            List.of("hello world"),
            ShingleGenerator.generate(
                List.of("hello", "world"), 2
            )
        );
    }

    @Test
    void testShingleSizeGreaterThanTokenCount() {

        assertTrue(
            ShingleGenerator.generate(
                List.of("hello", "world"), 3
            ).isEmpty()
        );
    }

    @Test
    void testEmptyTokenList() {

        assertTrue(
            ShingleGenerator.generate(
                List.of(), 3
            ).isEmpty()
        );
    }

    @Test
    void testZeroShingleSize() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ShingleGenerator.generate(
                List.of("hello"), 0
            )
        );
    }

    @Test
    void testNegativeShingleSize() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ShingleGenerator.generate(
                List.of("hello"), -1
            )
        );
    }

    @Test
    void testNullTokenList() {

        assertThrows(
            IllegalArgumentException.class,
            () -> ShingleGenerator.generate(null, 3)
        );
    }

    @Test
    void testPreserveDuplicateShingles() {

        assertEquals(
            List.of("a b", "b a", "a b"),
            ShingleGenerator.generate(
                List.of("a", "b", "a", "b"), 2
            )
        );
    }

    @Test
    void testShingleCount() {

        List<String> tokens = List.of(
            "a", "b", "c", "d", "e", "f"
        );

        List<String> shingles =
            ShingleGenerator.generate(tokens, 3);

        assertEquals(4, shingles.size());
    }

    @Test
    void testIntegrationWithTextNormalizer() {

        List<String> tokens =
            TextNormalizer.tokenize(
                "The OCEAN, contains many species!"
            );

        assertEquals(
            List.of(
                "the ocean contains",
                "ocean contains many",
                "contains many species"
            ),
            ShingleGenerator.generate(tokens, 3)
        );
    }
}
