# Cpt S 422 — Deliverable 3
Tesfit Habtemichael | Branch: deliverable3

## Layout and reproduction
Main project: `Del1` (Java 21, Maven, Checkstyle, JUnit 6). `Del3/blackbox-tests` contains Java fixtures; `Del3/test-engine` contains expected-results.csv and verify_results.py. The Java engine walks the fixtures and runs Checkstyle using config.xml; the Python verifier compares targeted metrics and returns a nonzero exit code on failure.

From Del1 in Git Bash (Java 21):
```bash
set -o pipefail
mvn clean test 2>&1 | tee ../Del3/results/junit-results.txt
mvn compile exec:java 2>&1 | tee ../Del3/results/blackbox-results.txt
python ../Del3/test-engine/verify_results.py
```
Coverage: `target/site/jacoco/index.html`. Results and screenshots are in Del3/results and Del3/screenshots.

## Metric assumptions
Count for/while/do AST nodes, not iterations; comments are lexical comment nodes, comment lines are unique physical lines including delimiters. Operators are selected AST token types (including assignment, unary and binary arithmetic, comparison, logical and bitwise operations); delimiters are not operators. Distinct operators use token type. Operands are identifiers and supported literals, excluding class/method/constructor names and package/import/type contexts; variable declaration identifiers can count. Distinct operands use token text. Expressions count EXPR nodes. Halstead length N=N1+N2; volume V=N log2(n1+n2), zero for empty vocabulary, displayed to two decimals. AntiHungarian flags fields matching m[A-Z0-9].*, not locals. Semicolon check has JUnit evidence but is not enabled in the baseline black-box configuration. These are project conventions, not a universal Halstead definition.

## Results and limitations
Baseline: 51/51 targeted comparisons; 117/117 JUnit tests. JaCoCo displays 85% instruction, 81% branch and 84% line coverage. All missed coverage is in BlackBoxTestEngine, which runs separately. Line coverage is a proxy, not exact statement coverage. Optional checks not claimed. Additional fixtures are proposed in the improvement package and must be run before claiming results.

## Mutation experiment
Separate Java 17 project in Del3/mutation-testing; PIT 1.17.4 via Maven. Run `mvn clean test` then `mvn test-compile org.pitest:pitest-maven:mutationCoverage` with Java 17. Initial mutation coverage 3/7 (43%); improved 7/7 (100%). Pitclipse attempt is not yet verified. This score is not Checkstyle mutation coverage.
