
# Complexity Analysis

## Variables

| Variable | Meaning |
|---|---|
| N | Number of characters in a document |
| T | Number of tokens in a document |
| k | Number of words per shingle |
| S | Total generated shingles |
| U | Number of unique shingles |
| H | Number of distinct hash values |
| M | Number of matching unique shingles |
| D | Number of documents |
| P | Number of document pairs |
| R | Length of the generated report |

The number of generated shingles is:

S = max(0, T - k + 1)

The following analysis assumes bounded word lengths and
expected hash table performance unless stated otherwise.

## Time Complexity

### Document Loading

Time: O(N)

The application reads the entire text file into memory.
The processing time increases with the document size.

### Text Normalization and Tokenization

Expected time: O(N)

The application processes the document to normalize Unicode,
convert capitalization, replace punctuation, remove unnecessary
whitespace, and separate words into tokens.

### Shingle Generation

Time: O(S * k), or O(T * k) as an upper bound.

The outer loop visits each valid starting position.
The inner loop processes k consecutive tokens.

When k is fixed, the complexity simplifies to O(T).

### Shingle Index Construction

Expected time: O(S * k)

Each generated shingle is hashed and inserted into a HashMap
containing HashSet buckets.

HashMap and HashSet operations have expected constant-time
performance with respect to the number of stored entries.
However, hashing and comparing shingle strings can require
processing up to k words.

Hash collisions can increase processing time. Original strings
are retained to ensure collisions do not create false matches.

### Pairwise Similarity Calculation

Expected time: O(min(U1, U2) * k)

The application iterates through the smaller shingle index
and checks whether each shingle exists in the larger index.

The intersection is collected during this process.

The union is calculated using:

Union = U1 + U2 - M

Calculating the union size and dividing the intersection
by the union requires O(1) time once the counts are known.

This avoids constructing a separate union set.

### Multiple Document Comparison

The number of unique document pairs is:

P = D(D - 1) / 2

Each document is preprocessed once, and its index is reused
for subsequent comparisons.

Assuming documents have similar maximum sizes:

Preprocessing: O(D * (N + T * k))

Pairwise comparisons: O(D² * U * k)

Combined expected time:

O(D * (N + T * k) + D² * U * k)

Reusing indexes avoids repeating normalization, tokenization,
and index construction for every document pair.

### Report Generation

Matching shingles are sorted to provide consistent evidence
ordering.

Sorting matching evidence: O(M log M * k)

Sorting all comparison results: O(P log P)

Since P = O(D²), sorting all comparison results can also
be expressed as O(D² log D).

Constructing and exporting the report requires O(R) time.

Limiting displayed evidence reduces report length but does
not eliminate the cost of finding all matching shingles.

## Space Complexity

### Document Storage

Space: O(N)

The original document content is stored as a String.

### Normalization and Tokenization

Space: O(N + T)

Normalized text and individual tokens require additional
memory proportional to the input size.

### Shingle Generation

Space: O(S * k)

Each generated shingle contains up to k words.
The generated shingles are stored in an ArrayList.

### Shingle Index

Space: O(U * k + H)

The index stores unique shingle strings, hash keys, and
HashSet buckets.

Duplicate shingles do not increase the number of unique
entries.

Since H cannot exceed U, this simplifies to O(U * k).

### Pairwise Comparison

Auxiliary space: O(min(U1, U2))

The smaller index produces a defensive set copy, and matching
shingles are collected into another set.

The comparison result retains references to matching strings
rather than duplicating their entire contents.

### Multiple Document Comparison

Persistent index storage: O(D * U * k)

Document storage: O(D * N)

Comparison result storage: O(P + sum of matching counts)

In the worst case, each pair may share up to U shingles.

Therefore, result storage can reach O(D² * U).

The generated report additionally requires O(R) space.

## Complexity Summary

| Operation | Time | Space |
|---|---|---|
| Document loading | O(N) | O(N) |
| Normalization | Expected O(N) | O(N + T) |
| Shingle generation | O(Tk) | O(Tk) |
| Index construction | Expected O(Tk) | O(Uk) |
| Pairwise comparison | Expected O(min(U1,U2)k) | O(min(U1,U2)) |
| Batch preprocessing | Expected O(D(N + Tk)) | O(D(N + Uk)) |
| All pair comparisons | Expected O(D²Uk) | O(D²U) for results |
| Evidence sorting | O(M log M * k) | O(M) |
| Result sorting | O(D² log D) | O(D²) |
| Report exporting | O(R) | O(R) for report storage |

## Design Trade-offs

Hash-based indexing was selected instead of comparing every
shingle against every other shingle.

A direct nested-loop comparison would require up to
O(U1 * U2 * k) time. Hash-based membership checks reduce
the expected comparison cost.

The trade-off is additional memory consumption because
the application retains hash indexes and original strings.

Smaller shingle sizes generally produce more matching
opportunities but may identify unrelated common phrases.

Larger shingle sizes provide more specific matching evidence
but may miss modified or paraphrased text.

The primary scalability limitation is the quadratic number
of document pairs. Techniques such as MinHash and
locality-sensitive hashing could reduce the number of
candidate comparisons in future implementations.

The current implementation prioritizes correctness,
readable evidence, and straightforward data structures
over large-scale performance.
