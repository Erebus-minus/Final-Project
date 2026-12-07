
# Plagiarism Detection System

**Author:** Abraham Carranco  
**Course:** CS 2400 - Data Structures and Algorithms  
**Semester:** Fall 2026  
**Language:** Java

## Project Overview

The Plagiarism Detection System is a Java application that compares text documents to identify similarities between them. It breaks documents into smaller sequences of words called shingles, stores them using hash-based data structures, and calculates similarity using the Jaccard similarity coefficient.

The project focuses on applying data structures and algorithms to a practical problem. Rather than simply comparing entire documents or individual words, the system compares sequences of words, allowing it to identify partially copied text and similarities between documents whose paragraphs have been rearranged.

The application reports textual similarity and provides matching phrases as evidence. It does not determine whether plagiarism has actually occurred.

## Features

- Compare two local text documents.
- Compare multiple documents in a single session.
- Automatically generate every unique document pair.
- Normalize capitalization, punctuation, whitespace, and Unicode.
- Generate configurable word-based n-grams.
- Store unique shingles using HashMap and HashSet.
- Verify original strings to prevent false matches caused by hash collisions.
- Calculate Jaccard similarity.
- Display matching phrases as textual evidence.
- Rank comparisons from highest to lowest similarity.
- Configure shingle size and evidence limits.
- Export comparison reports to text files.
- Run a demonstration using synthetic sample documents.
- Handle invalid inputs, missing files, and empty documents.

## Requirements

- Java Development Kit (JDK) 17 or compatible newer version
- Apache Maven
- Git, if cloning the repository

No external plagiarism detection services, databases, or API keys are required.

## Installation

Clone the repository:

```bash
git clone https://github.com/Erebus-minus/Final-Project.git
cd Final-Project
```

Access to the repository is required if it is private.

Verify Java and Maven are installed:

```bash
java -version
mvn -version
```

Build the project:

```bash
mvn clean package
```

This compiles the source code, executes the automated tests, and packages the application.

## Running the Application

From the root directory of the project, run:

```bash
java -cp target/classes edu.cpp.cs2400.starter.Main
```

The application displays the following menu:

```text
========================================
     PLAGIARISM DETECTION SYSTEM
========================================
1. Compare two documents
2. Compare multiple documents
3. Run sample demonstration
4. Change shingle size
5. Change evidence limit
6. Exit
----------------------------------------
Current shingle size: 3
Current evidence limit: 10
Enter your choice:
```

### Comparing Two Documents

Select option 1 and enter the paths of two text files.

For example:

```text
data/document1.txt
data/document2.txt
```

The application generates a similarity report containing the document information, shingle counts, similarity percentage, and matching evidence.

### Comparing Multiple Documents

Select option 2 and enter the number of documents followed by their file paths.

The application compares every unique pair of documents and sorts the results by similarity.

For D documents, the number of comparisons is:

```text
D(D - 1) / 2
```

For example, four documents produce six comparisons.

### Sample Demonstration

Select option 3 to automatically compare the four synthetic documents included in the data directory.

| Document | Description |
|---|---|
| document1.txt | Original marine biology text |
| document2.txt | Identical copy of document1 |
| document3.txt | Unrelated computer networking text |
| document4.txt | Partially overlapping marine biology text |

The demonstration illustrates identical, unrelated, and partially overlapping documents.

### Configuration

Option 4 changes the number of words per shingle.

Option 5 changes the maximum number of matching shingles displayed in each report.

The default shingle size is 3, and the default evidence limit is 10.

Changing the evidence limit does not affect the calculated similarity score.

### Exporting Reports

After generating a comparison, the application asks whether the report should be saved.

Enter `y` and provide an output file path, such as:

```text
comparison-report.txt
```

Existing files are not overwritten.

## How the Algorithm Works

### 1. Document Loading

Documents are loaded from local text files using UTF-8 encoding. Each document contains an identifier, source label, and original text content.

### 2. Text Normalization

Before comparison, the text is normalized by:

- Applying Unicode NFKC normalization.
- Converting characters to lowercase.
- Replacing punctuation and other separators with spaces.
- Removing unnecessary whitespace.
- Splitting the normalized text into individual words.

Word order and repeated words are preserved during tokenization.

### 3. Shingle Generation

A sliding window generates sequences of k consecutive words.

For example, given the text:

```text
the ocean contains many species
```

Using a shingle size of 3 produces:

```text
the ocean contains
ocean contains many
contains many species
```

The shingle size can be configured by the user.

### 4. Hash-Based Indexing

Each shingle is hashed using Java's String.hashCode() method.

The index uses the following data structure:

```java
Map<Integer, Set<String>>
```

The integer represents the hash value, while the set stores the original shingle strings associated with that hash.

Different strings can produce the same hash value. Therefore, the original strings are retained and checked before a match is accepted.

Duplicate shingles are stored only once.

### 5. Jaccard Similarity

Similarity is calculated using the Jaccard similarity coefficient:

```text
J(A, B) = |A intersection B| / |A union B|
```

For example:

```text
Document A shingles: {a b, b c, c d}
Document B shingles: {b c, c d, d e}

Intersection: {b c, c d}
Union: {a b, b c, c d, d e}

Similarity = 2 / 4 = 0.50 = 50%
```

The system iterates through the smaller shingle set when searching for matching shingles.

If both documents produce no shingles, similarity is undefined and displayed as N/A.

### 6. Report Generation

The final report includes:

- Document identifiers and filenames.
- Configured shingle size.
- Unique shingle counts.
- Intersection and union sizes.
- Jaccard similarity percentage.
- Matching textual evidence.
- Limitations and warnings.

When comparing multiple documents, reports are sorted in descending order of similarity.

## Example Output

The following example uses two documents containing
"a b c d" and "b c d e" with a shingle size of 2.

