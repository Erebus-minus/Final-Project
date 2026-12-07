
package edu.cpp.cs2400.starter;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static int shingleSize = 3;
    private static int evidenceLimit = 10;

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            boolean running = true;

            while (running) {

                displayMenu();

                if (!scanner.hasNextLine()) {
                    break;
                }

                String choice = scanner.nextLine().trim();

                try {

                    switch (choice) {

                        case "1":
                            compareTwoDocuments(scanner);
                            break;

                        case "2":
                            compareMultipleDocuments(scanner);
                            break;

                        case "3":
                            runDemo(scanner);
                            break;

                        case "4":
                            changeShingleSize(scanner);
                            break;

                        case "5":
                            changeEvidenceLimit(scanner);
                            break;

                        case "6":
                            running = false;
                            break;

                        default:
                            System.out.println(
                                "Invalid choice. Please try again."
                            );
                    }

                } catch (IOException e) {

                    System.out.println(
                        "File error: " + e.getMessage()
                    );

                } catch (IllegalArgumentException e) {

                    System.out.println(
                        "Input error: " + e.getMessage()
                    );

                } catch (java.util.NoSuchElementException e) {

                    running = false;
                }
            }
        }

        System.out.println(
            "Thank you for using the Plagiarism Detection System."
        );
    }

    private static void displayMenu() {

        System.out.println();
        System.out.println("========================================");
        System.out.println("     PLAGIARISM DETECTION SYSTEM");
        System.out.println("========================================");

        System.out.println("1. Compare two documents");
        System.out.println("2. Compare multiple documents");
        System.out.println("3. Run sample demonstration");
        System.out.println("4. Change shingle size");
        System.out.println("5. Change evidence limit");
        System.out.println("6. Exit");

        System.out.println("----------------------------------------");

        System.out.println(
            "Current shingle size: " + shingleSize
        );

        System.out.println(
            "Current evidence limit: " + evidenceLimit
        );

        System.out.print("Enter your choice: ");
    }

    private static void compareTwoDocuments(
            Scanner scanner) throws IOException {

        System.out.print("Enter first document path: ");
        Path firstPath = Path.of(scanner.nextLine().trim());

        System.out.print("Enter second document path: ");
        Path secondPath = Path.of(scanner.nextLine().trim());

        PlagiarismDetector detector =
            new PlagiarismDetector(shingleSize);

        ComparisonResult result =
            detector.compareFiles(firstPath, secondPath);

        String report =
            ReportGenerator.generate(result, evidenceLimit);

        displayAndSaveReport(scanner, report);
    }

    private static void compareMultipleDocuments(
            Scanner scanner) throws IOException {

        int documentCount = readInteger(
            scanner,
            "Enter number of documents: ",
            2
        );

        List<Document> documents = new ArrayList<>();

        for (int i = 0; i < documentCount; i++) {

            System.out.print(
                "Enter path for document " + (i + 1) + ": "
            );

            Path path = Path.of(scanner.nextLine().trim());

            Document document = DocumentLoader.load(
                "DOC" + (i + 1),
                path
            );

            documents.add(document);
        }

        PlagiarismDetector detector =
            new PlagiarismDetector(shingleSize);

        List<ComparisonResult> results =
            detector.compareAll(documents);

        String report =
            ReportGenerator.generateAll(results, evidenceLimit);

        displayAndSaveReport(scanner, report);
    }

    private static void runDemo(
            Scanner scanner) throws IOException {

        System.out.println();
        System.out.println("Running sample demonstration...");

        List<Document> documents = new ArrayList<>();

        for (int i = 1; i <= 4; i++) {

            Path path = Path.of(
                "data/document" + i + ".txt"
            );

            Document document = DocumentLoader.load(
                "DOC" + i,
                path
            );

            documents.add(document);
        }

        PlagiarismDetector detector =
            new PlagiarismDetector(shingleSize);

        List<ComparisonResult> results =
            detector.compareAll(documents);

        String report =
            ReportGenerator.generateAll(results, evidenceLimit);

        displayAndSaveReport(scanner, report);
    }

    private static void changeShingleSize(
            Scanner scanner) {

        shingleSize = readInteger(
            scanner,
            "Enter new shingle size: ",
            1
        );

        System.out.println(
            "Shingle size updated to " + shingleSize
        );
    }

    private static void changeEvidenceLimit(
            Scanner scanner) {

        evidenceLimit = readInteger(
            scanner,
            "Enter new evidence limit: ",
            0
        );

        System.out.println(
            "Evidence limit updated to " + evidenceLimit
        );
    }

    private static int readInteger(
            Scanner scanner,
            String prompt,
            int minimum) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            try {

                int value = Integer.parseInt(input);

                if (value >= minimum) {
                    return value;
                }

                System.out.println(
                    "Value must be at least " + minimum + "."
                );

            } catch (NumberFormatException e) {

                System.out.println(
                    "Invalid integer. Please try again."
                );
            }
        }
    }

    private static void displayAndSaveReport(
            Scanner scanner,
            String report) throws IOException {

        System.out.println();
        System.out.println(report);

        System.out.print(
            "Would you like to save this report? (y/n): "
        );

        String answer = scanner.nextLine().trim();

        if (answer.equalsIgnoreCase("y") ||
            answer.equalsIgnoreCase("yes")) {

            System.out.print("Enter output file path: ");

            String output = scanner.nextLine().trim();

            if (output.isEmpty()) {

                throw new IllegalArgumentException(
                    "Output path cannot be empty."
                );
            }

            Path outputPath = Path.of(output);

            Files.writeString(
                outputPath,
                report,
                StandardCharsets.UTF_8,
                java.nio.file.StandardOpenOption.CREATE_NEW
            );

            System.out.println(
                "Report saved to: "
                + outputPath.toAbsolutePath()
            );
        }
    }
}
