
# System Design

## Architecture

The application separates document loading, text processing,
indexing, similarity calculation, and reporting into individual
classes. This makes the system easier to maintain and test.

```mermaid
flowchart TD
    A[Main] --> B[PlagiarismDetector]
    B --> C[DocumentLoader]
    C --> D[Document]
    B --> E[TextNormalizer]
    E --> F[ShingleGenerator]
    F --> G[ShingleIndex]
    G --> H[SimilarityCalculator]
    H --> I[ComparisonResult]
    I --> J[ReportGenerator]
    J --> K[Console or Report File]
```

## Class Responsibilities

| Class | Responsibility |
|---|---|
| Main | Handles user input, settings, and application execution. |
| Document | Stores document ID, source label, and text content. |
| DocumentLoader | Reads local text files using UTF-8 encoding. |
| TextNormalizer | Normalizes and tokenizes document content. |
| ShingleGenerator | Generates consecutive word n-grams. |
| ShingleIndex | Stores unique shingles and handles hash collisions. |
| SimilarityCalculator | Identifies matching shingles and calculates similarity. |
| ComparisonResult | Stores comparison statistics and matching evidence. |
| PlagiarismDetector | Coordinates preprocessing and document comparisons. |
| ReportGenerator | Formats comparison results and matching evidence. |

## Data Structures

### ArrayList

ArrayLists store tokens, generated shingles, documents, and
comparison results. They preserve insertion order and provide
efficient indexed access during shingle generation.

### HashMap

The shingle index uses a HashMap to associate integer hash
values with sets of original shingles.

```java
Map<Integer, Set<String>>
```

HashMap was selected because it provides expected constant-time
lookup under normal hashing conditions.

### HashSet

HashSets store unique shingles within each hash bucket.
They prevent duplicate shingles from inflating similarity scores
and support efficient membership checks.

Original strings are retained because different strings can
produce the same hash value. A matching hash alone is not
considered sufficient evidence of a match.

### StringBuilder

StringBuilder constructs shingles and formatted reports without
repeatedly creating intermediate strings through concatenation.

## Core Algorithms

### Text Normalization

The application applies Unicode NFKC normalization, converts
text to lowercase, replaces punctuation and separators with
spaces, removes unnecessary whitespace, and splits the text
into words.

Stopwords are retained to preserve the original word sequences.
However, common words and phrases may increase similarity scores.

### Shingle Generation

Words were selected as the comparison unit because matching
word sequences provide more meaningful and readable evidence
than individual characters.

The default shingle size is three words, but users can configure
this value.

Pseudocode:

```text
GENERATE_SHINGLES(tokens, k):
    shingles = empty list

    FOR i FROM 0 TO tokens.size - k:
        shingle = join tokens[i through i + k - 1]
        ADD shingle to shingles

    RETURN shingles
```

Documents containing fewer than k tokens produce no shingles.

### Hash-Based Indexing

Pseudocode:

```text
BUILD_INDEX(shingles):
    index = empty hash map

    FOR each shingle:
        hash = hashCode(shingle)

        IF hash does not exist in index:
            CREATE empty hash set for hash

        ADD original shingle to hash set

    RETURN index
```

Storing original shingles allows the system to distinguish
different strings that produce identical hash values.

### Jaccard Similarity

The application calculates similarity by dividing the number
of shared unique shingles by the total number of unique
shingles across both documents.

```text
J(A, B) = intersection size / union size
```

Pseudocode:

```text
COMPARE(indexA, indexB):
    smaller = index with fewer unique shingles
    larger = other index
    matches = empty set

    FOR each shingle in smaller:
        IF larger contains exact shingle:
            ADD shingle to matches

    intersection = size of matches
    union = size of indexA + size of indexB - intersection

    IF union equals 0:
        similarity = undefined
    ELSE:
        similarity = intersection / union

    RETURN similarity and matches
```

Iterating through the smaller index reduces unnecessary
membership checks.

### Multiple Document Comparison

Each document is preprocessed and indexed once. The indexes
are reused when comparing every unique pair.

```text
COMPARE_ALL(documents):
    BUILD an index for each document

    FOR i FROM 0 TO document count - 1:
        FOR j FROM i + 1 TO document count - 1:
            COMPARE indexes i and j
            STORE comparison result

    SORT results by similarity

    RETURN results
```

Starting the inner loop at i + 1 prevents duplicate comparisons
and unnecessary self-comparisons.

## Alternative Approaches

Directly comparing every shingle against every other shingle
would require a quadratic number of comparisons. Hash-based
indexing reduces this cost through efficient membership checks.

Cosine similarity is another possible approach. Unlike Jaccard
similarity over sets, cosine similarity over term frequencies
can account for repeated occurrences of words or phrases.

Jaccard similarity was selected because it is straightforward
to interpret, works naturally with sets, and provides matching
shingles as readable evidence.

## Design Limitations

- Paraphrased text may not be detected.
- Common phrases and boilerplate may inflate similarity.
- Short documents may produce insufficient evidence.
- Original character positions are not retained.
- All-pairs comparison becomes expensive for large collections.
- Documents and indexes are stored in memory.

No similarity threshold is used to automatically classify a
document as plagiarized. Scores and matching shingles are
provided as evidence for human review rather than definitive
conclusions.
