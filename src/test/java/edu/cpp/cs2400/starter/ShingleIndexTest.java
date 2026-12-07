
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ShingleIndexTest {

    @Test
    void testEmptyIndex() {

        ShingleIndex index = new ShingleIndex();

        assertEquals(0, index.size());
        assertEquals(0, index.bucketCount());
        assertTrue(index.getShingles().isEmpty());
    }

    @Test
    void testAddShingle() {

        ShingleIndex index = new ShingleIndex();

        index.add("the ocean contains");

        assertEquals(1, index.size());
        assertTrue(index.contains("the ocean contains"));
    }

    @Test
    void testDuplicateShingle() {

        ShingleIndex index = new ShingleIndex();

        index.add("hello world");
        index.add("hello world");

        assertEquals(1, index.size());
        assertEquals(1, index.bucketCount());
    }

    @Test
    void testAddAll() {

        ShingleIndex index = new ShingleIndex();

        index.addAll(
            List.of("a b", "b c", "c d", "a b")
        );

        assertEquals(3, index.size());

        assertEquals(
            Set.of("a b", "b c", "c d"),
            index.getShingles()
        );
    }

    @Test
    void testContainsMissingShingle() {

        ShingleIndex index = new ShingleIndex();

        index.add("hello world");

        assertFalse(index.contains("goodbye world"));
    }

    @Test
    void testHashCollision() {

        ShingleIndex index = new ShingleIndex();

        String first = "an";
        String second = "c0";

        assertEquals(
            first.hashCode(),
            second.hashCode()
        );

        assertNotEquals(first, second);

        index.add(first);
        index.add(second);

        assertEquals(2, index.size());
        assertEquals(1, index.bucketCount());

        assertTrue(index.contains(first));
        assertTrue(index.contains(second));
    }

    @Test
    void testCollisionDoesNotCreateFalseMatch() {

        ShingleIndex index = new ShingleIndex();

        index.add("an");

        assertEquals(
            "an".hashCode(),
            "c0".hashCode()
        );

        assertFalse(index.contains("c0"));
    }

    @Test
    void testNullShingle() {

        ShingleIndex index = new ShingleIndex();

        assertThrows(
            IllegalArgumentException.class,
            () -> index.add(null)
        );
    }

    @Test
    void testBlankShingle() {

        ShingleIndex index = new ShingleIndex();

        assertThrows(
            IllegalArgumentException.class,
            () -> index.add("   ")
        );
    }

    @Test
    void testNullShingleList() {

        ShingleIndex index = new ShingleIndex();

        assertThrows(
            IllegalArgumentException.class,
            () -> index.addAll(null)
        );
    }

    @Test
    void testDefensiveCopy() {

        ShingleIndex index = new ShingleIndex();

        index.add("hello world");

        Set<String> copy = index.getShingles();

        copy.clear();

        assertEquals(1, index.size());
        assertTrue(index.contains("hello world"));
    }

    @Test
    void testIntegrationWithShingleGenerator() {

        List<String> tokens =
            TextNormalizer.tokenize("A B A B");

        List<String> shingles =
            ShingleGenerator.generate(tokens, 2);

        ShingleIndex index = new ShingleIndex();

        index.addAll(shingles);

        assertEquals(2, index.size());

        assertEquals(
            Set.of("a b", "b a"),
            index.getShingles()
        );
    }
}
