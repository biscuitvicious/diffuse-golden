#!/usr/bin/env perl
use v5.40;
use POSIX qw(ceil floor fmod log10);

=head1 NAME

calcus - command-line arithmetic and complex expression calculator (Stage 4)

=head1 DESCRIPTION

Stage 4 implementation promoting the evaluator scalar type to
C<Calcus::Complex>, adding imaginary literals (C<3i>, C<i>), complex extensions
for C<sqrt>, C<abs>, C<exp>, C<ln>, C<log10>, and C<^>, plus C<conj>, C<re>,
C<im>, and C<arg>.

=cut

package Calcus::Error;

sub new ($class, $message, $col = undef) {
    return bless { message => $message, col => $col }, $class;
}

sub message ($self) { return $self->{message}; }
sub col ($self)     { return $self->{col}; }

sub format_message ($self) {
    if (defined $self->{col}) {
        return "error[col $self->{col}]: $self->{message}";
    }
    return "error: $self->{message}";
}

package Calcus::Complex;

sub new ($class, $re, $im = 0.0) {
    my $nr = $re == 0.0 ? 0.0 : $re + 0.0;
    my $ni = $im == 0.0 ? 0.0 : $im + 0.0;
    return bless { re => $nr, im => $ni }, $class;
}

sub real ($class, $x) { return $class->new($x, 0.0); }
sub imag ($class, $y) { return $class->new(0.0, $y); }

sub re ($self) { return $self->{re}; }
sub im ($self) { return $self->{im}; }

sub is_real ($self) {
    return abs($self->{im}) < Calcus::ZERO_SNAP();
}

sub require_real ($self, $context, $col = undef) {
    if (!$self->is_real()) {
        die Calcus::Error->new("$context requires a real value", $col);
    }
    return $self->{re};
}

sub modulus ($self) {
    my $ar = abs($self->{re});
    my $ai = abs($self->{im});
    if ($ar > $ai) {
        return 0.0 if $ar == 0.0;
        my $r = $ai / $ar;
        return $ar * sqrt(1.0 + $r * $r);
    }
    return 0.0 if $ai == 0.0;
    my $r = $ar / $ai;
    return $ai * sqrt(1.0 + $r * $r);
}

sub arg ($self) {
    return atan2($self->{im}, $self->{re});
}

sub conj ($self) {
    return Calcus::Complex->new($self->{re}, -$self->{im});
}

sub neg ($self) {
    return Calcus::Complex->new(-$self->{re}, -$self->{im});
}

sub add ($self, $rhs, $col = undef) {
    return Calcus::require_complex_finite(
        Calcus::Complex->new($self->{re} + $rhs->{re}, $self->{im} + $rhs->{im}),
        $col,
    );
}

sub sub ($self, $rhs, $col = undef) {
    return Calcus::require_complex_finite(
        Calcus::Complex->new($self->{re} - $rhs->{re}, $self->{im} - $rhs->{im}),
        $col,
    );
}

sub mul ($self, $rhs, $col = undef) {
    my $re = $self->{re} * $rhs->{re} - $self->{im} * $rhs->{im};
    my $im = $self->{re} * $rhs->{im} + $self->{im} * $rhs->{re};
    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
}

sub div ($self, $rhs, $col = undef) {
    if ($rhs->{re} == 0.0 && $rhs->{im} == 0.0) {
        die Calcus::Error->new('division by zero', $col);
    }
    # Smith's scaled division avoids intermediate overflow/underflow.
    my ($a, $b, $c, $d) = ($self->{re}, $self->{im}, $rhs->{re}, $rhs->{im});
    my ($re, $im);
    if (abs($c) >= abs($d)) {
        my $r = $d / $c;
        my $denom = $c + $d * $r;
        $re = ($a + $b * $r) / $denom;
        $im = ($b - $a * $r) / $denom;
    } else {
        my $r = $c / $d;
        my $denom = $d + $c * $r;
        $re = ($a * $r + $b) / $denom;
        $im = ($b * $r - $a) / $denom;
    }
    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
}

sub c_sqrt ($self, $col = undef) {
    my ($x, $y) = ($self->{re}, $self->{im});
    if ($x == 0.0 && $y == 0.0) {
        return Calcus::Complex->real(0.0);
    }
    my $m = $self->modulus();
    my $re = sqrt(0.5 * ($m + $x));
    my $im_mag = sqrt(0.5 * ($m - $x));
    my $im = $y < 0.0 ? -$im_mag : $im_mag;
    return Calcus::require_complex_finite(Calcus::Complex->new($re, $im), $col);
}

