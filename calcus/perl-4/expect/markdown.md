### Diff Summary

**4 files changed**: **-91** deletions, **+294** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `perl/Makefile` | `306B` | -1 | +1 |
| `perl/README.md` | `0.6kB +24B` | -4 | +4 |
| `perl/calcus.pl` | `19kB +6kB` | -69 | +260 |
| `perl/t/calcus.t` | `4.7kB +0.9kB` | -17 | +29 |

<details open>
<summary><b>perl/Makefile</b> <code>(306B: -1 +1)</code></summary>

```diff
@@ -13,9 +13,9 @@
 unit:
 	$(PERL) t/calcus.t
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>perl/README.md</b> <code>(0.6kB +24B: -4 +4)</code></summary>

```diff
@@ -3,17 +3,17 @@
 Standard-library-only Perl 5.40 implementation of `calcus` following `../SPEC.md`.
 
 ## Files
 
-- `calcus.pl` — Single-file Stage 3 implementation.
+- `calcus.pl` — Single-file Stage 4 implementation.
 - `t/calcus.t` — Zero-dependency TAP-compliant unit tests.
 - `Makefile` — Verification targets (`lint`, `unit`, `acceptance`, `test`).
 
 ## Current stage
 
-Stage 3 — explicit AST (`Calcus::AST`), right-associative `^`, constants
-(`pi`, `e`, `tau`), and real-valued built-in function dispatch table with arity
-and domain validation.
+Stage 4 — `Calcus::Complex` value type with `-0` normalization and Smith's
+scaled division, imaginary literals (`3i`, `i`), complex `sqrt`/`abs`/`exp`/`ln`/
+`log10`/`pow`, and `conj`/`re`/`im`/`arg`.
 
 ## Running tests
 
 ```sh
```

</details>

<details open>
<summary><b>perl/calcus.pl</b> <code>(19kB +6kB: -69 +260)</code></summary>

