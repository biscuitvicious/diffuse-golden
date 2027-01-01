### Diff Summary

**4 files changed**: **-59** deletions, **+241** additions

| File | Status | -Dels | +Adds |
|---|---|---|---|
| `perl/Makefile` | `306B` | -1 | +1 |
| `perl/README.md` | `0.5kB −5B` | -4 | +4 |
| `perl/calcus.pl` | `14kB +6kB` | -43 | +206 |
| `perl/t/calcus.t` | `3.8kB +1.2kB` | -11 | +30 |

<details open>
<summary><b>perl/Makefile</b> <code>(306B: -1 +1)</code></summary>

```diff
@@ -13,9 +13,9 @@
 unit:
 	$(PERL) t/calcus.t
 
 acceptance:
-	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)
+	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)
 
 test: lint unit acceptance
 
 clean:
```

</details>

<details open>
<summary><b>perl/README.md</b> <code>(0.5kB −5B: -4 +4)</code></summary>

```diff
@@ -3,17 +3,17 @@
 Standard-library-only Perl 5.40 implementation of `calcus` following `../SPEC.md`.
 
 ## Files
 
-- `calcus.pl` — Single-file Stage 2 implementation.
+- `calcus.pl` — Single-file Stage 3 implementation.
 - `t/calcus.t` — Zero-dependency TAP-compliant unit tests.
 - `Makefile` — Verification targets (`lint`, `unit`, `acceptance`, `test`).
 
 ## Current stage
 
-Stage 2 — `*`, `/`, `%` (`POSIX::fmod`), parenthesized grouping, recursive-descent
-precedence layers (`Calcus::Parser`), and 1-based byte-column span diagnostics
-(`Calcus::Error`).
+Stage 3 — explicit AST (`Calcus::AST`), right-associative `^`, constants
+(`pi`, `e`, `tau`), and real-valued built-in function dispatch table with arity
+and domain validation.
 
 ## Running tests
 
 ```sh
```

</details>

<details open>
<summary><b>perl/calcus.pl</b> <code>(14kB +6kB: -43 +206)</code></summary>

```diff
@@ -1,17 +1,18 @@
 #!/usr/bin/env perl
 use v5.40;
-use POSIX qw(fmod);
+use POSIX qw(ceil floor fmod log10);
 
 =head1 NAME
 
-calcus - command-line arithmetic expression calculator (Stage 2)
+calcus - command-line arithmetic expression calculator (Stage 3)
 
 =head1 DESCRIPTION
 
-Stage 2 implementation adding multiplication, division, floating-point modulo,
-parenthesized grouping, explicit recursive-descent precedence layers, and
-1-based byte-column span diagnostics.
+Stage 3 implementation refactoring evaluation around an explicit AST,
+right-associative exponentiation (with unary below C<^>), mathematical
+constants (C<pi>, C<e>, C<tau>), and real-valued built-in functions dispatched
+via a table with arity and domain validation.
 
 =cut
 
 package Calcus::Error;

@@ -29,17 +30,28 @@
     }
     return "error: $self->{message}";
 }
 
