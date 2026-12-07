
package edu.cpp.cs2400.starter;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DocumentTest {

    @Test
    void testDocumentCreation() {

        Document doc = new Document(
            "DOC001",
            "essay.txt",
            "Hello world"
        );

        assertEquals("DOC001", doc.getId());
        assertEquals("essay.txt", doc.getSourceLabel());
        assertEquals("Hello world", doc.getContent());
    }

    @Test
    void testEmptyContent() {

        Document doc = new Document(
            "DOC001",
            "empty.txt",
            ""
        );

        assertEquals("", doc.getContent());
    }

    @Test
    void testInvalidId() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Document("", "essay.txt", "Hello")
        );
    }

    @Test
    void testInvalidSourceLabel() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Document("DOC001", "", "Hello")
        );
    }

    @Test
    void testNullContent() {

        assertThrows(
            IllegalArgumentException.class,
            () -> new Document("DOC001", "essay.txt", null)
        );
    }
}
