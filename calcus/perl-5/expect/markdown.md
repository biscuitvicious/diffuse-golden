### Diff Summary

**11 files changed**: **-695** deletions, **+1180** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `perl/Makefile` | `364B +58B` | -3 | +3 |
| `perl/README.md` | `1.1kB +0.5kB` | -5 | +11 |
| `perl/calcus.pl` | `364B −19kB` | -643 | +9 |
| `perl/t/calcus.t` | `6kB +1.6kB` | -44 | +77 |
| `perl/lib/Calcus/CLI.pm` | `added, +3.5kB` | -0 | +137 |
| `perl/lib/Calcus/Complex.pm` | `added, +7kB` | -0 | +244 |
| `perl/lib/Calcus/Error.pm` | `added, +1.8kB` | -0 | +84 |
| `perl/lib/Calcus/Eval.pm` | `added, +8kB` | -0 | +238 |
| `perl/lib/Calcus/Format.pm` | `added, +2.6kB` | -0 | +92 |
| `perl/lib/Calcus/Lexer.pm` | `added, +2.6kB` | -0 | +108 |
| `perl/lib/Calcus/Parser.pm` | `added, +5kB` | -0 | +177 |

<details open>
<summary><b>perl/Makefile</b> <code>(364B +58B: -3 +3)</code></summary>

```diff
@@ -6,16 +6,16 @@
 
 all: lint
 
 lint:
-	$(PERL) -c calcus.pl
-	$(PERL) -c t/calcus.t
+	$(PERL) -Ilib -c calcus.pl
+	for f in lib/Calcus/*.pm t/*.t; do $(PERL) -Ilib -c "$$f" || exit 1; done
 
 unit:
 	$(PERL) t/calcus.t
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>perl/README.md</b> <code>(1.1kB +0.5kB: -5 +11)</code></summary>

```diff
@@ -1,19 +1,25 @@
 # calcus — Perl implementation
 
 Standard-library-only Perl 5.40 implementation of `calcus` following `../SPEC.md`.
 
-## Files
+## Layout
 
-- `calcus.pl` — Single-file Stage 4 implementation.
+- `calcus.pl` — Thin executable entry point delegating to `Calcus::CLI::run`.
+- `lib/Calcus/Error.pm` — `Calcus::Error` exception type and numeric guards.
+- `lib/Calcus/Complex.pm` — `Calcus::Complex` arithmetic, trig, and hyperbolic functions.
+- `lib/Calcus/Lexer.pm` — Sticky-regex (`\G`) tokenizer with 1-based UTF-8 byte columns.
+- `lib/Calcus/Parser.pm` — Recursive-descent AST builder.
+- `lib/Calcus/Eval.pm` — Constant and built-in dispatch tables and AST evaluator.
+- `lib/Calcus/Format.pm` — Canonical real, complex, and RFC-8259 JSON formatters.
+- `lib/Calcus/CLI.pm` — CLI flag parser (`--deg`, `--precision`, `--json`, `--help`, `--version`).
 - `t/calcus.t` — Zero-dependency TAP-compliant unit tests.
 - `Makefile` — Verification targets (`lint`, `unit`, `acceptance`, `test`).
 
 ## Current stage
 
-Stage 4 — `Calcus::Complex` value type with `-0` normalization and Smith's
-scaled division, imaginary literals (`3i`, `i`), complex `sqrt`/`abs`/`exp`/`ln`/
-`log10`/`pow`, and `conj`/`re`/`im`/`arg`.
+Stage 5 — Complete specification with modular `lib/Calcus/*.pm` layout and POD
+documentation.
 
 ## Running tests
 
 ```sh
```

</details>

<details open>
<summary><b>perl/calcus.pl</b> <code>(364B −19kB: -643 +9)</code></summary>

