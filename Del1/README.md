# Del1

## Requirements

- JDK 25 (the project compiles with `--release 25`)
- Apache Maven 3.9 or newer

Confirm the selected runtime with `java -version`, then compile and run the test
phase from this directory:

```shell
mvn clean test
```

The Checkstyle custom check can be run on the sample source with:

```shell
mvn exec:java
```