+package Calcus::AST;
+
+sub number ($value, $col)      { return { kind => 'number', value => $value, col => $col }; }
+sub ident ($name, $col)        { return { kind => 'ident', name => $name, col => $col }; }
+sub unary ($op, $operand, $col){ return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
+sub binary ($op, $l, $r, $col) { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
+sub call ($name, $args, $col)  { return { kind => 'call', name => $name, args => $args, col => $col }; }
+
 package Calcus::Parser;
 
 use constant {
     TOK_NUMBER => 'number',
+    TOK_IDENT  => 'ident',
     TOK_PLUS   => 'plus',
     TOK_MINUS  => 'minus',
     TOK_STAR   => 'star',
     TOK_SLASH  => 'slash',
     TOK_MOD    => 'mod',
+    TOK_CARET  => 'caret',
+    TOK_COMMA  => 'comma',
     TOK_LPAREN => 'lparen',
     TOK_RPAREN => 'rparen',
     TOK_EOF    => 'eof',
 };

@@ -58,86 +70,97 @@
     return $tok;
 }
 
 sub parse_expr ($self) {
-    my $acc = Calcus::require_finite($self->parse_term());
+    my $left = $self->parse_term();
     while (true) {
         my $tok = $self->peek();
-        if ($tok->{kind} eq TOK_PLUS) {
+        if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
             $self->advance();
-            my $rhs = $self->parse_term();
-            $acc = Calcus::require_finite($acc + $rhs, $tok->{col});
-        } elsif ($tok->{kind} eq TOK_MINUS) {
-            $self->advance();
-            my $rhs = $self->parse_term();
-            $acc = Calcus::require_finite($acc - $rhs, $tok->{col});
+            my $right = $self->parse_term();
+            $left = Calcus::AST::binary($tok->{text}, $left, $right, $tok->{col});
         } else {
             last;
         }
     }
-    return $acc;
+    return $left;
 }
 
 sub parse_term ($self) {
-    my $acc = Calcus::require_finite($self->parse_unary());
+    my $left = $self->parse_unary();
     while (true) {
         my $tok = $self->peek();
-        if ($tok->{kind} eq TOK_STAR) {
+        if ($tok->{kind} eq TOK_STAR || $tok->{kind} eq TOK_SLASH || $tok->{kind} eq TOK_MOD) {
             $self->advance();
-            my $rhs = $self->parse_unary();
-            $acc = Calcus::require_finite($acc * $rhs, $tok->{col});
-        } elsif ($tok->{kind} eq TOK_SLASH) {
-            $self->advance();
-            my $rhs = $self->parse_unary();
-            if ($rhs == 0.0) {
-                die Calcus::Error->new('division by zero', $tok->{col});
-            }
-            $acc = Calcus::require_finite($acc / $rhs, $tok->{col});
-        } elsif ($tok->{kind} eq TOK_MOD) {
-            $self->advance();
-            my $rhs = $self->parse_unary();
-            if ($rhs == 0.0) {
-                die Calcus::Error->new('modulo by zero', $tok->{col});
-            }
-            $acc = Calcus::require_finite(POSIX::fmod($acc, $rhs), $tok->{col});
+            my $right = $self->parse_unary();
+            $left = Calcus::AST::binary($tok->{text}, $left, $right, $tok->{col});
         } else {
             last;
         }
     }
-    return $acc;
+    return $left;
 }
 
 sub parse_unary ($self) {
     my $tok = $self->peek();
-    if ($tok->{kind} eq TOK_PLUS) {
+    if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
         $self->advance();
-        return $self->parse_unary();
+        my $operand = $self->parse_unary();
+        return Calcus::AST::unary($tok->{text}, $operand, $tok->{col});
     }
-    if ($tok->{kind} eq TOK_MINUS) {
+    return $self->parse_power();
+}
+
+sub parse_power ($self) {
+    my $base = $self->parse_primary();
+    my $tok = $self->peek();
+    if ($tok->{kind} eq TOK_CARET) {
         $self->advance();
-        return -$self->parse_unary();
+        my $exp = $self->parse_unary();
+        return Calcus::AST::binary('^', $base, $exp, $tok->{col});
     }
-    return $self->parse_primary();
+    return $base;
 }
 
 sub parse_primary ($self) {
     my $tok = $self->peek();
     if ($tok->{kind} eq TOK_NUMBER) {
         $self->advance();
-        return $tok->{value};
+        return Calcus::AST::number($tok->{value}, $tok->{col});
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
+            return Calcus::AST::call($tok->{text}, \@args, $tok->{col});
+        }
+        return Calcus::AST::ident($tok->{text}, $tok->{col});
     }
     if ($tok->{kind} eq TOK_LPAREN) {
         $self->advance();
         if ($self->peek()->{kind} eq TOK_RPAREN) {
             die Calcus::Error->new('empty parentheses', $tok->{col});
         }
-        my $val = $self->parse_expr();
+        my $node = $self->parse_expr();
         my $close = $self->peek();
         if ($close->{kind} ne TOK_RPAREN) {
             die Calcus::Error->new("expected ')'", $close->{col});
         }
         $self->advance();
-        return $val;
+        return $node;
     }
     if ($tok->{kind} eq TOK_EOF) {
         die Calcus::Error->new('expected expression', $tok->{col});
     }

@@ -150,20 +173,30 @@
     ZERO_SNAP         => 1e-12,
     DEFAULT_PRECISION => 9,
     POS_INF           => 9**9**9,
     NEG_INF           => -(9**9**9),
+    PI                => 3.14159265358979323846,
+    EULER             => 2.71828182845904523536,
 };
 
 my %SINGLE_CHAR = (
     '+' => Calcus::Parser::TOK_PLUS,
     '-' => Calcus::Parser::TOK_MINUS,
     '*' => Calcus::Parser::TOK_STAR,
     '/' => Calcus::Parser::TOK_SLASH,
     '%' => Calcus::Parser::TOK_MOD,
+    '^' => Calcus::Parser::TOK_CARET,
+    ',' => Calcus::Parser::TOK_COMMA,
     '(' => Calcus::Parser::TOK_LPAREN,
     ')' => Calcus::Parser::TOK_RPAREN,
 );
 
+my %CONSTANTS = (
+    pi  => PI,
+    e   => EULER,
+    tau => 2.0 * PI,
+);
+
 sub is_finite ($x) {
     return $x == $x && $x != POS_INF && $x != NEG_INF;
 }
 

@@ -175,8 +208,84 @@
     die Calcus::Error->new('non-finite result', $col) unless is_finite($x);
     return $x;
 }
 
+sub round_half_away ($x) {
+    return $x >= 0.0 ? POSIX::floor($x + 0.5) : POSIX::ceil($x - 0.5);
+}
+
+sub real_pow ($base, $exp, $col) {
+    if ($base == 0.0 && $exp == 0.0) {
+        return 1.0;
+    }
+    if ($base == 0.0 && $exp < 0.0) {
+        die Calcus::Error->new('zero cannot be raised to a negative power', $col);
+    }
+    if ($base < 0.0 && $exp != POSIX::floor($exp)) {
+        die Calcus::Error->new('negative base raised to non-integer exponent', $col);
+    }
+    return require_finite($base**$exp, $col);
+}
+
+my %BUILTINS = (
+    sqrt => {
+        arity => 1,
+        fn    => sub ($args, $col) {
+            my ($x) = @$args;
+            die Calcus::Error->new('sqrt domain error: negative number', $col) if $x < 0.0;
+            return sqrt($x);
+        },
+    },
+    abs => {
+        arity => 1,
+        fn    => sub ($args, $col) { return abs($args->[0]); },
+    },
+    floor => {
+        arity => 1,
+        fn    => sub ($args, $col) { return POSIX::floor($args->[0]); },
+    },
+    ceil => {
+        arity => 1,
+        fn    => sub ($args, $col) { return POSIX::ceil($args->[0]); },
+    },
+    round => {
+        arity => 1,
+        fn    => sub ($args, $col) { return round_half_away($args->[0]); },
+    },
+    ln => {
+        arity => 1,
+        fn    => sub ($args, $col) {
+            my ($x) = @$args;
+            die Calcus::Error->new('ln domain error: non-positive number', $col) if $x <= 0.0;
+            return log($x);
+        },
+    },
+    log10 => {
+        arity => 1,
+        fn    => sub ($args, $col) {
+            my ($x) = @$args;
+            die Calcus::Error->new('log10 domain error: non-positive number', $col) if $x <= 0.0;
+            return POSIX::log10($x);
+        },
+    },
+    exp => {
+        arity => 1,
+        fn    => sub ($args, $col) { return require_finite(exp($args->[0]), $col); },
+    },
+    min => {
+        arity => 2,
+        fn    => sub ($args, $col) { return $args->[0] < $args->[1] ? $args->[0] : $args->[1]; },
+    },
+    max => {
+        arity => 2,
+        fn    => sub ($args, $col) { return $args->[0] > $args->[1] ? $args->[0] : $args->[1]; },
+    },
+    pow => {
+        arity => 2,
+        fn    => sub ($args, $col) { return real_pow($args->[0], $args->[1], $col); },
+    },
+);
+
 sub byte_column ($source, $char_pos) {
     my $prefix = substr($source, 0, $char_pos);
     utf8::encode($prefix) if utf8::is_utf8($prefix);
     return length($prefix) + 1;

@@ -227,8 +336,12 @@
             die Calcus::Error->new('number literal out of range', $col) unless is_finite($val);
             push @tokens, { kind => Calcus::Parser::TOK_NUMBER, text => $lexeme, value => $val, col => $col };
             next;
         }
+        if ($source =~ /\G([A-Za-z_][A-Za-z0-9_]*)/gc) {
+            push @tokens, { kind => Calcus::Parser::TOK_IDENT, text => $1, value => 0.0, col => $col };
+            next;
+        }
         my $ch = substr($source, $start, 1);
         if (exists $SINGLE_CHAR{$ch}) {
             pos($source) = $start + 1;
             push @tokens, { kind => $SINGLE_CHAR{$ch}, text => $ch, value => 0.0, col => $col };

@@ -245,17 +358,67 @@
     };
     return \@tokens;
 }
 