```diff
@@ -1,653 +1,19 @@
 #!/usr/bin/env perl
 use v5.40;
-use POSIX qw(ceil floor fmod log10);
+use File::Basename qw(dirname);
+use File::Spec;
+
+use lib File::Spec->catdir(dirname(File::Spec->rel2abs(__FILE__)), 'lib');
+use Calcus::CLI qw(run);
 
 =head1 NAME
 
-calcus - command-line arithmetic and complex expression calculator (Stage 4)
+calcus - command-line arithmetic, complex, and scientific calculator
 
-=head1 DESCRIPTION
+=head1 SYNOPSIS
 
-Stage 4 implementation promoting the evaluator scalar type to
-C<Calcus::Complex>, adding imaginary literals (C<3i>, C<i>), complex extensions
-for C<sqrt>, C<abs>, C<exp>, C<ln>, C<log10>, and C<^>, plus C<conj>, C<re>,
-C<im>, and C<arg>.
+    calcus [--deg] [--precision N] [--json] [--] <EXPR>...
 
 =cut
 
-package Calcus::Error;
-
-sub new ($class, $message, $col = undef) {
-    return bless { message => $message, col => $col }, $class;
-}
-
-sub message ($self) { return $self->{message}; }
-sub col ($self)     { return $self->{col}; }
-
-sub format_message ($self) {
-    if (defined $self->{col}) {
-        return "error[col $self->{col}]: $self->{message}";
-    }
-    return "error: $self->{message}";
-}
-
-package Calcus::Complex;
-
-sub new ($class, $re, $im = 0.0) {
-    my $nr = $re == 0.0 ? 0.0 : $re + 0.0;
-    my $ni = $im == 0.0 ? 0.0 : $im + 0.0;
-    return bless { re => $nr, im => $ni }, $class;
-}
-
-sub real ($class, $x) { return $class->new($x, 0.0); }
-sub imag ($class, $y) { return $class->new(0.0, $y); }
-
-sub re ($self) { return $self->{re}; }
-sub im ($self) { return $self->{im}; }
-
-sub is_real ($self) {
-    return abs($self->{im}) < Calcus::ZERO_SNAP();
-}
-
-sub require_real ($self, $context, $col = undef) {
-    if (!$self->is_real()) {
-        die Calcus::Error->new("$context requires a real value", $col);
-    }
-    return $self->{re};
-}
-
-sub modulus ($self) {
-    my $ar = abs($self->{re});
-    my $ai = abs($self->{im});
-    if ($ar > $ai) {
-        return 0.0 if $ar == 0.0;
-        my $r = $ai / $ar;
-        return $ar * sqrt(1.0 + $r * $r);
-    }
-    return 0.0 if $ai == 0.0;
-    my $r = $ar / $ai;
-    return $ai * sqrt(1.0 + $r * $r);
-}
-
-sub arg ($self) {
-    return atan2($self->{im}, $self->{re});
-}
-
-sub conj ($self) {
-    return Calcus::Complex->new($self->{re}, -$self->{im});
-}
-
-sub neg ($self) {
-    return Calcus::Complex->new(-$self->{re}, -$self->{im});
-}
-
-sub add ($self, $rhs, $col = undef) {
-    return Calcus::require_complex_finite(
-        Calcus::Complex->new($self->{re} + $rhs->{re}, $self->{im} + $rhs->{im}),
-        $col,
-    );
-}
-
-sub sub ($self, $rhs, $col = undef) {
-    return Calcus::require_complex_finite(
-        Calcus::Complex->new($self->{re} - $rhs->{re}, $self->{im} - $rhs->{im}),
-        $col,
-    );
-}
-
-sub mul ($self, $rhs, $col = undef) {
-    my $re = $self->{re} * $rhs->{re} - $self->{im} * $rhs->{im};
-    my $im = $self->{re} * $rhs->{im} + $self->{im} * $rhs->{re};
-    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
-}
-
-sub div ($self, $rhs, $col = undef) {
-    if ($rhs->{re} == 0.0 && $rhs->{im} == 0.0) {
-        die Calcus::Error->new('division by zero', $col);
-    }
-    # Smith's scaled division avoids intermediate overflow/underflow.
-    my ($a, $b, $c, $d) = ($self->{re}, $self->{im}, $rhs->{re}, $rhs->{im});
-    my ($re, $im);
-    if (abs($c) >= abs($d)) {
-        my $r = $d / $c;
-        my $denom = $c + $d * $r;
-        $re = ($a + $b * $r) / $denom;
-        $im = ($b - $a * $r) / $denom;
-    } else {
-        my $r = $c / $d;
-        my $denom = $d + $c * $r;
-        $re = ($a * $r + $b) / $denom;
-        $im = ($b * $r - $a) / $denom;
-    }
-    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
-}
-
-sub c_sqrt ($self, $col = undef) {
-    my ($x, $y) = ($self->{re}, $self->{im});
-    if ($x == 0.0 && $y == 0.0) {
-        return Calcus::Complex->real(0.0);
-    }
-    my $m = $self->modulus();
-    my $re = sqrt(0.5 * ($m + $x));
-    my $im_mag = sqrt(0.5 * ($m - $x));
-    my $im = $y < 0.0 ? -$im_mag : $im_mag;
-    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
-}
-
-sub c_exp ($self, $col = undef) {
-    my $ea = exp($self->{re});
-    return Calcus::require_complex_finite(
-        Calcus::Complex->new($ea * cos($self->{im}), $ea * sin($self->{im})),
-        $col,
-    );
-}
-
-sub c_ln ($self, $col = undef) {
-    my $m = $self->modulus();
-    if ($m == 0.0) {
-        die Calcus::Error->new('ln domain error: zero', $col);
-    }
-    return Calcus::require_complex_finite(Calcus::Complex->new(log($m), $self->arg()), $col);
-}
-
-sub c_log10 ($self, $col = undef) {
-    my $m = $self->modulus();
-    if ($m == 0.0) {
-        die Calcus::Error->new('log10 domain error: zero', $col);
-    }
-    my $ln10 = log(10.0);
-    return Calcus::require_complex_finite(
-        Calcus::Complex->new(log($m) / $ln10, $self->arg() / $ln10),
-        $col,
-    );
-}
-
-sub c_pow ($self, $exp, $col = undef) {
-    if ($self->{re} == 0.0 && $self->{im} == 0.0) {
-        if ($exp->{re} == 0.0 && $exp->{im} == 0.0) {
-            return Calcus::Complex->real(1.0);
-        }
-        if ($exp->{re} < 0.0 || abs($exp->{im}) >= Calcus::ZERO_SNAP()) {
-            die Calcus::Error->new('zero cannot be raised to this exponent', $col);
-        }
-        return Calcus::Complex->real(0.0);
-    }
-    if ($self->is_real() && $exp->is_real()) {
-        my ($b, $e) = ($self->{re}, $exp->{re});
-        if ($b > 0.0 || $e == POSIX::floor($e)) {
-            return Calcus::Complex->real(Calcus::require_finite($b**$e, $col));
-        }
-    }
-    return $self->c_ln($col)->mul($exp, $col)->c_exp($col);
-}
-
-package Calcus::AST;
-
-sub number ($value, $col)       { return { kind => 'number', value => $value, col => $col }; }
-sub imag ($value, $col)         { return { kind => 'imag', value => $value, col => $col }; }
-sub ident ($name, $col)         { return { kind => 'ident', name => $name, col => $col }; }
-sub unary ($op, $operand, $col) { return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
-sub binary ($op, $l, $r, $col)  { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
-sub call ($name, $args, $col)   { return { kind => 'call', name => $name, args => $args, col => $col }; }
-
-package Calcus::Parser;
-
-use constant {
-    TOK_NUMBER => 'number',
-    TOK_IMAG   => 'imag',
-    TOK_IDENT  => 'ident',
-    TOK_PLUS   => 'plus',
-    TOK_MINUS  => 'minus',
-    TOK_STAR   => 'star',
-    TOK_SLASH  => 'slash',
-    TOK_MOD    => 'mod',
-    TOK_CARET  => 'caret',
-    TOK_COMMA  => 'comma',
-    TOK_LPAREN => 'lparen',
-    TOK_RPAREN => 'rparen',
-    TOK_EOF    => 'eof',
-};
-
-sub new ($class, $tokens) {
-    return bless { tokens => $tokens, pos => 0 }, $class;
-}
-
-sub peek ($self) {
-    return $self->{tokens}[$self->{pos}];
-}
-
-sub advance ($self) {
-    my $tok = $self->{tokens}[$self->{pos}];
-    $self->{pos}++ if $self->{pos} < $self->{tokens}->@* - 1;
-    return $tok;
-}
-
-sub parse_expr ($self) {
-    my $left = $self->parse_term();
-    while (true) {
-        my $tok = $self->peek();
-        if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
-            $self->advance();
-            my $right = $self->parse_term();
-            $left = Calcus::AST::binary($tok->{text}, $left, $right, $tok->{col});
-        } else {
-            last;
-        }
-    }
-    return $left;
-}
-
-sub parse_term ($self) {
-    my $left = $self->parse_unary();
-    while (true) {
-        my $tok = $self->peek();
-        if ($tok->{kind} eq TOK_STAR || $tok->{kind} eq TOK_SLASH || $tok->{kind} eq TOK_MOD) {
-            $self->advance();
-            my $right = $self->parse_unary();
-            $left = Calcus::AST::binary($tok->{text}, $left, $right, $tok->{col});
-        } else {
-            last;
-        }
-    }
-    return $left;
-}
-
-sub parse_unary ($self) {
-    my $tok = $self->peek();
-    if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
-        $self->advance();
-        my $operand = $self->parse_unary();
-        return Calcus::AST::unary($tok->{text}, $operand, $tok->{col});
-    }
-    return $self->parse_power();
-}
-
-sub parse_power ($self) {
-    my $base = $self->parse_primary();
-    my $tok = $self->peek();
-    if ($tok->{kind} eq TOK_CARET) {
-        $self->advance();
-        my $exp = $self->parse_unary();
-        return Calcus::AST::binary('^', $base, $exp, $tok->{col});
-    }
-    return $base;
-}
-
-sub parse_primary ($self) {
-    my $tok = $self->peek();
-    if ($tok->{kind} eq TOK_NUMBER) {
-        $self->advance();
-        return Calcus::AST::number($tok->{value}, $tok->{col});
-    }
-    if ($tok->{kind} eq TOK_IMAG) {
-        $self->advance();
-        return Calcus::AST::imag($tok->{value}, $tok->{col});
-    }
-    if ($tok->{kind} eq TOK_IDENT) {
-        $self->advance();
-        if ($self->peek()->{kind} eq TOK_LPAREN) {
-            $self->advance();
-            my @args;
-            if ($self->peek()->{kind} ne TOK_RPAREN) {
-                push @args, $self->parse_expr();
-                while ($self->peek()->{kind} eq TOK_COMMA) {
-                    $self->advance();
-                    push @args, $self->parse_expr();
-                }
-            }
-            my $close = $self->peek();
-            if ($close->{kind} ne TOK_RPAREN) {
-                die Calcus::Error->new("expected ')'", $close->{col});
-            }
-            $self->advance();
-            return Calcus::AST::call($tok->{text}, \@args, $tok->{col});
-        }
-        return Calcus::AST::ident($tok->{text}, $tok->{col});
-    }
-    if ($tok->{kind} eq TOK_LPAREN) {
-        $self->advance();
-        if ($self->peek()->{kind} eq TOK_RPAREN) {
-            die Calcus::Error->new('empty parentheses', $tok->{col});
-        }
-        my $node = $self->parse_expr();
-        my $close = $self->peek();
-        if ($close->{kind} ne TOK_RPAREN) {
-            die Calcus::Error->new("expected ')'", $close->{col});
-        }
-        $self->advance();
-        return $node;
-    }
-    if ($tok->{kind} eq TOK_EOF) {
-        die Calcus::Error->new('expected expression', $tok->{col});
-    }
-    die Calcus::Error->new("unexpected token '$tok->{text}'", $tok->{col});
-}
-
-package Calcus;
-
-use constant {
-    ZERO_SNAP         => 1e-12,
-    DEFAULT_PRECISION => 9,
-    POS_INF           => 9**9**9,
-    NEG_INF           => -(9**9**9),
-    PI                => 3.14159265358979323846,
-    EULER             => 2.71828182845904523536,
-};
-
-my %SINGLE_CHAR = (
-    '+' => Calcus::Parser::TOK_PLUS,
-    '-' => Calcus::Parser::TOK_MINUS,
-    '*' => Calcus::Parser::TOK_STAR,
-    '/' => Calcus::Parser::TOK_SLASH,
-    '%' => Calcus::Parser::TOK_MOD,
-    '^' => Calcus::Parser::TOK_CARET,
-    ',' => Calcus::Parser::TOK_COMMA,
-    '(' => Calcus::Parser::TOK_LPAREN,
-    ')' => Calcus::Parser::TOK_RPAREN,
-);
-
-my %CONSTANTS = (
-    pi  => Calcus::Complex->real(PI),
-    e   => Calcus::Complex->real(EULER),
-    tau => Calcus::Complex->real(2.0 * PI),
-    i   => Calcus::Complex->imag(1.0),
-);
-
-sub is_finite ($x) {
-    return $x == $x && $x != POS_INF && $x != NEG_INF;
-}
-
-sub snap_zero ($x) {
-    return abs($x) < ZERO_SNAP ? 0.0 : $x + 0.0;
-}
-
-sub require_finite ($x, $col = undef) {
-    die Calcus::Error->new('non-finite result', $col) unless is_finite($x);
-    return $x;
-}
-
-sub require_complex_finite ($z, $col = undef) {
-    require_finite($z->re(), $col);
-    require_finite($z->im(), $col);
-    return $z;
-}
-
-sub round_half_away ($x) {
-    return $x >= 0.0 ? POSIX::floor($x + 0.5) : POSIX::ceil($x - 0.5);
-}
-
-my %BUILTINS = (
-    sqrt => {
-        arity => 1,
-        fn    => sub ($args, $col) { return $args->[0]->c_sqrt($col); },
-    },
-    abs => {
-        arity => 1,
-        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->modulus()); },
-    },
-    floor => {
-        arity => 1,
-        fn    => sub ($args, $col) {
-            return Calcus::Complex->real(POSIX::floor($args->[0]->require_real('floor', $col)));
-        },
-    },
-    ceil => {
-        arity => 1,
-        fn    => sub ($args, $col) {
-            return Calcus::Complex->real(POSIX::ceil($args->[0]->require_real('ceil', $col)));
-        },
-    },
-    round => {
-        arity => 1,
-        fn    => sub ($args, $col) {
-            return Calcus::Complex->real(round_half_away($args->[0]->require_real('round', $col)));
-        },
-    },
-    ln => {
-        arity => 1,
-        fn    => sub ($args, $col) { return $args->[0]->c_ln($col); },
-    },
-    log10 => {
-        arity => 1,
-        fn    => sub ($args, $col) { return $args->[0]->c_log10($col); },
-    },
-    exp => {
-        arity => 1,
-        fn    => sub ($args, $col) { return $args->[0]->c_exp($col); },
-    },
-    conj => {
-        arity => 1,
-        fn    => sub ($args, $col) { return $args->[0]->conj(); },
-    },
-    re => {
-        arity => 1,
-        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->re()); },
-    },
-    im => {
-        arity => 1,
-        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->im()); },
-    },
-    arg => {
-        arity => 1,
-        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->arg()); },
-    },
-    min => {
-        arity => 2,
-        fn    => sub ($args, $col) {
-            my $a = $args->[0]->require_real('min', $col);
-            my $b = $args->[1]->require_real('min', $col);
-            return Calcus::Complex->real($a < $b ? $a : $b);
-        },
-    },
-    max => {
-        arity => 2,
-        fn    => sub ($args, $col) {
-            my $a = $args->[0]->require_real('max', $col);
-            my $b = $args->[1]->require_real('max', $col);
-            return Calcus::Complex->real($a > $b ? $a : $b);
-        },
-    },
-    pow => {
-        arity => 2,
-        fn    => sub ($args, $col) { return $args->[0]->c_pow($args->[1], $col); },
-    },
-);
-
-sub byte_column ($source, $char_pos) {
-    my $prefix = substr($source, 0, $char_pos);
-    utf8::encode($prefix) if utf8::is_utf8($prefix);
-    return length($prefix) + 1;
-}
-
-sub format_real ($raw, $precision = DEFAULT_PRECISION) {
-    my $x = snap_zero($raw);
-    return '0' if $x == 0.0;
-
-    my $ax = abs($x);
-    if ($ax >= 1e-6 && $ax < 1e12) {
-        my $s = sprintf("%.${precision}f", $x);
-        if (index($s, '.') >= 0) {
-            $s =~ s/0+$//;
-            $s =~ s/\.$//;
-        }
-        return '0' if $s eq '-0';
-        return $s;
-    }
-
-    my $s = sprintf("%.${precision}e", $x);
-    my ($mantissa, $exp) = split(/e/i, $s, 2);
-    if (index($mantissa, '.') >= 0) {
-        $mantissa =~ s/0+$//;
-        $mantissa =~ s/\.$//;
-    }
-    my $sign = substr($exp, 0, 1) eq '-' ? '-' : '';
-    my $digits = substr($exp, 1);
-    $digits =~ s/^0+//;
-    $digits = '0' if $digits eq '';
-    return "${mantissa}e${sign}${digits}";
-}
-
-sub format_complex ($z, $precision = DEFAULT_PRECISION) {
-    my $re = snap_zero($z->re());
-    my $im = snap_zero($z->im());
-    return format_real($re, $precision) if $im == 0.0;
-
-    if ($re == 0.0) {
-        return 'i'  if abs($im - 1.0) < ZERO_SNAP;
-        return '-i' if abs($im + 1.0) < ZERO_SNAP;
-        return format_real($im, $precision) . 'i';
-    }
-
-    my $sign = $im > 0.0 ? '+' : '-';
-    my $aim = abs($im);
-    my $mag = abs($aim - 1.0) < ZERO_SNAP ? 'i' : format_real($aim, $precision) . 'i';
-    return format_real($re, $precision) . " $sign $mag";
-}
-
-sub tokenize ($source) {
-    my @tokens;
-    pos($source) = 0;
-    my $len = length($source);
-
-    while (pos($source) < $len) {
-        if ($source =~ /\G[ \t\n\r]+/gc) {
-            next;
-        }
-        my $start = pos($source);
-        my $col = byte_column($source, $start);
-        if ($source =~ /\G((?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?)(i(?![A-Za-z0-9_]))?/gc) {
-            my ($lexeme, $imag_suffix) = ($1, $2);
-            my $val = 0.0 + $lexeme;
-            die Calcus::Error->new('number literal out of range', $col) unless is_finite($val);
-            my $kind = defined($imag_suffix) ? Calcus::Parser::TOK_IMAG : Calcus::Parser::TOK_NUMBER;
-            push @tokens, {
-                kind  => $kind,
-                text  => defined($imag_suffix) ? "${lexeme}i" : $lexeme,
-                value => $val,
-                col   => $col,
-            };
-            next;
-        }
-        if ($source =~ /\G([A-Za-z_][A-Za-z0-9_]*)/gc) {
-            push @tokens, { kind => Calcus::Parser::TOK_IDENT, text => $1, value => 0.0, col => $col };
-            next;
-        }
-        my $ch = substr($source, $start, 1);
-        if (exists $SINGLE_CHAR{$ch}) {
-            pos($source) = $start + 1;
-            push @tokens, { kind => $SINGLE_CHAR{$ch}, text => $ch, value => 0.0, col => $col };
-            next;
-        }
-        die Calcus::Error->new("unexpected character '$ch'", $col);
-    }
-
-    push @tokens, {
-        kind  => Calcus::Parser::TOK_EOF,
-        text  => '',
-        value => 0.0,
-        col   => byte_column($source, $len),
-    };
-    return \@tokens;
-}
-
-sub eval_ast ($node) {
-    my $kind = $node->{kind};
-    if ($kind eq 'number') {
-        return Calcus::Complex->real($node->{value});
-    }
-    if ($kind eq 'imag') {
-        return Calcus::Complex->imag($node->{value});
-    }
-    if ($kind eq 'ident') {
-        my $name = $node->{name};
-        return $CONSTANTS{$name} if exists $CONSTANTS{$name};
-        die Calcus::Error->new("unknown identifier '$name'", $node->{col});
-    }
-    if ($kind eq 'unary') {
-        my $v = eval_ast($node->{operand});
-        return $node->{op} eq '-' ? $v->neg() : $v;
-    }
-    if ($kind eq 'binary') {
-        my $l = eval_ast($node->{left});
-        my $r = eval_ast($node->{right});
-        my $op = $node->{op};
-        return $l->add($r, $node->{col}) if $op eq '+';
-        return $l->sub($r, $node->{col}) if $op eq '-';
-        return $l->mul($r, $node->{col}) if $op eq '*';
-        return $l->div($r, $node->{col}) if $op eq '/';
-        if ($op eq '%') {
-            my $a = $l->require_real('%', $node->{col});
-            my $b = $r->require_real('%', $node->{col});
-            die Calcus::Error->new('modulo by zero', $node->{col}) if $b == 0.0;
-            return Calcus::Complex->real(require_finite(POSIX::fmod($a, $b), $node->{col}));
-        }
-        return $l->c_pow($r, $node->{col}) if $op eq '^';
-        die Calcus::Error->new("unsupported operator '$op'", $node->{col});
-    }
-    if ($kind eq 'call') {
-        my $name = $node->{name};
-        my $entry = $BUILTINS{$name};
-        die Calcus::Error->new("unknown function '$name'", $node->{col}) unless $entry;
-        my $got = scalar $node->{args}->@*;
-        my $want = $entry->{arity};
-        if ($got != $want) {
-            my $noun = $want == 1 ? 'argument' : 'arguments';
-            die Calcus::Error->new("function '$name' expects $want $noun, got $got", $node->{col});
-        }
-        my @vals = map { eval_ast($_) } $node->{args}->@*;
-        return require_complex_finite($entry->{fn}->(\@vals, $node->{col}), $node->{col});
-    }
-    die Calcus::Error->new("invalid AST node '$kind'", $node->{col});
-}
-
-sub eval_expression ($source) {
-    my $tokens = tokenize($source);
-    my $parser = Calcus::Parser->new($tokens);
-    my $ast    = $parser->parse_expr();
-    my $end    = $parser->peek();
-    if ($end->{kind} ne Calcus::Parser::TOK_EOF) {
-        die Calcus::Error->new("unexpected token '$end->{text}'", $end->{col});
-    }
-    return require_complex_finite(eval_ast($ast));
-}
-
-sub main (@argv) {
-    my @parts;
-    my $after_dd = false;
-
-    for my $arg (@argv) {
-        if (!$after_dd && $arg eq '--') {
-            $after_dd = true;
-            next;
-        }
-        if (!$after_dd && $arg =~ /^-/ && $arg !~ /^-(?:\d|\.)/) {
-            print STDERR "error: unknown option '$arg'\n";
-            return 2;
-        }
-        push @parts, $arg;
-    }
-
-    if (!@parts) {
-        print STDERR "usage: calcus [--] <EXPR>...\n";
-        return 2;
-    }
-
-    my $expr = join(' ', @parts);
-    try {
-        my $value = eval_expression($expr);
-        say format_complex($value);
-        return 0;
-    } catch ($err) {
-        if (ref($err) eq 'Calcus::Error') {
-            say STDERR $err->format_message();
-        } else {
-            chomp $err;
-            say STDERR "error: $err";
-        }
-        return 1;
-    }
-}
-
-exit main(@ARGV) unless caller;
-
-1;
+exit run(@ARGV);
```