sub c_exp ($self, $col = undef) {
    my $ea = exp($self->{re});
    return Calcus::require_complex_finite(
        Calcus::Complex->new($ea * cos($self->{im}), $ea * sin($self->{im})),
        $col,
    );
}

sub c_ln ($self, $col = undef) {
    my $m = $self->modulus();
    if ($m == 0.0) {
        die Calcus::Error->new('ln domain error: zero', $col);
    }
    return Calcus::require_complex_finite(Calcus::Complex->new(log($m), $self->arg()), $col);
}

sub c_log10 ($self, $col = undef) {
    my $m = $self->modulus();
    if ($m == 0.0) {
        die Calcus::Error->new('log10 domain error: zero', $col);
    }
    my $ln10 = log(10.0);
    return Calcus::require_complex_finite(
        Calcus::Complex->new(log($m) / $ln10, $self->arg() / $ln10),
        $col,
    );
}

sub c_pow ($self, $exp, $col = undef) {
    if ($self->{re} == 0.0 && $self->{im} == 0.0) {
        if ($exp->{re} == 0.0 && $exp->{im} == 0.0) {
            return Calcus::Complex->real(1.0);
        }
        if ($exp->{re} < 0.0 || abs($exp->{im}) >= Calcus::ZERO_SNAP()) {
            die Calcus::Error->new('zero cannot be raised to this exponent', $col);
        }
        return Calcus::Complex->real(0.0);
    }
    if ($self->is_real() && $exp->is_real()) {
        my ($b, $e) = ($self->{re}, $exp->{re});
        if ($b > 0.0 || $e == POSIX::floor($e)) {
            return Calcus::Complex->real(Calcus::require_finite($b**$e, $col));
        }
    }
    return $self->c_ln($col)->mul($exp, $col)->c_exp($col);
}

package Calcus::AST;

