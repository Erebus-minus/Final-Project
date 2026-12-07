
package edu.cpp.cs2400.starter;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ShingleIndex {

    private final Map<Integer, Set<String>> index;
    private int uniqueCount;

    public ShingleIndex() {
        index = new HashMap<>();
        uniqueCount = 0;
    }

    public void add(String shingle) {

        if (shingle == null || shingle.isBlank()) {
            throw new IllegalArgumentException(
                "Shingle cannot be null or blank."
            );
        }

        int hash = shingle.hashCode();

        if (!index.containsKey(hash)) {
            index.put(hash, new HashSet<>());
        }

        Set<String> bucket = index.get(hash);

        if (bucket.add(shingle)) {
            uniqueCount++;
        }
    }

    public void addAll(List<String> shingles) {

        if (shingles == null) {
            throw new IllegalArgumentException(
                "Shingle list cannot be null."
            );
        }

        for (String shingle : shingles) {
            add(shingle);
        }
    }

    public boolean contains(String shingle) {

        if (shingle == null || shingle.isBlank()) {
            return false;
        }

        int hash = shingle.hashCode();

        Set<String> bucket = index.get(hash);

        if (bucket == null) {
            return false;
        }

        return bucket.contains(shingle);
    }

    public int size() {
        return uniqueCount;
    }

    public int bucketCount() {
        return index.size();
    }

    public Set<String> getShingles() {

        Set<String> shingles = new HashSet<>();

        for (Set<String> bucket : index.values()) {
            shingles.addAll(bucket);
        }

        return shingles;
    }
}