</details>

<details open>
<summary><b>perl/t/calcus.t</b> <code>(6kB +1.6kB: -44 +77)</code></summary>

```diff
@@ -2,10 +2,16 @@
 use v5.40;
 use File::Basename qw(dirname);
 use File::Spec;
 
-my $dir = dirname(File::Spec->rel2abs(__FILE__));
-require File::Spec->catfile($dir, '..', 'calcus.pl');
+use lib File::Spec->catdir(dirname(File::Spec->rel2abs(__FILE__)), '..', 'lib');
+use Calcus::CLI qw(parse_args);
+use Calcus::Complex;
+use Calcus::Error;
+use Calcus::Eval qw(eval_ast eval_expression);
+use Calcus::Format qw(format_complex format_json format_real);
+use Calcus::Lexer qw(tokenize);
+use Calcus::Parser qw(ast_binary ast_number);
 
 my $passed = 0;
 my $failed = 0;
 my $count  = 0;

@@ -39,58 +45,85 @@
         say "#   got: $err" unless $msg_ok && $col_ok;
     }
 }
 
-# Real & complex formatting.
-is(Calcus::format_real(-0.0), '0', 'negative zero formats as 0');
-is(Calcus::format_real(5e-13), '0', 'below ZERO_SNAP snaps to 0');
-is(Calcus::format_real(1e12), '1e12', 'scientific notation omits + sign');
-is(Calcus::format_real(2.5e-7), '2.5e-7', 'scientific notation strips leading zeros');
-is(Calcus::format_real(3.500, 3), '3.5', 'fixed notation strips trailing zeros');
-is(Calcus::format_complex(Calcus::Complex->new(0, 1)), 'i', 'unit imag formats as i');
-is(Calcus::format_complex(Calcus::Complex->new(0, -1)), '-i', 'neg unit imag formats as -i');
-is(Calcus::format_complex(Calcus::Complex->new(2, -1)), '2 - i', '2 - i formats cleanly');
-is(Calcus::format_complex(Calcus::Complex->new(0, 3)), '3i', 'pure imag 3i');
+sub throws_die ($code, $pattern, $name) {
+    try {
+        $code->();
+        ok(false, "$name (did not die)");
+    } catch ($err) {
+        my $match = $err =~ $pattern;
+        ok($match, $name);
+        say "#   got: $err" unless $match;
+    }
+}
 
-# Complex edge branches (Smith scaling, -0 normalization on arg).
+# Formatting & JSON escaping.
+is(format_real(-0.0), '0', 'negative zero formats as 0');
+is(format_real(5e-13), '0', 'below ZERO_SNAP snaps to 0');
+is(format_real(1e12), '1e12', 'scientific notation omits + sign');
+is(format_real(2.5e-7), '2.5e-7', 'scientific notation strips leading zeros');
+is(format_real(3.500, 3), '3.5', 'fixed notation strips trailing zeros');
+is(format_complex(Calcus::Complex->new(0, 1)), 'i', 'unit imag');
+is(format_complex(Calcus::Complex->new(0, -1)), '-i', 'neg unit imag');
+is(format_complex(Calcus::Complex->new(2, -1)), '2 - i', '2 - i');
+is(
+    format_json("a\\b\"c\n\r\t\x01", Calcus::Complex->new(1, 2), 4),
+    '{"expr":"a\\\\b\\"c\\n\\r\\t\\u0001","real":1,"imag":2,"formatted":"1 + 2i"}',
+    'RFC-8259 JSON escaping',
+);
+
+# Complex arithmetic & trig singularities.
 my $scaled = Calcus::Complex->new(1, 2)->div(Calcus::Complex->new(1, 3), 1);
-is(Calcus::format_complex($scaled, 4), '0.7 - 0.1i', 'Smith division |d| > |c|');
-is(Calcus::format_real(Calcus::Complex->new(-1, -0.0)->arg(), 4), '3.1416', 'arg(-1) is +pi');
-is(Calcus::Complex->new(0, 0)->modulus(), '0', 'modulus of zero is 0');
-is(Calcus::format_complex(Calcus::Complex->new(0, 0)->c_sqrt()), '0', 'sqrt(0) is 0');
+is(format_complex($scaled, 4), '0.7 - 0.1i', 'Smith division |d| > |c|');
+is(format_real(Calcus::Complex->new(-1, -0.0)->arg(), 4), '3.1416', 'arg(-1) is +pi');
+is(Calcus::Complex->new(0, 0)->modulus(), '0', 'modulus(0) is 0');
+is(format_complex(Calcus::Complex->new(0, 0)->c_sqrt()), '0', 'sqrt(0) is 0');
+is(format_complex(eval_expression('tan(i)'), 4), '0.7616i', 'tan(i) complex');
+throws_calc_error(sub { eval_expression('tan(pi/2)') }, qr/tan singularity/, 1, 'tan(pi/2) singularity');
+throws_calc_error(sub { eval_expression('tanh(i*pi/2)') }, qr/tanh singularity/, 1, 'tanh(i*pi/2) singularity');
+throws_calc_error(sub { eval_expression('atan(i)') }, qr/atan singularity/, 1, 'atan(i) singularity');
+throws_calc_error(sub { eval_expression('atan(-i)') }, qr/atan singularity/, 1, 'atan(-i) singularity');
+throws_calc_error(sub { eval_expression('atan2(i, 1)') }, qr/requires a real value/, 1, 'atan2 complex y');
+throws_calc_error(sub { eval_expression('atan2(1, i)') }, qr/requires a real value/, 1, 'atan2 complex x');
 
-# Error paths.
-throws_calc_error(sub { Calcus::tokenize('1e999') }, qr/out of range/, 1, 'overflow literal');
-throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'div by zero');
-throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'mod by zero');
-throws_calc_error(sub { Calcus::eval_expression('i % 2') }, qr/requires a real value/, 3, 'complex modulo');
-throws_calc_error(sub { Calcus::eval_expression('floor(i)') }, qr/requires a real value/, 1, 'complex floor');
-throws_calc_error(sub { Calcus::eval_expression('min(1, i)') }, qr/requires a real value/, 1, 'complex min');
-throws_calc_error(sub { Calcus::eval_expression('0^-1') }, qr/raised to this exponent/, 2, '0^-1');
-throws_calc_error(sub { Calcus::eval_expression('0^i') }, qr/raised to this exponent/, 2, '0^i');
-throws_calc_error(sub { Calcus::eval_expression('ln(0)') }, qr/ln domain error/, 1, 'ln(0)');
-throws_calc_error(sub { Calcus::eval_expression('log10(0)') }, qr/log10 domain error/, 1, 'log10(0)');
-throws_calc_error(sub { Calcus::eval_expression('foo') }, qr/unknown identifier/, 1, 'unknown ident');
-throws_calc_error(sub { Calcus::eval_expression('bar(1)') }, qr/unknown function/, 1, 'unknown func');
-throws_calc_error(sub { Calcus::eval_expression('conj()') }, qr/expects 1 argument/, 1, 'arity 1');
-throws_calc_error(sub { Calcus::eval_expression('min(1)') }, qr/expects 2 arguments/, 1, 'arity 2');
-throws_calc_error(sub { Calcus::eval_expression('min(1, 2') }, qr/expected '\)'/, 9, 'missing rparen');
-throws_calc_error(sub { Calcus::eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens');
-throws_calc_error(sub { Calcus::eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token');
-throws_calc_error(sub { Calcus::eval_expression('+') }, qr/expected expression/, 2, 'dangling unary');
-throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII col');
-throws_calc_error(sub { Calcus::eval_ast({ kind => 'bogus', col => 1 }) }, qr/invalid AST/, 1, 'bad AST');
+# Lexer, parser, and evaluator error paths.
+throws_calc_error(sub { tokenize('1e999') }, qr/out of range/, 1, 'overflow literal');
+throws_calc_error(sub { eval_expression('1 / 0') }, qr/division by zero/, 3, 'div by zero');
+throws_calc_error(sub { eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'mod by zero');
+throws_calc_error(sub { eval_expression('i % 2') }, qr/requires a real value/, 3, 'complex modulo');
+throws_calc_error(sub { eval_expression('floor(i)') }, qr/requires a real value/, 1, 'complex floor');
+throws_calc_error(sub { eval_expression('min(1, i)') }, qr/requires a real value/, 1, 'complex min');
+throws_calc_error(sub { eval_expression('0^-1') }, qr/raised to this exponent/, 2, '0^-1');
+throws_calc_error(sub { eval_expression('0^i') }, qr/raised to this exponent/, 2, '0^i');
+throws_calc_error(sub { eval_expression('ln(0)') }, qr/ln domain error/, 1, 'ln(0)');
+throws_calc_error(sub { eval_expression('log10(0)') }, qr/log10 domain error/, 1, 'log10(0)');
+throws_calc_error(sub { eval_expression('foo') }, qr/unknown identifier/, 1, 'unknown ident');
+throws_calc_error(sub { eval_expression('bar(1)') }, qr/unknown function/, 1, 'unknown func');
+throws_calc_error(sub { eval_expression('conj()') }, qr/expects 1 argument/, 1, 'arity 1');
+throws_calc_error(sub { eval_expression('min(1)') }, qr/expects 2 arguments/, 1, 'arity 2');
+throws_calc_error(sub { eval_expression('min(1, 2') }, qr/expected '\)'/, 9, 'missing rparen');
+throws_calc_error(sub { eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens');
+throws_calc_error(sub { eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token');
+throws_calc_error(sub { eval_expression('+') }, qr/expected expression/, 2, 'dangling unary');
+throws_calc_error(sub { eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII col');
+throws_calc_error(sub { eval_ast({ kind => 'bogus', col => 1 }) }, qr/invalid AST/, 1, 'bad AST');
 throws_calc_error(
-    sub {
-        Calcus::eval_ast(
-            Calcus::AST::binary('&', Calcus::AST::number(1, 1), Calcus::AST::number(2, 3), 2)
-        );
-    },
+    sub { eval_ast(ast_binary('&', ast_number(1, 1), ast_number(2, 3), 2)) },
     qr/unsupported operator/,
     2,
     'unsupported operator',
 );
-
 is(Calcus::Error->new('non-finite result')->format_message(), 'error: non-finite result', 'unlocated error');
 
+# CLI option parsing branches.
+my $parsed = parse_args('--precision=4', '--deg', '--json', '--', '-2+5');
+is($parsed->{precision}, 4, 'parse --precision=4');
+ok($parsed->{deg} && $parsed->{json}, 'parse --deg and --json');
+is(join(' ', $parsed->{parts}->@*), '-2+5', 'parse after --');
+throws_die(sub { parse_args('--precision') }, qr/requires an argument/, 'missing precision arg');
+throws_die(sub { parse_args('--precision', 'abc') }, qr/invalid precision/, 'non-numeric precision');
+throws_die(sub { parse_args('--precision', '16') }, qr/0\.\.=15/, 'out-of-range precision');
+throws_die(sub { parse_args('--bogus') }, qr/unknown option/, 'unknown CLI option');
+
 say "1..$count";
 exit($failed == 0 ? 0 : 1);
```

