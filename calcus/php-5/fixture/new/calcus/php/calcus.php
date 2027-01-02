#!/usr/bin/env php
<?php

declare(strict_types=1);

require_once __DIR__ . '/src/CalcException.php';
require_once __DIR__ . '/src/Complex.php';
require_once __DIR__ . '/src/Token.php';
require_once __DIR__ . '/src/Lexer.php';
require_once __DIR__ . '/src/Ast.php';
require_once __DIR__ . '/src/Parser.php';
require_once __DIR__ . '/src/Evaluator.php';
require_once __DIR__ . '/src/Formatter.php';
require_once __DIR__ . '/src/Cli.php';

exit(\Calcus\Cli::run(array_slice($argv, 1)));
