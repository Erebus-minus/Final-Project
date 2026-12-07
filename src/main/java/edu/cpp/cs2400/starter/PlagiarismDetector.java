
package edu.cpp.cs2400.starter;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class PlagiarismDetector {

    private final int shingleSize;

    public PlagiarismDetector(int shingleSize) {

        if (shingleSize <= 0) {
            throw new IllegalArgumentException(
                "Shingle size must be positive."
            );
        }

        this.shingleSize = shingleSize;
    }

    public int getShingleSize() {
        return shingleSize;
    }

    private ShingleIndex buildIndex(Document document) {

        if (document == null) {
            throw new IllegalArgumentException(
                "Document cannot be null."
            );
        }

        List<String> tokens =
            TextNormalizer.tokenize(document.getContent());

        List<String> shingles =
            ShingleGenerator.generate(tokens, shingleSize);

        ShingleIndex index = new ShingleIndex();

        index.addAll(shingles);

        return index;
    }

    private ComparisonResult compareIndexes(
            Document first,
            Document second,
            ShingleIndex firstIndex,
            ShingleIndex secondIndex) {

        Set<String> matches =
            SimilarityCalculator.findMatchingShingles(
                firstIndex, secondIndex
            );

        return new ComparisonResult(
            first,
            second,
            shingleSize,
            firstIndex.size(),
            secondIndex.size(),
            matches
        );
    }

    public ComparisonResult compare(
            Document first, Document second) {

        ShingleIndex firstIndex = buildIndex(first);
        ShingleIndex secondIndex = buildIndex(second);

        return compareIndexes(
            first, second, firstIndex, secondIndex
        );
    }

    public ComparisonResult compareFiles(
            Path firstPath, Path secondPath)
            throws IOException {

        Document first =
            DocumentLoader.load("DOC1", firstPath);

        Document second =
            DocumentLoader.load("DOC2", secondPath);

        return compare(first, second);
    }

    public List<ComparisonResult> compareAll(
            List<Document> documents) {

        if (documents == null || documents.size() < 2) {
            throw new IllegalArgumentException(
                "At least two documents are required."
            );
        }

        Set<String> documentIds = new HashSet<>();
        List<ShingleIndex> indexes = new ArrayList<>();

        for (Document document : documents) {

            if (document == null) {
                throw new IllegalArgumentException(
                    "Document cannot be null."
                );
            }

            if (!documentIds.add(document.getId())) {
                throw new IllegalArgumentException(
                    "Duplicate document ID: "
                    + document.getId()
                );
            }

            indexes.add(buildIndex(document));
        }

        List<ComparisonResult> results = new ArrayList<>();

        for (int i = 0; i < documents.size(); i++) {

            for (int j = i + 1; j < documents.size(); j++) {

                ComparisonResult result = compareIndexes(
                    documents.get(i),
                    documents.get(j),
                    indexes.get(i),
                    indexes.get(j)
                );

                results.add(result);
            }
        }

        return results;
    }
}