</details>

<details open>
<summary><b>perl/lib/Calcus/CLI.pm</b> <code>(added, +3.5kB: -0 +137)</code></summary>

```diff
@@ -1,0 +1,137 @@
+package Calcus::CLI;
+use v5.40;
+use Exporter 'import';
+use Calcus::Error qw(DEFAULT_PRECISION VERSION);
+use Calcus::Eval qw(eval_expression);
+use Calcus::Format qw(format_complex format_json);
+
+=head1 NAME
+
+Calcus::CLI - Command-line option parsing and process runner
+
+=head1 DESCRIPTION
+
+Parses C<--deg>, C<--precision>, C<--json>, C<--help>/C<-h>, and
+C<--version>/C<-V>, dispatches evaluation, and maps errors to exit codes
+C<0>/C<1>/C<2>.
+
+=cut
+
+our @EXPORT_OK = qw(usage parse_args run);
+
+sub usage () {
+    return <<'END_USAGE';
+usage: calcus [OPTIONS] [--] <EXPR>...
+
+Options:
+  --deg              Use degrees for real trig inputs and inverse/arg outputs
+  --precision <N>    Decimal precision (0..=15, default 9)
+  --json             Emit a single-line JSON result
+  -h, --help         Show this help text and exit
+  -V, --version      Show version and exit
+END_USAGE
+}
+
+sub _parse_precision ($raw) {
+    if (!defined($raw) || $raw !~ /^\d+$/) {
+        die "invalid precision value '" . (defined($raw) ? $raw : '') . "'\n";
+    }
+    my $n = 0 + $raw;
+    if ($n < 0 || $n > 15) {
+        die "precision must be in 0..=15, got $n\n";
+    }
+    return $n;
+}
+
+sub parse_args (@argv) {
+    my %opts = (
+        deg       => false,
+        precision => DEFAULT_PRECISION,
+        json      => false,
+        help      => false,
+        version   => false,
+        parts     => [],
+    );
+
+    my $after_dd = false;
+    my $idx = 0;
+    while ($idx < @argv) {
+        my $arg = $argv[$idx++];
+        if (!$after_dd && $arg eq '--') {
+            $after_dd = true;
+            next;
+        }
+        if ($after_dd) {
+            push $opts{parts}->@*, $arg;
+            next;
+        }
+        if ($arg eq '--deg') {
+            $opts{deg} = true;
+        } elsif ($arg eq '--json') {
+            $opts{json} = true;
+        } elsif ($arg eq '-h' || $arg eq '--help') {
+            $opts{help} = true;
+        } elsif ($arg eq '-V' || $arg eq '--version') {
+            $opts{version} = true;
+        } elsif ($arg eq '--precision') {
+            die "option '--precision' requires an argument\n" if $idx >= @argv;
+            $opts{precision} = _parse_precision($argv[$idx++]);
+        } elsif ($arg =~ /^--precision=(.*)$/s) {
+            $opts{precision} = _parse_precision($1);
+        } elsif ($arg =~ /^-/ && $arg !~ /^-(?:\d|\.)/) {
+            die "unknown option '$arg'\n";
+        } else {
+            push $opts{parts}->@*, $arg;
+        }
+    }
+
+    return \%opts;
+}
+
+sub run (@argv) {
+    my $out_fh = \*STDOUT;
+    my $err_fh = \*STDERR;
+
+    my $opts;
+    try {
+        $opts = parse_args(@argv);
+    } catch ($err) {
+        chomp $err;
+        print {$err_fh} "error: $err\n";
+        return 2;
+    }
+
+    if ($opts->{help}) {
+        print {$out_fh} usage();
+        return 0;
+    }
+    if ($opts->{version}) {
+        print {$out_fh} 'calcus ' . VERSION . "\n";
+        return 0;
+    }
+    if (!$opts->{parts}->@*) {
+        print {$err_fh} usage();
+        return 2;
+    }
+
+    my $expr = join(' ', $opts->{parts}->@*);
+    try {
+        my $value = eval_expression($expr, { deg => $opts->{deg} });
+        if ($opts->{json}) {
+            print {$out_fh} format_json($expr, $value, $opts->{precision}) . "\n";
+        } else {
+            print {$out_fh} format_complex($value, $opts->{precision}) . "\n";
+        }
+        return 0;
+    } catch ($err) {
+        if (ref($err) eq 'Calcus::Error') {
+            print {$err_fh} $err->format_message() . "\n";
+        } else {
+            chomp $err;
+            print {$err_fh} "error: $err\n";
+        }
+        return 1;
+    }
+}
+
+1;
```

