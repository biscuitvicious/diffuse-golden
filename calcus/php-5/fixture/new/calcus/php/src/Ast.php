<?php

declare(strict_types=1);

namespace Calcus;

interface ExprNode
{
}

final readonly class NumberNode implements ExprNode
{
    public function __construct(public Complex $value) {}
}

final readonly class ConstNode implements ExprNode
{
    public function __construct(
        public string $name,
        public int $col,
    ) {}
}

final readonly class UnaryNode implements ExprNode
{
    public function __construct(
        public string $op,
        public ExprNode $operand,
        public int $col,
    ) {}
}

final readonly class BinaryNode implements ExprNode
{
    public function __construct(
        public string $op,
        public ExprNode $left,
        public ExprNode $right,
        public int $col,
    ) {}
}

final readonly class CallNode implements ExprNode
{
    /**
     * @param list<ExprNode> $args
     */
    public function __construct(
        public string $name,
        public array $args,
        public int $col,
    ) {}
}