```diff
@@ -3,16 +3,16 @@
 use POSIX qw(ceil floor fmod log10);
 
 =head1 NAME
 
-calcus - command-line arithmetic expression calculator (Stage 3)
+calcus - command-line arithmetic and complex expression calculator (Stage 4)
 
 =head1 DESCRIPTION
 
-Stage 3 implementation refactoring evaluation around an explicit AST,
-right-associative exponentiation (with unary below C<^>), mathematical
-constants (C<pi>, C<e>, C<tau>), and real-valued built-in functions dispatched
-via a table with arity and domain validation.
+Stage 4 implementation promoting the evaluator scalar type to
+C<Calcus::Complex>, adding imaginary literals (C<3i>, C<i>), complex extensions
+for C<sqrt>, C<abs>, C<exp>, C<ln>, C<log10>, and C<^>, plus C<conj>, C<re>,
+C<im>, and C<arg>.
 
 =cut
 
 package Calcus::Error;

@@ -30,20 +30,172 @@
     }
     return "error: $self->{message}";
 }
 
+package Calcus::Complex;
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
+    return abs($self->{im}) < Calcus::ZERO_SNAP();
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
+    return Calcus::require_complex_finite(
+        Calcus::Complex->new($self->{re} + $rhs->{re}, $self->{im} + $rhs->{im}),
+        $col,
+    );
+}
+
+sub sub ($self, $rhs, $col = undef) {
+    return Calcus::require_complex_finite(
+        Calcus::Complex->new($self->{re} - $rhs->{re}, $self->{im} - $rhs->{im}),
+        $col,
+    );
+}
+
+sub mul ($self, $rhs, $col = undef) {
+    my $re = $self->{re} * $rhs->{re} - $self->{im} * $rhs->{im};
+    my $im = $self->{re} * $rhs->{im} + $self->{im} * $rhs->{re};
+    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
+}
+
+sub div ($self, $rhs, $col = undef) {
+    if ($rhs->{re} == 0.0 && $rhs->{im} == 0.0) {
+        die Calcus::Error->new('division by zero', $col);
+    }
+    # Smith's scaled division avoids intermediate overflow/underflow.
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
+    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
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
+    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
+}
+
+sub c_exp ($self, $col = undef) {
+    my $ea = exp($self->{re});
+    return Calcus::require_complex_finite(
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
+    return Calcus::require_complex_finite(Calcus::Complex->new(log($m), $self->arg()), $col);
+}
+
+sub c_log10 ($self, $col = undef) {
+    my $m = $self->modulus();
+    if ($m == 0.0) {
+        die Calcus::Error->new('log10 domain error: zero', $col);
+    }
+    my $ln10 = log(10.0);
+    return Calcus::require_complex_finite(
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
+        if ($exp->{re} < 0.0 || abs($exp->{im}) >= Calcus::ZERO_SNAP()) {
+            die Calcus::Error->new('zero cannot be raised to this exponent', $col);
+        }
+        return Calcus::Complex->real(0.0);
+    }
+    if ($self->is_real() && $exp->is_real()) {
+        my ($b, $e) = ($self->{re}, $exp->{re});
+        if ($b > 0.0 || $e == POSIX::floor($e)) {
+            return Calcus::Complex->real(Calcus::require_finite($b**$e, $col));
+        }
+    }
+    return $self->c_ln($col)->mul($exp, $col)->c_exp($col);
+}
+
 package Calcus::AST;
 
-sub number ($value, $col)      { return { kind => 'number', value => $value, col => $col }; }
-sub ident ($name, $col)        { return { kind => 'ident', name => $name, col => $col }; }
-sub unary ($op, $operand, $col){ return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
-sub binary ($op, $l, $r, $col) { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
-sub call ($name, $args, $col)  { return { kind => 'call', name => $name, args => $args, col => $col }; }
+sub number ($value, $col)       { return { kind => 'number', value => $value, col => $col }; }
+sub imag ($value, $col)         { return { kind => 'imag', value => $value, col => $col }; }
+sub ident ($name, $col)         { return { kind => 'ident', name => $name, col => $col }; }
+sub unary ($op, $operand, $col) { return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
+sub binary ($op, $l, $r, $col)  { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
+sub call ($name, $args, $col)   { return { kind => 'call', name => $name, args => $args, col => $col }; }
 
 package Calcus::Parser;
 
 use constant {
     TOK_NUMBER => 'number',
+    TOK_IMAG   => 'imag',
     TOK_IDENT  => 'ident',
     TOK_PLUS   => 'plus',
     TOK_MINUS  => 'minus',
     TOK_STAR   => 'star',

@@ -126,8 +278,12 @@
     if ($tok->{kind} eq TOK_NUMBER) {
         $self->advance();
         return Calcus::AST::number($tok->{value}, $tok->{col});
     }
+    if ($tok->{kind} eq TOK_IMAG) {
+        $self->advance();
+        return Calcus::AST::imag($tok->{value}, $tok->{col});
+    }
     if ($tok->{kind} eq TOK_IDENT) {
         $self->advance();
         if ($self->peek()->{kind} eq TOK_LPAREN) {
             $self->advance();

@@ -190,11 +346,12 @@
     ')' => Calcus::Parser::TOK_RPAREN,
 );
 
 my %CONSTANTS = (
-    pi  => PI,
-    e   => EULER,
-    tau => 2.0 * PI,
+    pi  => Calcus::Complex->real(PI),
+    e   => Calcus::Complex->real(EULER),
+    tau => Calcus::Complex->real(2.0 * PI),
+    i   => Calcus::Complex->imag(1.0),
 );
 
 sub is_finite ($x) {
     return $x == $x && $x != POS_INF && $x != NEG_INF;

@@ -208,81 +365,92 @@
     die Calcus::Error->new('non-finite result', $col) unless is_finite($x);
     return $x;
 }
 
-sub round_half_away ($x) {
-    return $x >= 0.0 ? POSIX::floor($x + 0.5) : POSIX::ceil($x - 0.5);
+sub require_complex_finite ($z, $col = undef) {
+    require_finite($z->re(), $col);
+    require_finite($z->im(), $col);
+    return $z;
 }
 
-sub real_pow ($base, $exp, $col) {
-    if ($base == 0.0 && $exp == 0.0) {
-        return 1.0;
-    }
-    if ($base == 0.0 && $exp < 0.0) {
-        die Calcus::Error->new('zero cannot be raised to a negative power', $col);
-    }
-    if ($base < 0.0 && $exp != POSIX::floor($exp)) {
-        die Calcus::Error->new('negative base raised to non-integer exponent', $col);
-    }
-    return require_finite($base**$exp, $col);
+sub round_half_away ($x) {
+    return $x >= 0.0 ? POSIX::floor($x + 0.5) : POSIX::ceil($x - 0.5);
 }
 
 my %BUILTINS = (
     sqrt => {
         arity => 1,
-        fn    => sub ($args, $col) {
-            my ($x) = @$args;
-            die Calcus::Error->new('sqrt domain error: negative number', $col) if $x < 0.0;
-            return sqrt($x);
-        },
+        fn    => sub ($args, $col) { return $args->[0]->c_sqrt($col); },
     },
     abs => {
         arity => 1,
-        fn    => sub ($args, $col) { return abs($args->[0]); },
+        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->modulus()); },
     },
     floor => {
         arity => 1,
-        fn    => sub ($args, $col) { return POSIX::floor($args->[0]); },
+        fn    => sub ($args, $col) {
+            return Calcus::Complex->real(POSIX::floor($args->[0]->require_real('floor', $col)));
+        },
     },
     ceil => {
         arity => 1,
-        fn    => sub ($args, $col) { return POSIX::ceil($args->[0]); },
+        fn    => sub ($args, $col) {
+            return Calcus::Complex->real(POSIX::ceil($args->[0]->require_real('ceil', $col)));
+        },
     },
     round => {
         arity => 1,
-        fn    => sub ($args, $col) { return round_half_away($args->[0]); },
+        fn    => sub ($args, $col) {
+            return Calcus::Complex->real(round_half_away($args->[0]->require_real('round', $col)));
+        },
     },
     ln => {
         arity => 1,
-        fn    => sub ($args, $col) {
-            my ($x) = @$args;
-            die Calcus::Error->new('ln domain error: non-positive number', $col) if $x <= 0.0;
-            return log($x);
-        },
+        fn    => sub ($args, $col) { return $args->[0]->c_ln($col); },
     },
     log10 => {
         arity => 1,
-        fn    => sub ($args, $col) {
-            my ($x) = @$args;
-            die Calcus::Error->new('log10 domain error: non-positive number', $col) if $x <= 0.0;
-            return POSIX::log10($x);
-        },
+        fn    => sub ($args, $col) { return $args->[0]->c_log10($col); },
     },
     exp => {
         arity => 1,
-        fn    => sub ($args, $col) { return require_finite(exp($args->[0]), $col); },
+        fn    => sub ($args, $col) { return $args->[0]->c_exp($col); },
+    },
+    conj => {
+        arity => 1,
+        fn    => sub ($args, $col) { return $args->[0]->conj(); },
+    },
+    re => {
+        arity => 1,
+        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->re()); },
+    },
+    im => {
+        arity => 1,
+        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->im()); },
+    },
+    arg => {
+        arity => 1,
+        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->arg()); },
     },
     min => {
         arity => 2,
-        fn    => sub ($args, $col) { return $args->[0] < $args->[1] ? $args->[0] : $args->[1]; },
+        fn    => sub ($args, $col) {
+            my $a = $args->[0]->require_real('min', $col);
+            my $b = $args->[1]->require_real('min', $col);
+            return Calcus::Complex->real($a < $b ? $a : $b);
+        },
     },
     max => {
         arity => 2,
-        fn    => sub ($args, $col) { return $args->[0] > $args->[1] ? $args->[0] : $args->[1]; },
+        fn    => sub ($args, $col) {
+            my $a = $args->[0]->require_real('max', $col);
+            my $b = $args->[1]->require_real('max', $col);
+            return Calcus::Complex->real($a > $b ? $a : $b);
+        },
     },
     pow => {
         arity => 2,
-        fn    => sub ($args, $col) { return real_pow($args->[0], $args->[1], $col); },
+        fn    => sub ($args, $col) { return $args->[0]->c_pow($args->[1], $col); },
     },
 );
 
 sub byte_column ($source, $char_pos) {

@@ -318,8 +486,25 @@
     $digits = '0' if $digits eq '';
     return "${mantissa}e${sign}${digits}";
 }
 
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
 sub tokenize ($source) {
     my @tokens;
     pos($source) = 0;
     my $len = length($source);

@@ -329,13 +514,19 @@
             next;
         }
         my $start = pos($source);
         my $col = byte_column($source, $start);
-        if ($source =~ /\G((?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?)/gc) {
-            my $lexeme = $1;
+        if ($source =~ /\G((?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?)(i(?![A-Za-z0-9_]))?/gc) {
+            my ($lexeme, $imag_suffix) = ($1, $2);
             my $val = 0.0 + $lexeme;
             die Calcus::Error->new('number literal out of range', $col) unless is_finite($val);
-            push @tokens, { kind => Calcus::Parser::TOK_NUMBER, text => $lexeme, value => $val, col => $col };
+            my $kind = defined($imag_suffix) ? Calcus::Parser::TOK_IMAG : Calcus::Parser::TOK_NUMBER;
+            push @tokens, {
+                kind  => $kind,
+                text  => defined($imag_suffix) ? "${lexeme}i" : $lexeme,
+                value => $val,
+                col   => $col,
+            };
             next;
         }
         if ($source =~ /\G([A-Za-z_][A-Za-z0-9_]*)/gc) {
             push @tokens, { kind => Calcus::Parser::TOK_IDENT, text => $1, value => 0.0, col => $col };

@@ -361,37 +552,37 @@
 
 sub eval_ast ($node) {
     my $kind = $node->{kind};
     if ($kind eq 'number') {
-        return $node->{value};
+        return Calcus::Complex->real($node->{value});
+    }
+    if ($kind eq 'imag') {
+        return Calcus::Complex->imag($node->{value});
     }
     if ($kind eq 'ident') {
         my $name = $node->{name};
-        if (exists $CONSTANTS{$name}) {
-            return $CONSTANTS{$name};
-        }
+        return $CONSTANTS{$name} if exists $CONSTANTS{$name};
         die Calcus::Error->new("unknown identifier '$name'", $node->{col});
     }
     if ($kind eq 'unary') {
         my $v = eval_ast($node->{operand});
-        return $node->{op} eq '-' ? -$v : $v;
+        return $node->{op} eq '-' ? $v->neg() : $v;
     }
     if ($kind eq 'binary') {
         my $l = eval_ast($node->{left});
         my $r = eval_ast($node->{right});
         my $op = $node->{op};
-        return require_finite($l + $r, $node->{col}) if $op eq '+';
-        return require_finite($l - $r, $node->{col}) if $op eq '-';
-        return require_finite($l * $r, $node->{col}) if $op eq '*';
-        if ($op eq '/') {
-            die Calcus::Error->new('division by zero', $node->{col}) if $r == 0.0;
-            return require_finite($l / $r, $node->{col});
-        }
+        return $l->add($r, $node->{col}) if $op eq '+';
+        return $l->sub($r, $node->{col}) if $op eq '-';
+        return $l->mul($r, $node->{col}) if $op eq '*';
+        return $l->div($r, $node->{col}) if $op eq '/';
         if ($op eq '%') {
-            die Calcus::Error->new('modulo by zero', $node->{col}) if $r == 0.0;
-            return require_finite(POSIX::fmod($l, $r), $node->{col});
+            my $a = $l->require_real('%', $node->{col});
+            my $b = $r->require_real('%', $node->{col});
+            die Calcus::Error->new('modulo by zero', $node->{col}) if $b == 0.0;
+            return Calcus::Complex->real(require_finite(POSIX::fmod($a, $b), $node->{col}));
         }
-        return real_pow($l, $r, $node->{col}) if $op eq '^';
+        return $l->c_pow($r, $node->{col}) if $op eq '^';
         die Calcus::Error->new("unsupported operator '$op'", $node->{col});
     }
     if ($kind eq 'call') {
         my $name = $node->{name};

@@ -403,9 +594,9 @@
             my $noun = $want == 1 ? 'argument' : 'arguments';
             die Calcus::Error->new("function '$name' expects $want $noun, got $got", $node->{col});
         }
         my @vals = map { eval_ast($_) } $node->{args}->@*;
-        return require_finite($entry->{fn}->(\@vals, $node->{col}), $node->{col});
+        return require_complex_finite($entry->{fn}->(\@vals, $node->{col}), $node->{col});
     }
     die Calcus::Error->new("invalid AST node '$kind'", $node->{col});
 }
 

@@ -416,9 +607,9 @@
     my $end    = $parser->peek();
     if ($end->{kind} ne Calcus::Parser::TOK_EOF) {
         die Calcus::Error->new("unexpected token '$end->{text}'", $end->{col});
     }
-    return require_finite(eval_ast($ast));
+    return require_complex_finite(eval_ast($ast));
 }
 
 sub main (@argv) {
     my @parts;

@@ -443,9 +634,9 @@
 
     my $expr = join(' ', @parts);
     try {
         my $value = eval_expression($expr);
-        say format_real($value);
+        say format_complex($value);
         return 0;
     } catch ($err) {
         if (ref($err) eq 'Calcus::Error') {
             say STDERR $err->format_message();
```

