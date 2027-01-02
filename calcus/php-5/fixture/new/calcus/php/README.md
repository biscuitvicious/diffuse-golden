# calcus (PHP)

Pure PHP 8.3+ implementation of `calcus` using only the PHP standard library.

## Layout

- `calcus.php`: CLI entry point
- `src/`: namespaced modules (`CalcException`, `Complex`, `Token`, `Lexer`, `Ast`, `Parser`, `Evaluator`, `Formatter`, `Cli`)
- `tests/calcus_test.php`: complementary unit tests

## Usage

```sh
./calcus.php "1 + 2"
./calcus.php --deg "sin(30)"
./calcus.php --json --precision 4 "3 + 4i"
./calcus.php -- -5 + 8
```

## Verification

```sh
make test
```