sub number ($value, $col)       { return { kind => 'number', value => $value, col => $col }; }
sub imag ($value, $col)         { return { kind => 'imag', value => $value, col => $col }; }
sub ident ($name, $col)         { return { kind => 'ident', name => $name, col => $col }; }
sub unary ($op, $operand, $col) { return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
sub binary ($op, $l, $r, $col)  { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
sub call ($name, $args, $col)   { return { kind => 'call', name => $name, args => $args, col => $col }; }

package Calcus::Parser;

use constant {
    TOK_NUMBER => 'number',
    TOK_IMAG   => 'imag',
    TOK_IDENT  => 'ident',
    TOK_PLUS   => 'plus',
    TOK_MINUS  => 'minus',
    TOK_STAR   => 'star',
    TOK_SLASH  => 'slash',
    TOK_MOD    => 'mod',
    TOK_CARET  => 'caret',
    TOK_COMMA  => 'comma',
    TOK_LPAREN => 'lparen',
    TOK_RPAREN => 'rparen',
    TOK_EOF    => 'eof',
};

sub new ($class, $tokens) {
    return bless { tokens => $tokens, pos => 0 }, $class;
}

sub peek ($self) {
    return $self->{tokens}[$self->{pos}];
}

sub advance ($self) {
    my $tok = $self->{tokens}[$self->{pos}];
    $self->{pos}++ if $self->{pos} < $self->{tokens}->@* - 1;
    return $tok;
}

sub parse_expr ($self) {
    my $left = $self->parse_term();
    while (true) {
        my $tok = $self->peek();
        if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
            $self->advance();
            my $right = $self->parse_term();
            $left = Calcus::AST::binary($tok->{text}, $left, $right, $tok->{col});
        } else {
            last;
        }
    }
    return $left;
}

sub parse_term ($self) {
    my $left = $self->parse_unary();
    while (true) {
        my $tok = $self->peek();
        if ($tok->{kind} eq TOK_STAR || $tok->{kind} eq TOK_SLASH || $tok->{kind} eq TOK_MOD) {
            $self->advance();
            my $right = $self->parse_unary();
            $left = Calcus::AST::binary($tok->{text}, $left, $right, $tok->{col});
        } else {
            last;
        }
    }
    return $left;
}

sub parse_unary ($self) {
    my $tok = $self->peek();
    if ($tok->{kind} eq TOK_PLUS || $tok->{kind} eq TOK_MINUS) {
        $self->advance();
        my $operand = $self->parse_unary();
        return Calcus::AST::unary($tok->{text}, $operand, $tok->{col});
    }
    return $self->parse_power();
}

sub parse_power ($self) {
    my $base = $self->parse_primary();
    my $tok = $self->peek();
    if ($tok->{kind} eq TOK_CARET) {
        $self->advance();
        my $exp = $self->parse_unary();
        return Calcus::AST::binary('^', $base, $exp, $tok->{col});
    }
    return $base;
}

sub parse_primary ($self) {
    my $tok = $self->peek();
    if ($tok->{kind} eq TOK_NUMBER) {
        $self->advance();
        return Calcus::AST::number($tok->{value}, $tok->{col});
    }
    if ($tok->{kind} eq TOK_IMAG) {
        $self->advance();
        return Calcus::AST::imag($tok->{value}, $tok->{col});
    }
    if ($tok->{kind} eq TOK_IDENT) {
        $self->advance();
        if ($self->peek()->{kind} eq TOK_LPAREN) {
            $self->advance();
            my @args;
            if ($self->peek()->{kind} ne TOK_RPAREN) {
                push @args, $self->parse_expr();
                while ($self->peek()->{kind} eq TOK_COMMA) {
                    $self->advance();
                    push @args, $self->parse_expr();
                }
            }
            my $close = $self->peek();
            if ($close->{kind} ne TOK_RPAREN) {
                die Calcus::Error->new("expected ')'", $close->{col});
            }
            $self->advance();
            return Calcus::AST::call($tok->{text}, \@args, $tok->{col});
        }
        return Calcus::AST::ident($tok->{text}, $tok->{col});
    }
    if ($tok->{kind} eq TOK_LPAREN) {
        $self->advance();
        if ($self->peek()->{kind} eq TOK_RPAREN) {
            die Calcus::Error->new('empty parentheses', $tok->{col});
        }
        my $node = $self->parse_expr();
        my $close = $self->peek();
        if ($close->{kind} ne TOK_RPAREN) {
            die Calcus::Error->new("expected ')'", $close->{col});
        }
        $self->advance();
        return $node;
    }
    if ($tok->{kind} eq TOK_EOF) {
        die Calcus::Error->new('expected expression', $tok->{col});
    }
    die Calcus::Error->new("unexpected token '$tok->{text}'", $tok->{col});
}

package Calcus;

use constant {
    ZERO_SNAP         => 1e-12,
    DEFAULT_PRECISION => 9,
    POS_INF           => 9**9**9,
    NEG_INF           => -(9**9**9),
    PI                => 3.14159265358979323846,
    EULER             => 2.71828182845904523536,
};

my %SINGLE_CHAR = (
    '+' => Calcus::Parser::TOK_PLUS,
    '-' => Calcus::Parser::TOK_MINUS,
    '*' => Calcus::Parser::TOK_STAR,
    '/' => Calcus::Parser::TOK_SLASH,
    '%' => Calcus::Parser::TOK_MOD,
    '^' => Calcus::Parser::TOK_CARET,
    ',' => Calcus::Parser::TOK_COMMA,
    '(' => Calcus::Parser::TOK_LPAREN,
    ')' => Calcus::Parser::TOK_RPAREN,
);

my %CONSTANTS = (
    pi  => Calcus::Complex->real(PI),
    e   => Calcus::Complex->real(EULER),
    tau => Calcus::Complex->real(2.0 * PI),
    i   => Calcus::Complex->imag(1.0),
);

sub is_finite ($x) {
    return $x == $x && $x != POS_INF && $x != NEG_INF;
}

sub snap_zero ($x) {
    return abs($x) < ZERO_SNAP ? 0.0 : $x + 0.0;
}

sub require_finite ($x, $col = undef) {
    die Calcus::Error->new('non-finite result', $col) unless is_finite($x);
    return $x;
}

sub require_complex_finite ($z, $col = undef) {
    require_finite($z->re(), $col);
    require_finite($z->im(), $col);
    return $z;
}

sub round_half_away ($x) {
    return $x >= 0.0 ? POSIX::floor($x + 0.5) : POSIX::ceil($x - 0.5);
}

my %BUILTINS = (
    sqrt => {
        arity => 1,
        fn    => sub ($args, $col) { return $args->[0]->c_sqrt($col); },
    },
    abs => {
        arity => 1,
        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->modulus()); },
    },
    floor => {
        arity => 1,
        fn    => sub ($args, $col) {
            return Calcus::Complex->real(POSIX::floor($args->[0]->require_real('floor', $col)));
        },
    },
    ceil => {
        arity => 1,
        fn    => sub ($args, $col) {
            return Calcus::Complex->real(POSIX::ceil($args->[0]->require_real('ceil', $col)));
        },
    },
    round => {
        arity => 1,
        fn    => sub ($args, $col) {
            return Calcus::Complex->real(round_half_away($args->[0]->require_real('round', $col)));
        },
    },
    ln => {
        arity => 1,
        fn    => sub ($args, $col) { return $args->[0]->c_ln($col); },
    },
    log10 => {
        arity => 1,
        fn    => sub ($args, $col) { return $args->[0]->c_log10($col); },
    },
    exp => {
        arity => 1,
        fn    => sub ($args, $col) { return $args->[0]->c_exp($col); },
    },
    conj => {
        arity => 1,
        fn    => sub ($args, $col) { return $args->[0]->conj(); },
    },
    re => {
        arity => 1,
        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->re()); },
    },
    im => {
        arity => 1,
        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->im()); },
    },
    arg => {
        arity => 1,
        fn    => sub ($args, $col) { return Calcus::Complex->real($args->[0]->arg()); },
    },
    min => {
        arity => 2,
        fn    => sub ($args, $col) {
            my $a = $args->[0]->require_real('min', $col);
            my $b = $args->[1]->require_real('min', $col);
            return Calcus::Complex->real($a < $b ? $a : $b);
        },
    },
    max => {
        arity => 2,
        fn    => sub ($args, $col) {
            my $a = $args->[0]->require_real('max', $col);
            my $b = $args->[1]->require_real('max', $col);
            return Calcus::Complex->real($a > $b ? $a : $b);
        },
    },
    pow => {
        arity => 2,
        fn    => sub ($args, $col) { return $args->[0]->c_pow($args->[1], $col); },
    },
);

