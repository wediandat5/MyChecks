# Cpt S 422 - Deliverable 2

## Author
Tesfit Habtemichael

## Project Overview
This project implements custom Checkstyle checks to analyze Java source code and calculate software metrics. Deliverable 2 extends the previous implementation by adding more metrics, unit tests, and code coverage analysis.

## Implemented Metrics

### Category A
- Comment Count
- Comment Line Count
- Loop Count
- Expression Count
- Operator Count
- Operand Count

### Category B
- Halstead Length
- Halstead Volume

### Additional Checks
- Semicolon Count
- Anti-Hungarian Notation Check

## Requirements
- Java JDK compatible with the Maven compiler configuration in pom.xml
- Apache Maven 3.9 or newer
- Git

## Compile the Project
```bash
mvn clean compile
```

## Run the Custom Checkstyle Checks
```bash
mvn compile exec:java
```

## Run Unit Tests
```bash
mvn clean test
```

## Testing Results
| Measurement | Result |
|---|---:|
| Total unit tests | 90 |
| Passed | 90 |
| Failures | 0 |
| Errors | 0 |
| Skipped | 0 |
| Instruction coverage | 100% |
| Branch coverage | 100% |
| Line coverage | 100% |
| Method coverage | 100% |
| Classes covered | 10 |

JUnit and Mockito were used to test the implemented checks. JaCoCo was used to measure code coverage.

## Code Coverage Report
The JaCoCo report is generated automatically when running `mvn clean test`.

Open `target/site/jacoco/index.html` in a web browser to view the results.

## Project Documentation
- [White-Box Testing Report (PDF)](docs/Deliverable2_WhiteBox_Testing_Report.pdf)
- [White-Box Testing Report (Word)](docs/Deliverable2_WhiteBox_Testing_Report.docx)
- [JaCoCo Coverage Report](docs/coverage/index.html)
- [Test Execution Results](docs/test-results.txt)

## Conclusion
All 90 unit tests passed, and the final coverage report showed 100% coverage across all measured instructions, branches, lines, and methods. These results increased confidence in the correctness and reliability of the implemented checks. However, full code coverage does not guarantee that the software is completely free of bugs.
```
