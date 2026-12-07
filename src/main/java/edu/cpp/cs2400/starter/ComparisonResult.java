
package edu.cpp.cs2400.starter;

import java.util.Set;

public final class ComparisonResult {

    private final Document firstDocument;
    private final Document secondDocument;

    private final int shingleSize;

    private final int firstShingleCount;
    private final int secondShingleCount;

    private final Set<String> matchingShingles;

    public ComparisonResult(
            Document firstDocument,
            Document secondDocument,
            int shingleSize,
            int firstShingleCount,
            int secondShingleCount,
            Set<String> matchingShingles) {

        if (firstDocument == null || secondDocument == null) {
            throw new IllegalArgumentException(
                "Documents cannot be null."
            );
        }

        if (shingleSize <= 0) {
            throw new IllegalArgumentException(
                "Shingle size must be positive."
            );
        }

        if (firstShingleCount < 0 || secondShingleCount < 0) {
            throw new IllegalArgumentException(
                "Shingle counts cannot be negative."
            );
        }

        if (matchingShingles == null) {
            throw new IllegalArgumentException(
                "Matching shingles cannot be null."
            );
        }

        if (matchingShingles.size() >
                Math.min(firstShingleCount, secondShingleCount)) {

            throw new IllegalArgumentException(
                "Invalid intersection size."
            );
        }

        this.firstDocument = firstDocument;
        this.secondDocument = secondDocument;
        this.shingleSize = shingleSize;
        this.firstShingleCount = firstShingleCount;
        this.secondShingleCount = secondShingleCount;

        this.matchingShingles = Set.copyOf(matchingShingles);
    }

    public Document getFirstDocument() {
        return firstDocument;
    }

    public Document getSecondDocument() {
        return secondDocument;
    }

    public int getShingleSize() {
        return shingleSize;
    }

    public int getFirstShingleCount() {
        return firstShingleCount;
    }

    public int getSecondShingleCount() {
        return secondShingleCount;
    }

    public Set<String> getMatchingShingles() {
        return matchingShingles;
    }

    public int getIntersectionSize() {
        return matchingShingles.size();
    }

    public long getUnionSize() {
        return (long) firstShingleCount
            + secondShingleCount
            - getIntersectionSize();
    }

    public double getSimilarity() {

        long union = getUnionSize();

        if (union == 0) {
            return Double.NaN;
        }

        return (double) getIntersectionSize() / union;
    }

    public double getSimilarityPercentage() {
        return getSimilarity() * 100;
    }
}