sub byte_column ($source, $char_pos) {
    my $prefix = substr($source, 0, $char_pos);
    utf8::encode($prefix) if utf8::is_utf8($prefix);
    return length($prefix) + 1;
}

sub format_real ($raw, $precision = DEFAULT_PRECISION) {
    my $x = snap_zero($raw);
    return '0' if $x == 0.0;

    my $ax = abs($x);
    if ($ax >= 1e-6 && $ax < 1e12) {
        my $s = sprintf("%.${precision}f", $x);
        if (index($s, '.') >= 0) {
            $s =~ s/0+$//;
            $s =~ s/\.$//;
        }
        return '0' if $s eq '-0';
        return $s;
    }

    my $s = sprintf("%.${precision}e", $x);
    my ($mantissa, $exp) = split(/e/i, $s, 2);
    if (index($mantissa, '.') >= 0) {
        $mantissa =~ s/0+$//;
        $mantissa =~ s/\.$//;
    }
    my $sign = substr($exp, 0, 1) eq '-' ? '-' : '';
    my $digits = substr($exp, 1);
    $digits =~ s/^0+//;
    $digits = '0' if $digits eq '';
    return "${mantissa}e${sign}${digits}";
}

sub format_complex ($z, $precision = DEFAULT_PRECISION) {
    my $re = snap_zero($z->re());
    my $im = snap_zero($z->im());
    return format_real($re, $precision) if $im == 0.0;

    if ($re == 0.0) {
        return 'i'  if abs($im - 1.0) < ZERO_SNAP;
        return '-i' if abs($im + 1.0) < ZERO_SNAP;
        return format_real($im, $precision) . 'i';
    }

    my $sign = $im > 0.0 ? '+' : '-';
    my $aim = abs($im);
    my $mag = abs($aim - 1.0) < ZERO_SNAP ? 'i' : format_real($aim, $precision) . 'i';
    return format_real($re, $precision) . " $sign $mag";
}

