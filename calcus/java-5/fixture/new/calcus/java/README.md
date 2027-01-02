# calcus (Java)

Pure Java 25 LTS implementation of `calcus` built with Gradle Kotlin DSL and zero external runtime dependencies.

## Layout

- `calcus`: POSIX launcher invoking `java -cp build/classes/java/main calcus.Main`
- `src/main/java/calcus/`: `CalcException`, `Complex`, `TokenKind`, `Token`, `Lexer`, `Expr`, `Parser`, `Evaluator`, `Formatter`, `Cli`, `Main`
- `src/test/java/calcus/CalcusTest.java`: complementary unit tests

## Usage

```sh
./calcus "1 + 2"
./calcus --deg "sin(30)"
./calcus --json --precision 4 "3 + 4i"
./calcus -- -5 + 8
```

## Verification

```sh
make test
```
