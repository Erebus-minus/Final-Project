
package edu.cpp.cs2400.starter;

public class Document {

    private final String id;
    private final String sourceLabel;
    private final String content;

    public Document(String id, String sourceLabel, String content) {

        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Document ID cannot be empty.");
        }

        if (sourceLabel == null || sourceLabel.isBlank()) {
            throw new IllegalArgumentException("Source label cannot be empty.");
        }

        if (content == null) {
            throw new IllegalArgumentException("Content cannot be null.");
        }

        this.id = id;
        this.sourceLabel = sourceLabel;
        this.content = content;
    }

    public String getId() {
        return id;
    }

    public String getSourceLabel() {
        return sourceLabel;
    }

    public String getContent() {
        return content;
    }
}