</details>

<details open>
<summary><b>perl/lib/Calcus/Complex.pm</b> <code>(added, +7kB: -0 +244)</code></summary>

```diff
@@ -1,0 +1,244 @@
+package Calcus::Complex;
+use v5.40;
+use POSIX qw(cosh floor sinh);
+use Calcus::Error qw(ZERO_SNAP require_finite);
+
+=head1 NAME
+
+Calcus::Complex - Immutable IEEE-754 complex scalar arithmetic
+
+=head1 DESCRIPTION
+
+Implements complex arithmetic, Smith's scaled division, principal branches for
+C<sqrt>, C<ln>, C<log10>, and C<pow>, plus trigonometric and hyperbolic
+functions with singularity checks.
+
+=cut
+
+sub _check_finite ($z, $col = undef) {
+    require_finite($z->{re}, $col);
+    require_finite($z->{im}, $col);
+    return $z;
+}
+
+sub new ($class, $re, $im = 0.0) {
+    my $nr = $re == 0.0 ? 0.0 : $re + 0.0;
+    my $ni = $im == 0.0 ? 0.0 : $im + 0.0;
+    return bless { re => $nr, im => $ni }, $class;
+}
+
+sub real ($class, $x) { return $class->new($x, 0.0); }
+sub imag ($class, $y) { return $class->new(0.0, $y); }
+
+sub re ($self) { return $self->{re}; }
+sub im ($self) { return $self->{im}; }
+
+sub is_real ($self) {
+    return abs($self->{im}) < ZERO_SNAP;
+}
+
+sub require_real ($self, $context, $col = undef) {
+    if (!$self->is_real()) {
+        die Calcus::Error->new("$context requires a real value", $col);
+    }
+    return $self->{re};
+}
+
+sub modulus ($self) {
+    my $ar = abs($self->{re});
+    my $ai = abs($self->{im});
+    if ($ar > $ai) {
+        return 0.0 if $ar == 0.0;
+        my $r = $ai / $ar;
+        return $ar * sqrt(1.0 + $r * $r);
+    }
+    return 0.0 if $ai == 0.0;
+    my $r = $ar / $ai;
+    return $ai * sqrt(1.0 + $r * $r);
+}
+
+sub arg ($self) {
+    return atan2($self->{im}, $self->{re});
+}
+
+sub conj ($self) {
+    return Calcus::Complex->new($self->{re}, -$self->{im});
+}
+
+sub neg ($self) {
+    return Calcus::Complex->new(-$self->{re}, -$self->{im});
+}
+
+sub add ($self, $rhs, $col = undef) {
+    return _check_finite(
+        Calcus::Complex->new($self->{re} + $rhs->{re}, $self->{im} + $rhs->{im}),
+        $col,
+    );
+}
+
+sub sub ($self, $rhs, $col = undef) {
+    return _check_finite(
+        Calcus::Complex->new($self->{re} - $rhs->{re}, $self->{im} - $rhs->{im}),
+        $col,
+    );
+}
+
+sub mul ($self, $rhs, $col = undef) {
+    my $re = $self->{re} * $rhs->{re} - $self->{im} * $rhs->{im};
+    my $im = $self->{re} * $rhs->{im} + $self->{im} * $rhs->{re};
+    return _check_finite(Calcus::Complex->new($re, $im), $col);
+}
+
+sub div ($self, $rhs, $col = undef) {
+    if ($rhs->{re} == 0.0 && $rhs->{im} == 0.0) {
+        die Calcus::Error->new('division by zero', $col);
+    }
+    my ($a, $b, $c, $d) = ($self->{re}, $self->{im}, $rhs->{re}, $rhs->{im});
+    my ($re, $im);
+    if (abs($c) >= abs($d)) {
+        my $r = $d / $c;
+        my $denom = $c + $d * $r;
+        $re = ($a + $b * $r) / $denom;
+        $im = ($b - $a * $r) / $denom;
+    } else {
+        my $r = $c / $d;
+        my $denom = $d + $c * $r;
+        $re = ($a * $r + $b) / $denom;
+        $im = ($b * $r - $a) / $denom;
+    }
+    return _check_finite(Calcus::Complex->new($re, $im), $col);
+}
+
+sub c_sqrt ($self, $col = undef) {
+    my ($x, $y) = ($self->{re}, $self->{im});
+    if ($x == 0.0 && $y == 0.0) {
+        return Calcus::Complex->real(0.0);
+    }
+    my $m = $self->modulus();
+    my $re = sqrt(0.5 * ($m + $x));
+    my $im_mag = sqrt(0.5 * ($m - $x));
+    my $im = $y < 0.0 ? -$im_mag : $im_mag;
+    return _check_finite(Calcus::Complex->new($re, $im), $col);
+}
+
+sub c_exp ($self, $col = undef) {
+    my $ea = exp($self->{re});
+    return _check_finite(
+        Calcus::Complex->new($ea * cos($self->{im}), $ea * sin($self->{im})),
+        $col,
+    );
+}
+
+sub c_ln ($self, $col = undef) {
+    my $m = $self->modulus();
+    if ($m == 0.0) {
+        die Calcus::Error->new('ln domain error: zero', $col);
+    }
+    return _check_finite(Calcus::Complex->new(log($m), $self->arg()), $col);
+}
+
+sub c_log10 ($self, $col = undef) {
+    my $m = $self->modulus();
+    if ($m == 0.0) {
+        die Calcus::Error->new('log10 domain error: zero', $col);
+    }
+    my $ln10 = log(10.0);
+    return _check_finite(
+        Calcus::Complex->new(log($m) / $ln10, $self->arg() / $ln10),
+        $col,
+    );
+}
+
+sub c_pow ($self, $exp, $col = undef) {
+    if ($self->{re} == 0.0 && $self->{im} == 0.0) {
+        if ($exp->{re} == 0.0 && $exp->{im} == 0.0) {
+            return Calcus::Complex->real(1.0);
+        }
+        if ($exp->{re} < 0.0 || abs($exp->{im}) >= ZERO_SNAP) {
+            die Calcus::Error->new('zero cannot be raised to this exponent', $col);
+        }
+        return Calcus::Complex->real(0.0);
+    }
+    if ($self->is_real() && $exp->is_real()) {
+        my ($b, $e) = ($self->{re}, $exp->{re});
+        if ($b > 0.0 || $e == POSIX::floor($e)) {
+            return Calcus::Complex->real(require_finite($b**$e, $col));
+        }
+    }
+    return $self->c_ln($col)->mul($exp, $col)->c_exp($col);
+}
+
+sub c_sin ($self, $col = undef) {
+    my ($a, $b) = ($self->{re}, $self->{im});
+    return _check_finite(
+        Calcus::Complex->new(sin($a) * POSIX::cosh($b), cos($a) * POSIX::sinh($b)),
+        $col,
+    );
+}
+
+sub c_cos ($self, $col = undef) {
+    my ($a, $b) = ($self->{re}, $self->{im});
+    return _check_finite(
+        Calcus::Complex->new(cos($a) * POSIX::cosh($b), -sin($a) * POSIX::sinh($b)),
+        $col,
+    );
+}
+
+sub c_tan ($self, $col = undef) {
+    my $denom = $self->c_cos($col);
+    if ($denom->modulus() < ZERO_SNAP) {
+        die Calcus::Error->new('tan singularity', $col);
+    }
+    return $self->c_sin($col)->div($denom, $col);
+}
+
+sub c_sinh ($self, $col = undef) {
+    my ($a, $b) = ($self->{re}, $self->{im});
+    return _check_finite(
+        Calcus::Complex->new(POSIX::sinh($a) * cos($b), POSIX::cosh($a) * sin($b)),
+        $col,
+    );
+}
+
+sub c_cosh ($self, $col = undef) {
+    my ($a, $b) = ($self->{re}, $self->{im});
+    return _check_finite(
+        Calcus::Complex->new(POSIX::cosh($a) * cos($b), POSIX::sinh($a) * sin($b)),
+        $col,
+    );
+}
+
+sub c_tanh ($self, $col = undef) {
+    my $denom = $self->c_cosh($col);
+    if ($denom->modulus() < ZERO_SNAP) {
+        die Calcus::Error->new('tanh singularity', $col);
+    }
+    return $self->c_sinh($col)->div($denom, $col);
+}
+
+sub c_asin ($self, $col = undef) {
+    my $i = Calcus::Complex->imag(1.0);
+    my $one = Calcus::Complex->real(1.0);
+    my $inner = $i->mul($self, $col)->add($one->sub($self->mul($self, $col), $col)->c_sqrt($col), $col);
+    return $i->neg()->mul($inner->c_ln($col), $col);
+}
+
+sub c_acos ($self, $col = undef) {
+    my $i = Calcus::Complex->imag(1.0);
+    my $one = Calcus::Complex->real(1.0);
+    my $root = $one->sub($self->mul($self, $col), $col)->c_sqrt($col);
+    my $inner = $self->add($i->mul($root, $col), $col);
+    return $i->neg()->mul($inner->c_ln($col), $col);
+}
+
+sub c_atan ($self, $col = undef) {
+    my $i = Calcus::Complex->imag(1.0);
+    my $denom = $i->sub($self, $col);
+    if ($denom->modulus() < ZERO_SNAP || $i->add($self, $col)->modulus() < ZERO_SNAP) {
+        die Calcus::Error->new('atan singularity', $col);
+    }
+    my $ratio = $i->add($self, $col)->div($denom, $col);
+    return Calcus::Complex->imag(0.5)->mul($ratio->c_ln($col), $col);
+}
+
+1;
```