+sub eval_ast ($node) {
+    my $kind = $node->{kind};
+    if ($kind eq 'number') {
+        return $node->{value};
+    }
+    if ($kind eq 'ident') {
+        my $name = $node->{name};
+        if (exists $CONSTANTS{$name}) {
+            return $CONSTANTS{$name};
+        }
+        die Calcus::Error->new("unknown identifier '$name'", $node->{col});
+    }
+    if ($kind eq 'unary') {
+        my $v = eval_ast($node->{operand});
+        return $node->{op} eq '-' ? -$v : $v;
+    }
+    if ($kind eq 'binary') {
+        my $l = eval_ast($node->{left});
+        my $r = eval_ast($node->{right});
+        my $op = $node->{op};
+        return require_finite($l + $r, $node->{col}) if $op eq '+';
+        return require_finite($l - $r, $node->{col}) if $op eq '-';
+        return require_finite($l * $r, $node->{col}) if $op eq '*';
+        if ($op eq '/') {
+            die Calcus::Error->new('division by zero', $node->{col}) if $r == 0.0;
+            return require_finite($l / $r, $node->{col});
+        }
+        if ($op eq '%') {
+            die Calcus::Error->new('modulo by zero', $node->{col}) if $r == 0.0;
+            return require_finite(POSIX::fmod($l, $r), $node->{col});
+        }
+        return real_pow($l, $r, $node->{col}) if $op eq '^';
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
+        my @vals = map { eval_ast($_) } $node->{args}->@*;
+        return require_finite($entry->{fn}->(\@vals, $node->{col}), $node->{col});
+    }
+    die Calcus::Error->new("invalid AST node '$kind'", $node->{col});
+}
+
 sub eval_expression ($source) {
     my $tokens = tokenize($source);
     my $parser = Calcus::Parser->new($tokens);
-    my $value  = $parser->parse_expr();
+    my $ast    = $parser->parse_expr();
     my $end    = $parser->peek();
     if ($end->{kind} ne Calcus::Parser::TOK_EOF) {
         die Calcus::Error->new("unexpected token '$end->{text}'", $end->{col});
     }
-    return require_finite($value);
+    return require_finite(eval_ast($ast));
 }
 
 sub main (@argv) {
     my @parts;
```

</details>

<details open>
<summary><b>perl/t/calcus.t</b> <code>(3.8kB +1.2kB: -11 +30)</code></summary>

```diff
@@ -33,9 +33,9 @@
         ok(false, "$name (did not die)");
     } catch ($err) {
         my $is_err = ref($err) eq 'Calcus::Error';
         my $msg_ok = $is_err && $err->message() =~ $pattern;
-        my $col_ok = $is_err && ((defined($col) ? (defined($err->col()) && $err->col() == $col) : !defined($err->col())));
+        my $col_ok = $is_err && (defined($col) ? (defined($err->col()) && $err->col() == $col) : !defined($err->col()));
         ok($msg_ok && $col_ok, $name);
         say "#   got: $err" unless $msg_ok && $col_ok;
     }
 }

