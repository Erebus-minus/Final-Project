
package edu.cpp.cs2400.starter;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class TextNormalizer {

    private TextNormalizer() {
    }

    public static String normalize(String text) {

        if (text == null) {
            throw new IllegalArgumentException(
                "Text cannot be null."
            );
        }

        String normalized = Normalizer.normalize(
            text, Normalizer.Form.NFKC
        );

        normalized = normalized.toLowerCase(Locale.ROOT);

        normalized = normalized.replaceAll(
            "[^\\p{L}\\p{M}\\p{N}]+", " "
        );

        normalized = normalized.trim();

        return normalized;
    }

    public static List<String> tokenize(String text) {

        String normalized = normalize(text);

        List<String> tokens = new ArrayList<>();

        if (normalized.isEmpty()) {
            return tokens;
        }

        String[] words = normalized.split(" ");

        for (String word : words) {
            tokens.add(word);
        }

        return tokens;
    }
}