</details>

<details open>
<summary><b>perl/lib/Calcus/Error.pm</b> <code>(added, +1.8kB: -0 +84)</code></summary>

```diff
@@ -1,0 +1,84 @@
+package Calcus::Error;
+use v5.40;
+use Exporter 'import';
+use POSIX qw(ceil floor);
+
+=head1 NAME
+
+Calcus::Error - Exception type and numeric guards for calcus
+
+=head1 DESCRIPTION
+
+Defines the structured C<Calcus::Error> exception carrying an optional 1-based
+UTF-8 byte column, along with shared numeric constants and finiteness helpers.
+
+=cut
+
+our @EXPORT_OK = qw(
+    ZERO_SNAP
+    DEFAULT_PRECISION
+    VERSION
+    PI
+    EULER
+    DEG_TO_RAD
+    RAD_TO_DEG
+    is_finite
+    snap_zero
+    require_finite
+    round_half_away
+    byte_column
+);
+
+use constant {
+    ZERO_SNAP         => 1e-12,
+    DEFAULT_PRECISION => 9,
+    VERSION           => '0.1.0',
+    POS_INF           => 9**9**9,
+    NEG_INF           => -(9**9**9),
+    PI                => 3.14159265358979323846,
+    EULER             => 2.71828182845904523536,
+};
+
+use constant {
+    DEG_TO_RAD => PI / 180.0,
+    RAD_TO_DEG => 180.0 / PI,
+};
+
+sub new ($class, $message, $col = undef) {
+    return bless { message => $message, col => $col }, $class;
+}
+
+sub message ($self) { return $self->{message}; }
+sub col ($self)     { return $self->{col}; }
+
+sub format_message ($self) {
+    if (defined $self->{col}) {
+        return "error[col $self->{col}]: $self->{message}";
+    }
+    return "error: $self->{message}";
+}
+
+sub is_finite ($x) {
+    return $x == $x && $x != POS_INF && $x != NEG_INF;
+}
+
+sub snap_zero ($x) {
+    return abs($x) < ZERO_SNAP ? 0.0 : $x + 0.0;
+}
+
+sub require_finite ($x, $col = undef) {
+    die Calcus::Error->new('non-finite result', $col) unless is_finite($x);
+    return $x;
+}
+
+sub round_half_away ($x) {
+    return $x >= 0.0 ? POSIX::floor($x + 0.5) : POSIX::ceil($x - 0.5);
+}
+
+sub byte_column ($source, $char_pos) {
+    my $prefix = substr($source, 0, $char_pos);
+    utf8::encode($prefix) if utf8::is_utf8($prefix);
+    return length($prefix) + 1;
+}
+
+1;
```

</details>

<details open>
<summary><b>perl/lib/Calcus/Eval.pm</b> <code>(added, +8kB: -0 +238)</code></summary>