```text
========================================
     PLAGIARISM DETECTION SYSTEM
========================================
Document A: DOC1 - first.txt
Document B: DOC2 - second.txt
Shingle size: 2

Unique shingles (A): 3
Unique shingles (B): 3
Matching shingles: 2
Union size: 4
----------------------------------------
Jaccard similarity: 50.00%
[##########----------]
----------------------------------------
MATCHING EVIDENCE
1. b c
2. c d
----------------------------------------
Similarity indicates textual overlap and does not establish plagiarism.
Common phrases and boilerplate may increase scores.
Paraphrased text may not be detected.
========================================
```

## Data Structures and Algorithms

| Concept | Application |
|---|---|
| ArrayList | Stores tokens, shingles, documents, and results |
| HashMap | Maps hash values to shingle buckets |
| HashSet | Stores unique shingles and verifies matches |
| Hashing | Provides efficient shingle lookup |
| Collision handling | Distinguishes different strings with identical hashes |
| Sliding window | Generates consecutive word shingles |
| Set intersection | Identifies shared shingles |
| Set union | Determines the total number of distinct shingles |
| Sorting | Orders evidence and ranks comparison results |
| Nested loops | Generates unique document pairs |
| Index reuse | Avoids rebuilding document indexes for every comparison |
| StringBuilder | Constructs shingles and formatted reports |

## Project Structure

```text
Final-Project/
├── README.md
├── pom.xml
├── .gitignore
├── data/
│   ├── document1.txt
│   ├── document2.txt
│   ├── document3.txt
│   └── document4.txt
├── docs/
│   ├── DESIGN.md
│   ├── COMPLEXITY.md
│   └── TEST_PLAN.md
├── src/
│   ├── main/java/edu/cpp/cs2400/starter/
│   │   ├── Main.java
│   │   ├── Document.java
│   │   ├── DocumentLoader.java
│   │   ├── TextNormalizer.java
│   │   ├── ShingleGenerator.java
│   │   ├── ShingleIndex.java
│   │   ├── SimilarityCalculator.java
│   │   ├── ComparisonResult.java
│   │   ├── PlagiarismDetector.java
│   │   └── ReportGenerator.java
│   └── test/java/edu/cpp/cs2400/starter/
└── target/
```

The target directory is generated by Maven and is excluded from version control.

## Testing

The project uses JUnit to test individual components and the complete application.

Run all automated tests:

```bash
mvn test
```

Run a specific test class:

```bash
mvn test "-Dtest=ShingleIndexTest"
```

Run the document integration tests:

```bash
mvn test "-Dtest=PlagiarismIntegrationTest"
```

Run the command-line integration tests:

```bash
mvn test "-Dtest=MainIntegrationTest"
```

Testing covers:

- Identical and unrelated documents.
- Partial textual overlap.
- Reordered paragraphs.
- Paraphrased sentences.
- Unicode normalization.
- Punctuation and whitespace variations.
- Duplicate shingles.
- Hash collisions.
- Empty and short documents.
- Invalid user input.
- Missing files.
- Multiple document comparisons.
- Report generation and exporting.
- Prevention of accidental file overwriting.

## Complexity Summary

Let T represent the number of tokens in a document, k the shingle size, U the number of unique shingles, and D the number of documents.

Assuming bounded word lengths and expected hash table performance:

| Operation | Time Complexity |
|---|---|
| Shingle generation | O(Tk) |
| Index construction | O(Tk) |
| Pairwise similarity | O(min(U1, U2) * k) |
| Number of document pairs | O(D²) |
| Sorting comparison results | O(D² log D) |

For fixed shingle sizes, shingle generation and index construction are linear in the number of tokens.

Additional complexity and memory analysis is provided in docs/COMPLEXITY.md.

## Limitations

The system compares exact sequences of normalized words rather than understanding the meaning of text.

As a result:

- Paraphrased documents may receive low similarity scores.
- Common phrases, stopwords, and boilerplate may increase similarity.
- Short documents may not produce enough shingles.
- Changing the shingle size can significantly affect results.
- Large document collections require a quadratic number of comparisons.
- Documents and indexes are stored in memory.
- Matching evidence does not include original line numbers or character positions.
- The application does not search external websites or databases.

A high similarity score does not establish academic misconduct, and a low similarity score does not guarantee originality.

## Future Improvements

Potential improvements include:

- MinHash and locality-sensitive hashing for large collections.
- Filtering common phrases and known boilerplate.
- Weighting rare shingles more heavily.
- Tracking original positions of matching phrases.
- Supporting additional document formats.
- Improving memory efficiency for large files.
- Adding a graphical user interface.
- Incorporating semantic similarity techniques.

## Additional Documentation

- [System Design](docs/DESIGN.md)
- [Complexity Analysis](docs/COMPLEXITY.md)
- [Test Plan](docs/TEST_PLAN.md)

## AI Assistance Disclosure

OpenAI ChatGPT was used throughout development to assist with project planning and explaining concepts that I didn't understand but saw were used either online or stack overflow. Aand commits as I am still not so great at making very informative commmits. At times were used to debug when I couldn't figure it out for example: During integration testing, an incorrect expected Jaccard
similarity of 0.84 was identified in the reordered-paragraph
test. The expected value was corrected to 18.0 / 22.0 after
reviewing the intersection and union sizes.


I am responsible for reviewing the generated code, understanding
the algorithms, verifying the implementation, and ensuring
that the final submission meets the project requirements.

## Ethical Considerations

All included sample documents are synthetic and were created specifically for testing the application.

This project is intended for educational purposes and demonstrates the application of data structures and algorithms to textual similarity detection.

Similarity scores should be interpreted alongside the original documents and human judgment. They should not be used independently to accuse someone of plagiarism.
