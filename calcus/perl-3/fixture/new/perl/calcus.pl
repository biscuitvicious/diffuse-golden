#!/usr/bin/env perl
use v5.40;
use POSIX qw(ceil floor fmod log10);

=head1 NAME

calcus - command-line arithmetic expression calculator (Stage 3)

=head1 DESCRIPTION

Stage 3 implementation refactoring evaluation around an explicit AST,
right-associative exponentiation (with unary below C<^>), mathematical
constants (C<pi>, C<e>, C<tau>), and real-valued built-in functions dispatched
via a table with arity and domain validation.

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

package Calcus::AST;

sub number ($value, $col)      { return { kind => 'number', value => $value, col => $col }; }
sub ident ($name, $col)        { return { kind => 'ident', name => $name, col => $col }; }
sub unary ($op, $operand, $col){ return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
sub binary ($op, $l, $r, $col) { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
sub call ($name, $args, $col)  { return { kind => 'call', name => $name, args => $args, col => $col }; }

package Calcus::Parser;

use constant {
    TOK_NUMBER => 'number',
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
    pi  => PI,
    e   => EULER,
    tau => 2.0 * PI,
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

sub round_half_away ($x) {
    return $x >= 0.0 ? POSIX::floor($x + 0.5) : POSIX::ceil($x - 0.5);
}

sub real_pow ($base, $exp, $col) {
    if ($base == 0.0 && $exp == 0.0) {
        return 1.0;
    }
    if ($base == 0.0 && $exp < 0.0) {
        die Calcus::Error->new('zero cannot be raised to a negative power', $col);
    }
    if ($base < 0.0 && $exp != POSIX::floor($exp)) {
        die Calcus::Error->new('negative base raised to non-integer exponent', $col);
    }
    return require_finite($base**$exp, $col);
}

my %BUILTINS = (
    sqrt => {
        arity => 1,
        fn    => sub ($args, $col) {
            my ($x) = @$args;
            die Calcus::Error->new('sqrt domain error: negative number', $col) if $x < 0.0;
            return sqrt($x);
        },
    },
    abs => {
        arity => 1,
        fn    => sub ($args, $col) { return abs($args->[0]); },
    },
    floor => {
        arity => 1,
        fn    => sub ($args, $col) { return POSIX::floor($args->[0]); },
    },
    ceil => {
        arity => 1,
        fn    => sub ($args, $col) { return POSIX::ceil($args->[0]); },
    },
    round => {
        arity => 1,
        fn    => sub ($args, $col) { return round_half_away($args->[0]); },
    },
    ln => {
        arity => 1,
        fn    => sub ($args, $col) {
            my ($x) = @$args;
            die Calcus::Error->new('ln domain error: non-positive number', $col) if $x <= 0.0;
            return log($x);
        },
    },
    log10 => {
        arity => 1,
        fn    => sub ($args, $col) {
            my ($x) = @$args;
            die Calcus::Error->new('log10 domain error: non-positive number', $col) if $x <= 0.0;
            return POSIX::log10($x);
        },
    },
    exp => {
        arity => 1,
        fn    => sub ($args, $col) { return require_finite(exp($args->[0]), $col); },
    },
    min => {
        arity => 2,
        fn    => sub ($args, $col) { return $args->[0] < $args->[1] ? $args->[0] : $args->[1]; },
    },
    max => {
        arity => 2,
        fn    => sub ($args, $col) { return $args->[0] > $args->[1] ? $args->[0] : $args->[1]; },
    },
    pow => {
        arity => 2,
        fn    => sub ($args, $col) { return real_pow($args->[0], $args->[1], $col); },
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
        if ($source =~ /\G((?:\d+(?:\.\d*)?|\.\d+)(?:[eE][+-]?\d+)?)/gc) {
            my $lexeme = $1;
            my $val = 0.0 + $lexeme;
            die Calcus::Error->new('number literal out of range', $col) unless is_finite($val);
            push @tokens, { kind => Calcus::Parser::TOK_NUMBER, text => $lexeme, value => $val, col => $col };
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
        return $node->{value};
    }
    if ($kind eq 'ident') {
        my $name = $node->{name};
        if (exists $CONSTANTS{$name}) {
            return $CONSTANTS{$name};
        }
        die Calcus::Error->new("unknown identifier '$name'", $node->{col});
    }
    if ($kind eq 'unary') {
        my $v = eval_ast($node->{operand});
        return $node->{op} eq '-' ? -$v : $v;
    }
    if ($kind eq 'binary') {
        my $l = eval_ast($node->{left});
        my $r = eval_ast($node->{right});
        my $op = $node->{op};
        return require_finite($l + $r, $node->{col}) if $op eq '+';
        return require_finite($l - $r, $node->{col}) if $op eq '-';
        return require_finite($l * $r, $node->{col}) if $op eq '*';
        if ($op eq '/') {
            die Calcus::Error->new('division by zero', $node->{col}) if $r == 0.0;
            return require_finite($l / $r, $node->{col});
        }
        if ($op eq '%') {
            die Calcus::Error->new('modulo by zero', $node->{col}) if $r == 0.0;
            return require_finite(POSIX::fmod($l, $r), $node->{col});
        }
        return real_pow($l, $r, $node->{col}) if $op eq '^';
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
        return require_finite($entry->{fn}->(\@vals, $node->{col}), $node->{col});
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
    return require_finite(eval_ast($ast));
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
        say format_real($value);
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
