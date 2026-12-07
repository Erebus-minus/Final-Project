
package edu.cpp.cs2400.starter;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

public final class ReportGenerator {

    private ReportGenerator() {
    }

    public static String generate(
            ComparisonResult result, int evidenceLimit) {

        if (result == null) {
            throw new IllegalArgumentException(
                "Comparison result cannot be null."
            );
        }

        if (evidenceLimit < 0) {
            throw new IllegalArgumentException(
                "Evidence limit cannot be negative."
            );
        }

        StringBuilder report = new StringBuilder();

        report.append("========================================\n");
        report.append("     PLAGIARISM DETECTION SYSTEM\n");
        report.append("========================================\n");

        Document first = result.getFirstDocument();
        Document second = result.getSecondDocument();

        report.append("Document A: ")
              .append(first.getId())
              .append(" - ")
              .append(first.getSourceLabel())
              .append("\n");

        report.append("Document B: ")
              .append(second.getId())
              .append(" - ")
              .append(second.getSourceLabel())
              .append("\n");

        report.append("Shingle size: ")
              .append(result.getShingleSize())
              .append("\n\n");

        report.append("Unique shingles (A): ")
              .append(result.getFirstShingleCount())
              .append("\n");

        report.append("Unique shingles (B): ")
              .append(result.getSecondShingleCount())
              .append("\n");

        report.append("Matching shingles: ")
              .append(result.getIntersectionSize())
              .append("\n");

        report.append("Union size: ")
              .append(result.getUnionSize())
              .append("\n");

        report.append("----------------------------------------\n");

        double similarity = result.getSimilarity();

        if (Double.isNaN(similarity)) {

            report.append("Jaccard similarity: N/A\n");
            report.append("Insufficient shingles for comparison.\n");

        } else {

            report.append(
                String.format(
                    Locale.ROOT,
                    "Jaccard similarity: %.2f%%\n",
                    result.getSimilarityPercentage()
                )
            );

            report.append(createSimilarityBar(similarity))
                  .append("\n");

            if (result.getFirstShingleCount() == 0 ||
                result.getSecondShingleCount() == 0) {

                report.append(
                    "Warning: One document contains no shingles.\n"
                );
            }
        }

        report.append("----------------------------------------\n");
        report.append("MATCHING EVIDENCE\n");

        List<String> evidence =
            new ArrayList<>(result.getMatchingShingles());

        evidence.sort(Comparator.naturalOrder());

        if (evidence.isEmpty()) {

            report.append("No matching shingles found.\n");

        } else {

            int displayCount =
                Math.min(evidenceLimit, evidence.size());

            for (int i = 0; i < displayCount; i++) {

                report.append(i + 1)
                      .append(". ")
                      .append(evidence.get(i))
                      .append("\n");
            }

            int remaining = evidence.size() - displayCount;

            if (remaining > 0) {

                report.append("... ")
                      .append(remaining)
                      .append(" additional matching shingles.\n");
            }
        }

        report.append("----------------------------------------\n");

        report.append(
            "Similarity indicates textual overlap and "
            + "does not establish plagiarism.\n"
        );

        report.append(
            "Common phrases and boilerplate may increase scores.\n"
        );

        report.append(
            "Paraphrased text may not be detected.\n"
        );

        report.append("========================================\n");

        return report.toString();
    }

    private static String createSimilarityBar(
            double similarity) {

        int barLength = 20;

        int filled = (int) Math.round(
            similarity * barLength
        );

        StringBuilder bar = new StringBuilder("[");

        for (int i = 0; i < barLength; i++) {

            if (i < filled) {
                bar.append("#");
            } else {
                bar.append("-");
            }
        }

        bar.append("]");

        return bar.toString();
    }

    public static String generateAll(
            List<ComparisonResult> results,
            int evidenceLimit) {

        if (results == null) {
            throw new IllegalArgumentException(
                "Comparison results cannot be null."
            );
        }

        if (evidenceLimit < 0) {
            throw new IllegalArgumentException(
                "Evidence limit cannot be negative."
            );
        }

        List<ComparisonResult> sortedResults =
            new ArrayList<>(results);

        for (ComparisonResult result : sortedResults) {

            if (result == null) {
                throw new IllegalArgumentException(
                    "Comparison result cannot be null."
                );
            }
        }

        sortedResults.sort(
            Comparator.comparingDouble(
                (ComparisonResult result) ->
                    Double.isNaN(result.getSimilarity())
                        ? -1.0
                        : result.getSimilarity()
            ).reversed()
        );

        StringBuilder report = new StringBuilder();

        report.append("TOTAL COMPARISONS: ")
              .append(sortedResults.size())
              .append("\n\n");

        for (int i = 0; i < sortedResults.size(); i++) {

            report.append("COMPARISON ")
                  .append(i + 1)
                  .append("\n");

            report.append(
                generate(sortedResults.get(i), evidenceLimit)
            );

            report.append("\n");
        }

        return report.toString();
    }
}
