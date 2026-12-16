# Mutation Testing Analysis

## Environment

- Java 17
- Maven 3.10.0
- JUnit 4
- PIT 1.17.4
- Target class: CharacterSearch

## Results

| Metric | Before | After |
|---|---|---|
| Line Coverage | 71% | 100% |
| Mutation Coverage | 43% | 100% |
| Test Strength | 60% | 100% |
| Generated Mutants | 7 | 7 |
| Killed Mutants | 3 | 7 |

## Analysis

The initial test suite only tested whether an existing
character could be found in a string. It killed three
out of seven generated mutants.

The improved test suite included missing characters,
boundary positions, empty strings, null inputs,
single-character strings, and case sensitivity.

After improving the tests, all seven mutants were
killed. Mutation coverage increased from 43% to 100%.

This experiment demonstrates that improving test
diversity can significantly increase fault detection.

## Limitation

Mutation testing was performed on a separate Java 17
project using PIT Maven. These results do not represent
mutation coverage of the main Checkstyle project.
