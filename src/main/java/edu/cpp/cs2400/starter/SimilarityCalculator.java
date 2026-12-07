
package edu.cpp.cs2400.starter;
import java.util.HashSet;
import java.util.Set;

public final class SimilarityCalculator {

    private SimilarityCalculator() {
    }

    public static int intersectionSize(
            ShingleIndex first, ShingleIndex second) {

        if (first == null || second == null) {
            throw new IllegalArgumentException(
                "Shingle indexes cannot be null."
            );
        }

        ShingleIndex smaller = first;
        ShingleIndex larger = second;

        if (first.size() > second.size()) {
            smaller = second;
            larger = first;
        }

        int matches = 0;

        for (String shingle : smaller.getShingles()) {

            if (larger.contains(shingle)) {
                matches++;
            }
        }

        return matches;
    }

    public static long unionSize(
            ShingleIndex first, ShingleIndex second) {

        int intersection = intersectionSize(first, second);

        return (long) first.size()
            + second.size() - intersection;
    }

    public static double calculate(
            ShingleIndex first, ShingleIndex second) {

        int intersection = intersectionSize(first, second);

        long union = (long) first.size()
            + second.size() - intersection;

        if (union == 0) {
            return Double.NaN;
        }

        return (double) intersection / union;
    }

    public static Set<String> findMatchingShingles(
        ShingleIndex first, ShingleIndex second) {

        if (first == null || second == null) {
            throw new IllegalArgumentException(
                "Shingle indexes cannot be null."
            );
        }

        ShingleIndex smaller = first;
        ShingleIndex larger = second;

        if (first.size() > second.size()) {
            smaller = second;
            larger = first;
        }

        Set<String> matches = new HashSet<>();

        for (String shingle : smaller.getShingles()) {

            if (larger.contains(shingle)) {
                matches.add(shingle);
            }
        }

        return matches;
    }
}
