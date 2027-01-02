<?php

declare(strict_types=1);

namespace Calcus;

use RuntimeException;

/**
 * Exception raised for lexical, syntax, arity, domain, or arithmetic errors.
 */
final class CalcException extends RuntimeException
{
    public function __construct(
        string $message,
        public readonly ?int $col = null,
    ) {
        parent::__construct($message);
    }

    public function format(): string
    {
        if ($this->col !== null) {
            return "error[col {$this->col}]: {$this->getMessage()}";
        }
        return "error: {$this->getMessage()}";
    }
}