@@ -46,20 +46,39 @@
 is(Calcus::format_real(1e12), '1e12', 'scientific notation omits + sign');
 is(Calcus::format_real(2.5e-7), '2.5e-7', 'scientific notation strips leading zeros');
 is(Calcus::format_real(3.500, 3), '3.5', 'fixed notation strips trailing zeros');
 
-# Span-bearing errors.
+# Stage 3 AST & domain error coverage.
 throws_calc_error(sub { Calcus::tokenize('1e999') }, qr/out of range/, 1, 'overflow literal column');
-throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'division by zero column');
-throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'modulo by zero column');
-throws_calc_error(sub { Calcus::eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens column');
-throws_calc_error(sub { Calcus::eval_expression('(1 + 2') }, qr/expected '\)'/, 7, 'missing rparen column');
-throws_calc_error(sub { Calcus::eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token column');
-throws_calc_error(sub { Calcus::eval_expression('+') }, qr/expected expression/, 2, 'dangling unary plus column');
-throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII byte column');
+throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'division by zero');
+throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'modulo by zero');
+throws_calc_error(sub { Calcus::eval_expression('0^-1') }, qr/negative power/, 2, 'zero to negative power');
+throws_calc_error(sub { Calcus::eval_expression('(-2)^0.5') }, qr/non-integer exponent/, 5, 'neg base non-int exp');
+throws_calc_error(sub { Calcus::eval_expression('sqrt(-1)') }, qr/negative number/, 1, 'sqrt negative');
+throws_calc_error(sub { Calcus::eval_expression('ln(0)') }, qr/non-positive/, 1, 'ln zero');
+throws_calc_error(sub { Calcus::eval_expression('log10(-2)') }, qr/non-positive/, 1, 'log10 negative');
+throws_calc_error(sub { Calcus::eval_expression('foo') }, qr/unknown identifier/, 1, 'unknown ident');
+throws_calc_error(sub { Calcus::eval_expression('bar(1)') }, qr/unknown function/, 1, 'unknown func');
+throws_calc_error(sub { Calcus::eval_expression('sqrt()') }, qr/expects 1 argument, got 0/, 1, 'arity 1');
+throws_calc_error(sub { Calcus::eval_expression('min(1)') }, qr/expects 2 arguments, got 1/, 1, 'arity 2');
+throws_calc_error(sub { Calcus::eval_expression('min(1, 2') }, qr/expected '\)'/, 9, 'missing call rparen');
+throws_calc_error(sub { Calcus::eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens');
+throws_calc_error(sub { Calcus::eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token');
+throws_calc_error(sub { Calcus::eval_expression('+') }, qr/expected expression/, 2, 'dangling unary');
+throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII byte col');
+throws_calc_error(sub { Calcus::eval_ast({ kind => 'bogus', col => 1 }) }, qr/invalid AST/, 1, 'invalid AST kind');
+throws_calc_error(
+    sub {
+        Calcus::eval_ast(
+            Calcus::AST::binary('&', Calcus::AST::number(1, 1), Calcus::AST::number(2, 3), 2)
+        );
+    },
+    qr/unsupported operator/,
+    2,
+    'unsupported binary operator',
+);
 
 # Non-located error formatting.
-my $unlocated = Calcus::Error->new('non-finite result');
-is($unlocated->format_message(), 'error: non-finite result', 'unlocated error omits [col]');
+is(Calcus::Error->new('non-finite result')->format_message(), 'error: non-finite result', 'unlocated error');
 
 say "1..$count";
 exit($failed == 0 ? 0 : 1);
```

</details>