```diff
@@ -1,0 +1,238 @@
+package Calcus::Eval;
+use v5.40;
+use Exporter 'import';
+use POSIX qw(ceil floor fmod);
+use Calcus::Complex;
+use Calcus::Error qw(DEG_TO_RAD EULER PI RAD_TO_DEG require_finite round_half_away);
+use Calcus::Parser qw(parse_expression);
+
+=head1 NAME
+
+Calcus::Eval - AST evaluator and built-in dispatch table
+
+=head1 DESCRIPTION
+
+Evaluates C<Calcus::Parser> AST nodes over C<Calcus::Complex> scalars, honoring
+the optional C<deg> flag for real trigonometric inputs and inverse/argument
+outputs.
+
+=cut
+
+our @EXPORT_OK = qw(%CONSTANTS %BUILTINS eval_ast eval_expression);
+
+our %CONSTANTS = (
+    pi  => Calcus::Complex->real(PI),
+    e   => Calcus::Complex->real(EULER),
+    tau => Calcus::Complex->real(2.0 * PI),
+    i   => Calcus::Complex->imag(1.0),
+);
+
+sub _scale_trig_input ($z, $deg) {
+    return ($deg && $z->is_real()) ? Calcus::Complex->real($z->re() * DEG_TO_RAD) : $z;
+}
+
+sub _scale_trig_output ($z, $deg) {
+    return ($deg && $z->is_real()) ? Calcus::Complex->real($z->re() * RAD_TO_DEG) : $z;
+}
+
+our %BUILTINS = (
+    sqrt => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_sqrt($col); },
+    },
+    abs => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return Calcus::Complex->real($args->[0]->modulus()); },
+    },
+    floor => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return Calcus::Complex->real(POSIX::floor($args->[0]->require_real('floor', $col)));
+        },
+    },
+    ceil => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return Calcus::Complex->real(POSIX::ceil($args->[0]->require_real('ceil', $col)));
+        },
+    },
+    round => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return Calcus::Complex->real(round_half_away($args->[0]->require_real('round', $col)));
+        },
+    },
+    ln => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_ln($col); },
+    },
+    log10 => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_log10($col); },
+    },
+    exp => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_exp($col); },
+    },
+    conj => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->conj(); },
+    },
+    re => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return Calcus::Complex->real($args->[0]->re()); },
+    },
+    im => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return Calcus::Complex->real($args->[0]->im()); },
+    },
+    arg => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            my $angle = $args->[0]->arg();
+            $angle *= RAD_TO_DEG if $opts->{deg};
+            return Calcus::Complex->real($angle);
+        },
+    },
+    sin => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return _scale_trig_input($args->[0], $opts->{deg})->c_sin($col);
+        },
+    },
+    cos => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return _scale_trig_input($args->[0], $opts->{deg})->c_cos($col);
+        },
+    },
+    tan => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return _scale_trig_input($args->[0], $opts->{deg})->c_tan($col);
+        },
+    },
+    asin => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return _scale_trig_output($args->[0]->c_asin($col), $opts->{deg});
+        },
+    },
+    acos => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return _scale_trig_output($args->[0]->c_acos($col), $opts->{deg});
+        },
+    },
+    atan => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) {
+            return _scale_trig_output($args->[0]->c_atan($col), $opts->{deg});
+        },
+    },
+    sinh => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_sinh($col); },
+    },
+    cosh => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_cosh($col); },
+    },
+    tanh => {
+        arity => 1,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_tanh($col); },
+    },
+    atan2 => {
+        arity => 2,
+        fn    => sub ($args, $opts, $col) {
+            my $y = $args->[0]->require_real('atan2', $col);
+            my $x = $args->[1]->require_real('atan2', $col);
+            my $angle = atan2($y, $x);
+            $angle *= RAD_TO_DEG if $opts->{deg};
+            return Calcus::Complex->real($angle);
+        },
+    },
+    min => {
+        arity => 2,
+        fn    => sub ($args, $opts, $col) {
+            my $a = $args->[0]->require_real('min', $col);
+            my $b = $args->[1]->require_real('min', $col);
+            return Calcus::Complex->real($a < $b ? $a : $b);
+        },
+    },
+    max => {
+        arity => 2,
+        fn    => sub ($args, $opts, $col) {
+            my $a = $args->[0]->require_real('max', $col);
+            my $b = $args->[1]->require_real('max', $col);
+            return Calcus::Complex->real($a > $b ? $a : $b);
+        },
+    },
+    pow => {
+        arity => 2,
+        fn    => sub ($args, $opts, $col) { return $args->[0]->c_pow($args->[1], $col); },
+    },
+);
+
+sub eval_ast ($node, $opts = {}) {
+    my $kind = $node->{kind};
+    if ($kind eq 'number') {
+        return Calcus::Complex->real($node->{value});
+    }
+    if ($kind eq 'imag') {
+        return Calcus::Complex->imag($node->{value});
+    }
+    if ($kind eq 'ident') {
+        my $name = $node->{name};
+        return $CONSTANTS{$name} if exists $CONSTANTS{$name};
+        die Calcus::Error->new("unknown identifier '$name'", $node->{col});
+    }
+    if ($kind eq 'unary') {
+        my $v = eval_ast($node->{operand}, $opts);
+        return $node->{op} eq '-' ? $v->neg() : $v;
+    }
+    if ($kind eq 'binary') {
+        my $l = eval_ast($node->{left}, $opts);
+        my $r = eval_ast($node->{right}, $opts);
+        my $op = $node->{op};
+        return $l->add($r, $node->{col}) if $op eq '+';
+        return $l->sub($r, $node->{col}) if $op eq '-';
+        return $l->mul($r, $node->{col}) if $op eq '*';
+        return $l->div($r, $node->{col}) if $op eq '/';
+        if ($op eq '%') {
+            my $a = $l->require_real('%', $node->{col});
+            my $b = $r->require_real('%', $node->{col});
+            die Calcus::Error->new('modulo by zero', $node->{col}) if $b == 0.0;
+            return Calcus::Complex->real(require_finite(POSIX::fmod($a, $b), $node->{col}));
+        }
+        return $l->c_pow($r, $node->{col}) if $op eq '^';
+        die Calcus::Error->new("unsupported operator '$op'", $node->{col});
+    }
+    if ($kind eq 'call') {
+        my $name = $node->{name};
+        my $entry = $BUILTINS{$name};
+        die Calcus::Error->new("unknown function '$name'", $node->{col}) unless $entry;
+        my $got = scalar $node->{args}->@*;
+        my $want = $entry->{arity};
+        if ($got != $want) {
+            my $noun = $want == 1 ? 'argument' : 'arguments';
+            die Calcus::Error->new("function '$name' expects $want $noun, got $got", $node->{col});
+        }
+        my @vals = map { eval_ast($_, $opts) } $node->{args}->@*;
+        my $res = $entry->{fn}->(\@vals, $opts, $node->{col});
+        require_finite($res->re(), $node->{col});
+        require_finite($res->im(), $node->{col});
+        return $res;
+    }
+    die Calcus::Error->new("invalid AST node '$kind'", $node->{col});
+}
+
+sub eval_expression ($source, $opts = {}) {
+    my $ast = parse_expression($source);
+    my $res = eval_ast($ast, $opts);
+    require_finite($res->re());
+    require_finite($res->im());
+    return $res;
+}
+
+1;
```

</details>

<details open>
<summary><b>perl/lib/Calcus/Format.pm</b> <code>(added, +2.6kB: -0 +92)</code></summary>

```diff
@@ -1,0 +1,92 @@
+package Calcus::Format;
+use v5.40;
+use Exporter 'import';
+use Calcus::Error qw(DEFAULT_PRECISION ZERO_SNAP snap_zero);
+
+=head1 NAME
+
+Calcus::Format - Canonical real, complex, and RFC-8259 JSON formatters
+
+=head1 DESCRIPTION
+
+Formats snapped real and complex results per C<SPEC.md> section 2, including
+single-line RFC-8259 JSON serialization without external dependencies.
+
+=cut
+
+our @EXPORT_OK = qw(format_real format_complex format_json);
+
+sub format_real ($raw, $precision = DEFAULT_PRECISION) {
+    my $x = snap_zero($raw);
+    return '0' if $x == 0.0;
+
+    my $ax = abs($x);
+    if ($ax >= 1e-6 && $ax < 1e12) {
+        my $s = sprintf("%.${precision}f", $x);
+        if (index($s, '.') >= 0) {
+            $s =~ s/0+$//;
+            $s =~ s/\.$//;
+        }
+        return '0' if $s eq '-0';
+        return $s;
+    }
+
+    my $s = sprintf("%.${precision}e", $x);
+    my ($mantissa, $exp) = split(/e/i, $s, 2);
+    if (index($mantissa, '.') >= 0) {
+        $mantissa =~ s/0+$//;
+        $mantissa =~ s/\.$//;
+    }
+    my $sign = substr($exp, 0, 1) eq '-' ? '-' : '';
+    my $digits = substr($exp, 1);
+    $digits =~ s/^0+//;
+    $digits = '0' if $digits eq '';
+    return "${mantissa}e${sign}${digits}";
+}
+
+sub format_complex ($z, $precision = DEFAULT_PRECISION) {
+    my $re = snap_zero($z->re());
+    my $im = snap_zero($z->im());
+    return format_real($re, $precision) if $im == 0.0;
+
+    if ($re == 0.0) {
+        return 'i'  if abs($im - 1.0) < ZERO_SNAP;
+        return '-i' if abs($im + 1.0) < ZERO_SNAP;
+        return format_real($im, $precision) . 'i';
+    }
+
+    my $sign = $im > 0.0 ? '+' : '-';
+    my $aim = abs($im);
+    my $mag = abs($aim - 1.0) < ZERO_SNAP ? 'i' : format_real($aim, $precision) . 'i';
+    return format_real($re, $precision) . " $sign $mag";
+}
+
+sub _json_escape ($s) {
+    my $out = '';
+    for my $ch (split //, $s) {
+        my $ord = ord($ch);
+        if    ($ch eq '\\') { $out .= '\\\\'; }
+        elsif ($ch eq '"')  { $out .= '\\"'; }
+        elsif ($ch eq "\n") { $out .= '\\n'; }
+        elsif ($ch eq "\r") { $out .= '\\r'; }
+        elsif ($ch eq "\t") { $out .= '\\t'; }
+        elsif ($ord < 0x20) { $out .= sprintf('\\u%04x', $ord); }
+        else                { $out .= $ch; }
+    }
+    return $out;
+}
+
+sub format_json ($expr, $z, $precision = DEFAULT_PRECISION) {
+    my $re_str = format_real($z->re(), $precision);
+    my $im_str = format_real($z->im(), $precision);
+    my $formatted = format_complex($z, $precision);
+    return sprintf(
+        '{"expr":"%s","real":%s,"imag":%s,"formatted":"%s"}',
+        _json_escape($expr),
+        $re_str,
+        $im_str,
+        _json_escape($formatted),
+    );
+}
+
+1;
```

</details>

<details open>
<summary><b>perl/lib/Calcus/Lexer.pm</b> <code>(added, +2.6kB: -0 +108)</code></summary>