</details>

<details open>
<summary><b>perl/t/calcus.t</b> <code>(4.7kB +0.9kB: -17 +29)</code></summary>

```diff
@@ -39,46 +39,58 @@
         say "#   got: $err" unless $msg_ok && $col_ok;
     }
 }
 
-# Canonical formatting edge cases.
+# Real & complex formatting.
 is(Calcus::format_real(-0.0), '0', 'negative zero formats as 0');
 is(Calcus::format_real(5e-13), '0', 'below ZERO_SNAP snaps to 0');
 is(Calcus::format_real(1e12), '1e12', 'scientific notation omits + sign');
 is(Calcus::format_real(2.5e-7), '2.5e-7', 'scientific notation strips leading zeros');
 is(Calcus::format_real(3.500, 3), '3.5', 'fixed notation strips trailing zeros');
+is(Calcus::format_complex(Calcus::Complex->new(0, 1)), 'i', 'unit imag formats as i');
+is(Calcus::format_complex(Calcus::Complex->new(0, -1)), '-i', 'neg unit imag formats as -i');
+is(Calcus::format_complex(Calcus::Complex->new(2, -1)), '2 - i', '2 - i formats cleanly');
+is(Calcus::format_complex(Calcus::Complex->new(0, 3)), '3i', 'pure imag 3i');
 
-# Stage 3 AST & domain error coverage.
-throws_calc_error(sub { Calcus::tokenize('1e999') }, qr/out of range/, 1, 'overflow literal column');
-throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'division by zero');
-throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'modulo by zero');
-throws_calc_error(sub { Calcus::eval_expression('0^-1') }, qr/negative power/, 2, 'zero to negative power');
-throws_calc_error(sub { Calcus::eval_expression('(-2)^0.5') }, qr/non-integer exponent/, 5, 'neg base non-int exp');
-throws_calc_error(sub { Calcus::eval_expression('sqrt(-1)') }, qr/negative number/, 1, 'sqrt negative');
-throws_calc_error(sub { Calcus::eval_expression('ln(0)') }, qr/non-positive/, 1, 'ln zero');
-throws_calc_error(sub { Calcus::eval_expression('log10(-2)') }, qr/non-positive/, 1, 'log10 negative');
+# Complex edge branches (Smith scaling, -0 normalization on arg).
+my $scaled = Calcus::Complex->new(1, 2)->div(Calcus::Complex->new(1, 3), 1);
+is(Calcus::format_complex($scaled, 4), '0.7 - 0.1i', 'Smith division |d| > |c|');
+is(Calcus::format_real(Calcus::Complex->new(-1, -0.0)->arg(), 4), '3.1416', 'arg(-1) is +pi');
+is(Calcus::Complex->new(0, 0)->modulus(), '0', 'modulus of zero is 0');
+is(Calcus::format_complex(Calcus::Complex->new(0, 0)->c_sqrt()), '0', 'sqrt(0) is 0');
+
+# Error paths.
+throws_calc_error(sub { Calcus::tokenize('1e999') }, qr/out of range/, 1, 'overflow literal');
+throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'div by zero');
+throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'mod by zero');
+throws_calc_error(sub { Calcus::eval_expression('i % 2') }, qr/requires a real value/, 3, 'complex modulo');
+throws_calc_error(sub { Calcus::eval_expression('floor(i)') }, qr/requires a real value/, 1, 'complex floor');
+throws_calc_error(sub { Calcus::eval_expression('min(1, i)') }, qr/requires a real value/, 1, 'complex min');
+throws_calc_error(sub { Calcus::eval_expression('0^-1') }, qr/raised to this exponent/, 2, '0^-1');
+throws_calc_error(sub { Calcus::eval_expression('0^i') }, qr/raised to this exponent/, 2, '0^i');
+throws_calc_error(sub { Calcus::eval_expression('ln(0)') }, qr/ln domain error/, 1, 'ln(0)');
+throws_calc_error(sub { Calcus::eval_expression('log10(0)') }, qr/log10 domain error/, 1, 'log10(0)');
 throws_calc_error(sub { Calcus::eval_expression('foo') }, qr/unknown identifier/, 1, 'unknown ident');
 throws_calc_error(sub { Calcus::eval_expression('bar(1)') }, qr/unknown function/, 1, 'unknown func');
-throws_calc_error(sub { Calcus::eval_expression('sqrt()') }, qr/expects 1 argument, got 0/, 1, 'arity 1');
-throws_calc_error(sub { Calcus::eval_expression('min(1)') }, qr/expects 2 arguments, got 1/, 1, 'arity 2');
-throws_calc_error(sub { Calcus::eval_expression('min(1, 2') }, qr/expected '\)'/, 9, 'missing call rparen');
+throws_calc_error(sub { Calcus::eval_expression('conj()') }, qr/expects 1 argument/, 1, 'arity 1');
+throws_calc_error(sub { Calcus::eval_expression('min(1)') }, qr/expects 2 arguments/, 1, 'arity 2');
+throws_calc_error(sub { Calcus::eval_expression('min(1, 2') }, qr/expected '\)'/, 9, 'missing rparen');
 throws_calc_error(sub { Calcus::eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens');
 throws_calc_error(sub { Calcus::eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token');
 throws_calc_error(sub { Calcus::eval_expression('+') }, qr/expected expression/, 2, 'dangling unary');
-throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII byte col');
-throws_calc_error(sub { Calcus::eval_ast({ kind => 'bogus', col => 1 }) }, qr/invalid AST/, 1, 'invalid AST kind');
+throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII col');
+throws_calc_error(sub { Calcus::eval_ast({ kind => 'bogus', col => 1 }) }, qr/invalid AST/, 1, 'bad AST');
 throws_calc_error(
     sub {
         Calcus::eval_ast(
             Calcus::AST::binary('&', Calcus::AST::number(1, 1), Calcus::AST::number(2, 3), 2)
         );
     },
     qr/unsupported operator/,
     2,
-    'unsupported binary operator',
+    'unsupported operator',
 );
 
-# Non-located error formatting.
 is(Calcus::Error->new('non-finite result')->format_message(), 'error: non-finite result', 'unlocated error');
 
 say "1..$count";
 exit($failed == 0 ? 0 : 1);
```

</details>
