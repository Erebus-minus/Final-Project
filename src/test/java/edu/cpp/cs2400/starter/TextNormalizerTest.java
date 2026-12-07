
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TextNormalizerTest {

    @Test
    void testLowercase() {

        assertEquals(
            "hello world",
            TextNormalizer.normalize("HELLO WORLD")
        );
    }

    @Test
    void testPunctuation() {

        assertEquals(
            "hello world",
            TextNormalizer.normalize("Hello, World!!!")
        );
    }

    @Test
    void testWhitespace() {

        assertEquals(
            "hello world java",
            TextNormalizer.normalize(
                "  Hello   World\n\tJava  "
            )
        );
    }

    @Test
    void testUnicodeNormalization() {

        assertEquals(
            "abc 123",
            TextNormalizer.normalize("ＡＢＣ １２３")
        );
    }

    @Test
    void testAccentedCharacters() {

        assertEquals(
            "méxico café niño",
            TextNormalizer.normalize("México, CAFÉ, Niño!")
        );
    }

    @Test
    void testEquivalentUnicode() {

        assertEquals(
            TextNormalizer.normalize("café"),
            TextNormalizer.normalize("cafe\u0301")
        );
    }

    @Test
    void testPreserveNumbers() {

        assertEquals(
            "cs 2400",
            TextNormalizer.normalize("CS 2400")
        );
    }

    @Test
    void testEmptyText() {

        assertEquals(
            "",
            TextNormalizer.normalize("")
        );

        assertTrue(
            TextNormalizer.tokenize("").isEmpty()
        );
    }

    @Test
    void testPunctuationOnly() {

        assertTrue(
            TextNormalizer.tokenize("!!!???").isEmpty()
        );
    }

    @Test
    void testNullInput() {

        assertThrows(
            IllegalArgumentException.class,
            () -> TextNormalizer.normalize(null)
        );
    }

    @Test
    void testTokenization() {

        List<String> expected = List.of(
            "the", "ocean", "contains",
            "many", "species"
        );

        List<String> actual = TextNormalizer.tokenize(
            "The OCEAN, contains many species!!!"
        );

        assertEquals(expected, actual);
    }

    @Test
    void testPreserveWordOrderAndDuplicates() {

        assertEquals(
            List.of("the", "cat", "chased", "the", "dog"),
            TextNormalizer.tokenize(
                "The cat chased the dog."
            )
        );
    }

    @Test
    void testPunctuationEquivalence() {

        assertEquals(
            TextNormalizer.tokenize("Hello, world!"),
            TextNormalizer.tokenize("HELLO WORLD")
        );
    }
}