```diff
@@ -1,0 +1,108 @@
+package Calcus::Lexer;
+use v5.40;
+use Exporter 'import';
+use Calcus::Error qw(byte_column is_finite);
+
+=head1 NAME
+
+Calcus::Lexer - Sticky-regex tokenizer for calcus expressions
+
+=head1 DESCRIPTION
+
+Tokenizes numeric literals, imaginary literals (C<3i>), identifiers, operators,
+and grouping delimiters while recording 1-based UTF-8 byte columns.
+
+=cut
+
+our @EXPORT_OK = qw(
+    TOK_NUMBER
+    TOK_IMAG
+    TOK_IDENT
+    TOK_PLUS
+    TOK_MINUS
+    TOK_STAR
+    TOK_SLASH
+    TOK_MOD
+    TOK_CARET
+    TOK_COMMA
+    TOK_LPAREN
+    TOK_RPAREN
+    TOK_EOF
+    tokenize
+);
+
+use constant {
+    TOK_NUMBER => 'number',
+    TOK_IMAG   => 'imag',
+    TOK_IDENT  => 'ident',
+    TOK_PLUS   => 'plus',
+    TOK_MINUS  => 'minus',
+    TOK_STAR   => 'star',
+    TOK_SLASH  => 'slash',
+    TOK_MOD    => 'mod',
+    TOK_CARET  => 'caret',
+    TOK_COMMA  => 'comma',
+    TOK_LPAREN => 'lparen',
+    TOK_RPAREN => 'rparen',
+    TOK_EOF    => 'eof',
+};
+
+my %SINGLE_CHAR = (
+    '+' => TOK_PLUS,
+    '-' => TOK_MINUS,
+    '*' => TOK_STAR,
+    '/' => TOK_SLASH,
+    '%' => TOK_MOD,
+    '^' => TOK_CARET,
+    ',' => TOK_COMMA,
+    '(' => TOK_LPAREN,
+    ')' => TOK_RPAREN,
+);
+
+sub tokenize ($source) {
+    my @tokens;
+    pos($source) = 0;
+    my $len = length($source);
+
+    while (pos($source) < $len) {
+        if ($source =~ /\G[ \t\n\r]+/gc) {
+            next;
+        }
+        my $start = pos($source);
+        my $col = byte_column($source, $start);
+        if ($source =~ /\G((?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?)(i(?![A-Za-z0-9_]))?/gc) {
+            my ($lexeme, $imag_suffix) = ($1, $2);
+            my $val = 0.0 + $lexeme;
+            die Calcus::Error->new('number literal out of range', $col) unless is_finite($val);
+            my $kind = defined($imag_suffix) ? TOK_IMAG : TOK_NUMBER;
+            push @tokens, {
+                kind  => $kind,
+                text  => defined($imag_suffix) ? "${lexeme}i" : $lexeme,
+                value => $val,
+                col   => $col,
+            };
+            next;
+        }
+        if ($source =~ /\G([A-Za-z_][A-Za-z0-9_]*)/gc) {
+            push @tokens, { kind => TOK_IDENT, text => $1, value => 0.0, col => $col };
+            next;
+        }
+        my $ch = substr($source, $start, 1);
+        if (exists $SINGLE_CHAR{$ch}) {
+            pos($source) = $start + 1;
+            push @tokens, { kind => $SINGLE_CHAR{$ch}, text => $ch, value => 0.0, col => $col };
+            next;
+        }
+        die Calcus::Error->new("unexpected character '$ch'", $col);
+    }
+
+    push @tokens, {
+        kind  => TOK_EOF,
+        text  => '',
+        value => 0.0,
+        col   => byte_column($source, $len),
+    };
+    return \@tokens;
+}
+
+1;
```

</details>

<details open>
<summary><b>perl/lib/Calcus/Parser.pm</b> <code>(added, +5kB: -0 +177)</code></summary>

```diff
@@ -1,0 +1,177 @@
+package Calcus::Parser;
+use v5.40;
+use Exporter 'import';
+use Calcus::Error;
+use Calcus::Lexer qw(
+    TOK_NUMBER
+    TOK_IMAG
+    TOK_IDENT
+    TOK_PLUS
+    TOK_MINUS
+    TOK_STAR
+    TOK_SLASH
+    TOK_MOD
+    TOK_CARET
+    TOK_COMMA
+    TOK_LPAREN
+    TOK_RPAREN
+    TOK_EOF
+    tokenize
+);
+
+=head1 NAME
+
+Calcus::Parser - Recursive-descent AST parser for calcus
+
+=head1 DESCRIPTION
+
+Builds an explicit AST respecting operator precedence and associativity
+(binary C<+>/C<-> < C<*>/C</>/C<%> < unary C<+>/C<-> < right-associative C<^>
+< primary).
+
+=cut
+
+our @EXPORT_OK = qw(
+    ast_number
+    ast_imag
+    ast_ident
+    ast_unary
+    ast_binary
+    ast_call
+    parse_expression
+);
+
+sub ast_number ($value, $col)       { return { kind => 'number', value => $value, col => $col }; }
+sub ast_imag ($value, $col)         { return { kind => 'imag', value => $value, col => $col }; }
+sub ast_ident ($name, $col)         { return { kind => 'ident', name => $name, col => $col }; }
+sub ast_unary ($op, $operand, $col) { return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
+sub ast_binary ($op, $l, $r, $col)  { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
+sub ast_call ($name, $args, $col)   { return { kind => 'call', name => $name, args => $args, col => $col }; }
+
+sub new ($class, $tokens) {
+    return bless { tokens => $tokens, pos => 0 }, $class;
+}
+
+sub peek ($self) {
+    return $self->{tokens}[$self->{pos}];
+}
+
+sub advance ($self) {
+    my $tok = $self->{tokens}[$self->{pos}];
+    $self->{pos}++ if $self->{pos} < $self->{tokens}->@* - 1;
+    return $tok;
+}
+
+sub parse_expr ($self) {
+    my $left = $self->parse_term();
+    while (true) {
+        my $tok = $self->peek();
+        if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
+            $self->advance();
+            my $right = $self->parse_term();
+            $left = ast_binary($tok->{text}, $left, $right, $tok->{col});
+        } else {
+            last;
+        }
+    }
+    return $left;
+}
+
+sub parse_term ($self) {
+    my $left = $self->parse_unary();
+    while (true) {
+        my $tok = $self->peek();
+        if ($tok->{kind} eq TOK_STAR || $tok->{kind} eq TOK_SLASH || $tok->{kind} eq TOK_MOD) {
+            $self->advance();
+            my $right = $self->parse_unary();
+            $left = ast_binary($tok->{text}, $left, $right, $tok->{col});
+        } else {
+            last;
+        }
+    }
+    return $left;
+}
+
+sub parse_unary ($self) {
+    my $tok = $self->peek();
+    if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
+        $self->advance();
+        my $operand = $self->parse_unary();
+        return ast_unary($tok->{text}, $operand, $tok->{col});
+    }
+    return $self->parse_power();
+}
+
+sub parse_power ($self) {
+    my $base = $self->parse_primary();
+    my $tok = $self->peek();
+    if ($tok->{kind} eq TOK_CARET) {
+        $self->advance();
+        my $exp = $self->parse_unary();
+        return ast_binary('^', $base, $exp, $tok->{col});
+    }
+    return $base;
+}
+
+sub parse_primary ($self) {
+    my $tok = $self->peek();
+    if ($tok->{kind} eq TOK_NUMBER) {
+        $self->advance();
+        return ast_number($tok->{value}, $tok->{col});
+    }
+    if ($tok->{kind} eq TOK_IMAG) {
+        $self->advance();
+        return ast_imag($tok->{value}, $tok->{col});
+    }
+    if ($tok->{kind} eq TOK_IDENT) {
+        $self->advance();
+        if ($self->peek()->{kind} eq TOK_LPAREN) {
+            $self->advance();
+            my @args;
+            if ($self->peek()->{kind} ne TOK_RPAREN) {
+                push @args, $self->parse_expr();
+                while ($self->peek()->{kind} eq TOK_COMMA) {
+                    $self->advance();
+                    push @args, $self->parse_expr();
+                }
+            }
+            my $close = $self->peek();
+            if ($close->{kind} ne TOK_RPAREN) {
+                die Calcus::Error->new("expected ')'", $close->{col});
+            }
+            $self->advance();
+            return ast_call($tok->{text}, \@args, $tok->{col});
+        }
+        return ast_ident($tok->{text}, $tok->{col});
+    }
+    if ($tok->{kind} eq TOK_LPAREN) {
+        $self->advance();
+        if ($self->peek()->{kind} eq TOK_RPAREN) {
+            die Calcus::Error->new('empty parentheses', $tok->{col});
+        }
+        my $node = $self->parse_expr();
+        my $close = $self->peek();
+        if ($close->{kind} ne TOK_RPAREN) {
+            die Calcus::Error->new("expected ')'", $close->{col});
+        }
+        $self->advance();
+        return $node;
+    }
+    if ($tok->{kind} eq TOK_EOF) {
+        die Calcus::Error->new('expected expression', $tok->{col});
+    }
+    die Calcus::Error->new("unexpected token '$tok->{text}'", $tok->{col});
+}
+
+sub parse_expression ($source) {
+    my $tokens = tokenize($source);
+    my $parser = Calcus::Parser->new($tokens);
+    my $ast    = $parser->parse_expr();
+    my $end    = $parser->peek();
+    if ($end->{kind} ne TOK_EOF) {
+        die Calcus::Error->new("unexpected token '$end->{text}'", $end->{col});
+    }
+    return $ast;
+}
+
+1;
```

</details>