sub tokenize ($source) {
    my @tokens;
    pos($source) = 0;
    my $len = length($source);

    while (pos($source) < $len) {
        if ($source =~ /\G[ \t\n\r]+/gc) {
            next;
        }
        my $start = pos($source);
        my $col = byte_column($source, $start);
        if ($source =~ /\G((?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?)(i(?![A-Za-z0-9_]))?/gc) {
            my ($lexeme, $imag_suffix) = ($1, $2);
            my $val = 0.0 + $lexeme;
            die Calcus::Error->new('number literal out of range', $col) unless is_finite($val);
            my $kind = defined($imag_suffix) ? Calcus::Parser::TOK_IMAG : Calcus::Parser::TOK_NUMBER;
            push @tokens, {
                kind  => $kind,
                text  => defined($imag_suffix) ? "${lexeme}i" : $lexeme,
                value => $val,
                col   => $col,
            };
            next;
        }
        if ($source =~ /\G([A-Za-z_][A-Za-z0-9_]*)/gc) {
            push @tokens, { kind => Calcus::Parser::TOK_IDENT, text => $1, value => 0.0, col => $col };
            next;
        }
        my $ch = substr($source, $start, 1);
        if (exists $SINGLE_CHAR{$ch}) {
            pos($source) = $start + 1;
            push @tokens, { kind => $SINGLE_CHAR{$ch}, text => $ch, value => 0.0, col => $col };
            next;
        }
        die Calcus::Error->new("unexpected character '$ch'", $col);
    }

    push @tokens, {
        kind  => Calcus::Parser::TOK_EOF,
        text  => '',
        value => 0.0,
        col   => byte_column($source, $len),
    };
    return \@tokens;
}

sub eval_ast ($node) {
    my $kind = $node->{kind};
    if ($kind eq 'number') {
        return Calcus::Complex->real($node->{value});
    }
    if ($kind eq 'imag') {
        return Calcus::Complex->imag($node->{value});
    }
    if ($kind eq 'ident') {
        my $name = $node->{name};
        return $CONSTANTS{$name} if exists $CONSTANTS{$name};
        die Calcus::Error->new("unknown identifier '$name'", $node->{col});
    }
    if ($kind eq 'unary') {
        my $v = eval_ast($node->{operand});
        return $node->{op} eq '-' ? $v->neg() : $v;
    }
    if ($kind eq 'binary') {
        my $l = eval_ast($node->{left});
        my $r = eval_ast($node->{right});
        my $op = $node->{op};
        return $l->add($r, $node->{col}) if $op eq '+';
        return $l->sub($r, $node->{col}) if $op eq '-';
        return $l->mul($r, $node->{col}) if $op eq '*';
        return $l->div($r, $node->{col}) if $op eq '/';
        if ($op eq '%') {
            my $a = $l->require_real('%', $node->{col});
            my $b = $r->require_real('%', $node->{col});
            die Calcus::Error->new('modulo by zero', $node->{col}) if $b == 0.0;
            return Calcus::Complex->real(require_finite(POSIX::fmod($a, $b), $node->{col}));
        }
        return $l->c_pow($r, $node->{col}) if $op eq '^';
        die Calcus::Error->new("unsupported operator '$op'", $node->{col});
    }
    if ($kind eq 'call') {
        my $name = $node->{name};
        my $entry = $BUILTINS{$name};
        die Calcus::Error->new("unknown function '$name'", $node->{col}) unless $entry;
        my $got = scalar $node->{args}->@*;
        my $want = $entry->{arity};
        if ($got != $want) {
            my $noun = $want == 1 ? 'argument' : 'arguments';
            die Calcus::Error->new("function '$name' expects $want $noun, got $got", $node->{col});
        }
        my @vals = map { eval_ast($_) } $node->{args}->@*;
        return require_complex_finite($entry->{fn}->(\@vals, $node->{col}), $node->{col});
    }
    die Calcus::Error->new("invalid AST node '$kind'", $node->{col});
}

sub eval_expression ($source) {
    my $tokens = tokenize($source);
    my $parser = Calcus::Parser->new($tokens);
    my $ast    = $parser->parse_expr();
    my $end    = $parser->peek();
    if ($end->{kind} ne Calcus::Parser::TOK_EOF) {
        die Calcus::Error->new("unexpected token '$end->{text}'", $end->{col});
    }
    return require_complex_finite(eval_ast($ast));
}

sub main (@argv) {
    my @parts;
    my $after_dd = false;

    for my $arg (@argv) {
        if (!$after_dd && $arg eq '--') {
            $after_dd = true;
            next;
        }
        if (!$after_dd && $arg =~ /^-/ && $arg !~ /^-(?:\d|\.)/) {
            print STDERR "error: unknown option '$arg'\n";
            return 2;
        }
        push @parts, $arg;
    }

    if (!@parts) {
        print STDERR "usage: calcus [--] <EXPR>...\n";
        return 2;
    }

    my $expr = join(' ', @parts);
    try {
        my $value = eval_expression($expr);
        say format_complex($value);
        return 0;
    } catch ($err) {
        if (ref($err) eq 'Calcus::Error') {
            say STDERR $err->format_message();
        } else {
            chomp $err;
            say STDERR "error: $err";
        }
        return 1;
    }
}

exit main(@ARGV) unless caller;

1;
