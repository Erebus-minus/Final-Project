
# Test Plan

## Testing Objective

The purpose of testing is to verify that the application
correctly processes documents, generates shingles, handles
hash collisions, calculates similarity, and reports matching
evidence.

The tests also demonstrate the limitations of exact textual
similarity detection.

## Testing Environment

- Java
- Apache Maven
- JUnit 5
- Synthetic text documents

No external services or real student submissions are used.

## Unit Tests

| Test Class | Purpose |
|---|---|
| DocumentTest | Document creation and input validation |
| DocumentLoaderTest | File loading, UTF-8 encoding, and missing files |
| TextNormalizerTest | Capitalization, punctuation, Unicode, and tokenization |
| ShingleGeneratorTest | Sliding windows, configurable sizes, and boundary conditions |
| ShingleIndexTest | Hashing, duplicate removal, and collision handling |
| SimilarityCalculatorTest | Intersection, union, and Jaccard similarity |
| ComparisonResultTest | Result storage, validation, and matching evidence |
| PlagiarismDetectorTest | Document comparison and index reuse |
| ReportGeneratorTest | Report formatting, sorting, and evidence limits |

## Integration Tests

PlagiarismIntegrationTest verifies that document loading,
normalization, shingle generation, indexing, similarity
calculation, and reporting work together.

MainIntegrationTest verifies command-line interaction,
input validation, error handling, and report exporting.

## Test Cases

| ID | Scenario | Expected Result |
|---|---|---|
| T01 | Identical documents | 100% similarity |
| T02 | Unrelated documents | 0% similarity |
| T03 | Partially overlapping documents | Similarity between 0% and 100% |
| T04 | Reordered paragraphs | Approximately 81.82% for the test fixture |
| T05 | Paraphrased sentences | Low or zero similarity |
| T06 | Repeated shingles | Duplicates do not inflate unique counts |
| T07 | Common boilerplate | Similarity may be misleadingly high |
| T08 | Different capitalization | Equivalent normalized text |
| T09 | Different punctuation | Equivalent normalized text |
| T10 | Unicode variations | Equivalent normalized text |
| T11 | Two empty documents | Undefined similarity (N/A) |
| T12 | One empty document | 0% similarity with a warning |
| T13 | Documents shorter than k | No generated shingles |
| T14 | Different strings with identical hashes | No false matches |
| T15 | Invalid shingle size | Input rejected |
| T16 | Missing file | Error handled without application crash |
| T17 | Four sample documents | Six unique comparisons |
| T18 | Evidence limit | Displayed evidence does not exceed limit |
| T19 | Report export | Report successfully written to a file |
| T20 | Existing output file | Original file is not overwritten |
| T21 | Invalid menu selection | Error message and return to menu |
| T22 | Application exit | Program terminates normally |

## Sample Documents

The data directory contains four synthetic documents.

| File | Purpose |
|---|---|
| document1.txt | Original marine biology document |
| document2.txt | Identical copy of document1 |
| document3.txt | Unrelated computer networking document |
| document4.txt | Partially overlapping document |

Using the default shingle size of three, document1 and
document2 should produce 100% similarity. Document3 should
produce 0% similarity when compared with document1.
Document4 should produce partial similarity.

## Hash Collision Verification

The strings "an" and "c0" produce the same Java hash value
of 3117.

The system must distinguish these strings by comparing their
original contents rather than relying exclusively on their
hash values.

The expected similarity between these two strings using
a shingle size of one is 0%.

## Running Automated Tests

Run the complete test suite:

```bash
mvn test
```

Run document integration tests:

```bash
mvn test "-Dtest=PlagiarismIntegrationTest"
```

Run command-line integration tests:

```bash
mvn test "-Dtest=MainIntegrationTest"
```

Perform a clean build and execute all tests:

```bash
mvn clean package
```

## Manual Testing

1. Launch the application.
2. Compare two identical sample documents.
3. Compare two unrelated sample documents.
4. Compare partially overlapping sample documents.
5. Run the four-document demonstration.
6. Change the shingle size and repeat a comparison.
7. Change the evidence limit.
8. Attempt to load a nonexistent file.
9. Export a comparison report.
10. Exit the application.

## Debugging

During integration testing, the reordered-paragraph test
initially expected a similarity score of 84%.

The application returned approximately 81.82%.

Reviewing the shingle counts showed that the correct
intersection size was 18 and the union size was 22.

The expected test value was corrected to 18.0 / 22.0.
No changes to the similarity algorithm were required.

## Acceptance Criteria

- All automated tests pass.
- Maven completes the build successfully.
- Identical, unrelated, and partially overlapping documents
  produce the expected results.
- Hash collisions do not produce false matching evidence.
- Invalid input and missing files are handled appropriately.
- Reports contain similarity scores and matching evidence.
- Reports communicate the limitations of similarity detection.

## Known Limitations

Paraphrased documents may produce low similarity despite
communicating the same meaning.

Common phrases, stopwords, and boilerplate may increase
similarity even when no plagiarism has occurred.

These behaviors are limitations of exact word-based shingle
matching rather than implementation errors.
