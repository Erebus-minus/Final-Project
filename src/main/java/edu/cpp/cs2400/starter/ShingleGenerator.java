
package edu.cpp.cs2400.starter;

import java.util.ArrayList;
import java.util.List;

public final class ShingleGenerator {

    private ShingleGenerator() {
    }

    public static List<String> generate(
            List<String> tokens, int k) {

        if (tokens == null) {
            throw new IllegalArgumentException(
                "Token list cannot be null."
            );
        }

        if (k <= 0) {
            throw new IllegalArgumentException(
                "Shingle size must be greater than zero."
            );
        }

        List<String> shingles = new ArrayList<>();

        if (tokens.size() < k) {
            return shingles;
        }

        for (int i = 0; i <= tokens.size() - k; i++) {

            StringBuilder shingle = new StringBuilder();

            for (int j = 0; j < k; j++) {

                if (j > 0) {
                    shingle.append(" ");
                }

                shingle.append(tokens.get(i + j));
            }

            shingles.add(shingle.toString());
        }

        return shingles;
    }
}
