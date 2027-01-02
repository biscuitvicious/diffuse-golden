<?php

declare(strict_types=1);

namespace Calcus;

/**
 * Tree-walking evaluator supporting complex arithmetic and a builtin dispatch table.
 */
final class Evaluator
{
    private const DEG_TO_RAD = M_PI / 180.0;
    private const RAD_TO_DEG = 180.0 / M_PI;

    /** @var array<string, callable(list<Complex>, int): Complex> */
    private readonly array $builtins;

    public function __construct(
        private readonly bool $deg = false,
    ) {
        $this->builtins = [
            'sqrt' => $this->fnUnary(static fn (Complex $z): Complex => $z->sqrt()),
            'abs' => $this->fnUnary(static fn (Complex $z): Complex => Complex::real($z->modulus())),
            'conj' => $this->fnUnary(static fn (Complex $z): Complex => $z->conj()),
            're' => $this->fnUnary(static fn (Complex $z): Complex => Complex::real($z->re)),
            'im' => $this->fnUnary(static fn (Complex $z): Complex => Complex::real($z->im)),
            'arg' => $this->fnUnary(fn (Complex $z): Complex => Complex::real($this->scaleAngleOut($z->arg()))),
            'exp' => $this->fnUnary(static fn (Complex $z): Complex => $z->exp()),
            'ln' => $this->fnUnary(static fn (Complex $z, int $col): Complex => $z->ln($col)),
            'log10' => $this->fnUnary(static fn (Complex $z, int $col): Complex => $z->log10($col)),
            'floor' => $this->fnUnary(static fn (Complex $z, int $col): Complex => Complex::real(floor($z->requireReal('floor', $col)))),
            'ceil' => $this->fnUnary(static fn (Complex $z, int $col): Complex => Complex::real(ceil($z->requireReal('ceil', $col)))),
            'round' => $this->fnUnary(static fn (Complex $z, int $col): Complex => Complex::real(round($z->requireReal('round', $col), 0, PHP_ROUND_HALF_UP))),
            'sin' => $this->fnUnary(fn (Complex $z): Complex => $this->scaleAngleIn($z)->sin()),
            'cos' => $this->fnUnary(fn (Complex $z): Complex => $this->scaleAngleIn($z)->cos()),
            'tan' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleAngleIn($z)->tan($col)),
            'asin' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleComplexAngleOut($z->asin($col))),
            'acos' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleComplexAngleOut($z->acos($col))),
            'atan' => $this->fnUnary(fn (Complex $z, int $col): Complex => $this->scaleComplexAngleOut($z->atan($col))),
            'sinh' => $this->fnUnary(static fn (Complex $z): Complex => $z->sinh()),
            'cosh' => $this->fnUnary(static fn (Complex $z): Complex => $z->cosh()),
            'tanh' => $this->fnUnary(static fn (Complex $z, int $col): Complex => $z->tanh($col)),
            'min' => $this->fnBinary(static fn (Complex $a, Complex $b, int $col): Complex => Complex::real(min($a->requireReal('min', $col), $b->requireReal('min', $col)))),
            'max' => $this->fnBinary(static fn (Complex $a, Complex $b, int $col): Complex => Complex::real(max($a->requireReal('max', $col), $b->requireReal('max', $col)))),
            'pow' => $this->fnBinary(static fn (Complex $a, Complex $b, int $col): Complex => $a->pow($b, $col)),
            'atan2' => $this->fnBinary(fn (Complex $y, Complex $x, int $col): Complex => Complex::real(
                $this->scaleAngleOut(atan2($y->requireReal('atan2', $col), $x->requireReal('atan2', $col)))
            )),
        ];
    }

    public static function evaluate(string $input, bool $deg = false): Complex
    {
        $tokens = Lexer::tokenize($input);
        $ast = (new Parser($tokens))->parse();
        $result = (new self($deg))->eval($ast);

        if (!$result->isFinite()) {
            throw new CalcException('result is not finite');
        }

        return $result;
    }

    public function eval(ExprNode $node): Complex
    {
        return match (true) {
            $node instanceof NumberNode => $node->value,
            $node instanceof ConstNode => $this->evalConst($node),
            $node instanceof UnaryNode => $node->op === '-' ? $this->eval($node->operand)->neg() : $this->eval($node->operand),
            $node instanceof BinaryNode => $this->evalBinary($node),
            $node instanceof CallNode => $this->evalCall($node),
            default => throw new CalcException('unsupported AST node'),
        };
    }

    private function evalConst(ConstNode $node): Complex
    {
        return match ($node->name) {
            'pi' => Complex::real(M_PI),
            'e' => Complex::real(M_E),
            'tau' => Complex::real(M_PI * 2.0),
            'i' => Complex::imag(1.0),
            default => throw new CalcException("unknown identifier '{$node->name}'", $node->col),
        };
    }

    private function evalBinary(BinaryNode $node): Complex
    {
        $left = $this->eval($node->left);
        $right = $this->eval($node->right);

        return match ($node->op) {
            '+' => $left->add($right),
            '-' => $left->sub($right),
            '*' => $left->mul($right),
            '/' => $left->div($right, $node->col),
            '%' => $this->realModulo($left, $right, $node->col),
            '^' => $left->pow($right, $node->col),
            default => throw new CalcException("unknown operator '{$node->op}'", $node->col),
        };
    }

    private function realModulo(Complex $left, Complex $right, int $col): Complex
    {
        $l = $left->requireReal("operator '%'", $col);
        $r = $right->requireReal("operator '%'", $col);
        if ($r === 0.0) {
            throw new CalcException('modulo by zero', $col);
        }
        return Complex::real(fmod($l, $r));
    }

    private function evalCall(CallNode $node): Complex
    {
        $args = array_map(fn (ExprNode $arg): Complex => $this->eval($arg), $node->args);
        if (!array_key_exists($node->name, $this->builtins)) {
            $count = count($args);
            throw new CalcException("unknown function '{$node->name}' (called with {$count} arg(s))", $node->col);
        }
        return ($this->builtins[$node->name])($args, $node->col, $node->name);
    }

    /**
     * @param callable(Complex, int): Complex $fn
     * @return callable(list<Complex>, int, string): Complex
     */
    private function fnUnary(callable $fn): callable
    {
        return static function (array $args, int $col, string $name) use ($fn): Complex {
            if (count($args) !== 1) {
                throw new CalcException("function '{$name}' expects 1 argument", $col);
            }
            return $fn($args[0], $col);
        };
    }

    /**
     * @param callable(Complex, Complex, int): Complex $fn
     * @return callable(list<Complex>, int, string): Complex
     */
    private function fnBinary(callable $fn): callable
    {
        return static function (array $args, int $col, string $name) use ($fn): Complex {
            if (count($args) !== 2) {
                throw new CalcException("function '{$name}' expects 2 arguments", $col);
            }
            return $fn($args[0], $args[1], $col);
        };
    }

    private function scaleAngleIn(Complex $angle): Complex
    {
        if ($this->deg && $angle->isReal()) {
            return Complex::real($angle->re * self::DEG_TO_RAD);
        }
        return $angle;
    }

    private function scaleAngleOut(float $radians): float
    {
        return $this->deg ? $radians * self::RAD_TO_DEG : $radians;
    }

    private function scaleComplexAngleOut(Complex $radians): Complex
    {
        if ($this->deg && $radians->isReal()) {
            return Complex::real($radians->re * self::RAD_TO_DEG);
        }
        return $radians;
    }
}
