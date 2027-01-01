#!/usr/bin/env perl
use v5.40;
use POSIX qw(fmod);

=head1 NAME

calcus - command-line arithmetic expression calculator (Stage 2)

=head1 DESCRIPTION

Stage 2 implementation adding multiplication, division, floating-point modulo,
parenthesized grouping, explicit recursive-descent precedence layers, and
1-based byte-column span diagnostics.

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

package Calcus::Parser;

use constant {
    TOK_NUMBER => 'number',
    TOK_PLUS   => 'plus',
    TOK_MINUS  => 'minus',
    TOK_STAR   => 'star',
    TOK_SLASH  => 'slash',
    TOK_MOD    => 'mod',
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
    my $acc = Calcus::require_finite($self->parse_term());
    while (true) {
        my $tok = $self->peek();
        if ($tok->{kind} eq TOK_PLUS) {
            $self->advance();
            my $rhs = $self->parse_term();
            $acc = Calcus::require_finite($acc + $rhs, $tok->{col});
        } elsif ($tok->{kind} eq TOK_MINUS) {
            $self->advance();
            my $rhs = $self->parse_term();
            $acc = Calcus::require_finite($acc - $rhs, $tok->{col});
        } else {
            last;
        }
    }
    return $acc;
}

sub parse_term ($self) {
    my $acc = Calcus::require_finite($self->parse_unary());
    while (true) {
        my $tok = $self->peek();
        if ($tok->{kind} eq TOK_STAR) {
            $self->advance();
            my $rhs = $self->parse_unary();
            $acc = Calcus::require_finite($acc * $rhs, $tok->{col});
        } elsif ($tok->{kind} eq TOK_SLASH) {
            $self->advance();
            my $rhs = $self->parse_unary();
            if ($rhs == 0.0) {
                die Calcus::Error->new('division by zero', $tok->{col});
            }
            $acc = Calcus::require_finite($acc / $rhs, $tok->{col});
        } elsif ($tok->{kind} eq TOK_MOD) {
            $self->advance();
            my $rhs = $self->parse_unary();
            if ($rhs == 0.0) {
                die Calcus::Error->new('modulo by zero', $tok->{col});
            }
            $acc = Calcus::require_finite(POSIX::fmod($acc, $rhs), $tok->{col});
        } else {
            last;
        }
    }
    return $acc;
}

sub parse_unary ($self) {
    my $tok = $self->peek();
    if ($tok->{kind} eq TOK_PLUS) {
        $self->advance();
        return $self->parse_unary();
    }
    if ($tok->{kind} eq TOK_MINUS) {
        $self->advance();
        return -$self->parse_unary();
    }
    return $self->parse_primary();
}

sub parse_primary ($self) {
    my $tok = $self->peek();
    if ($tok->{kind} eq TOK_NUMBER) {
        $self->advance();
        return $tok->{value};
    }
    if ($tok->{kind} eq TOK_LPAREN) {
        $self->advance();
        if ($self->peek()->{kind} eq TOK_RPAREN) {
            die Calcus::Error->new('empty parentheses', $tok->{col});
        }
        my $val = $self->parse_expr();
        my $close = $self->peek();
        if ($close->{kind} ne TOK_RPAREN) {
            die Calcus::Error->new("expected ')'", $close->{col});
        }
        $self->advance();
        return $val;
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
};

my %SINGLE_CHAR = (
    '+' => Calcus::Parser::TOK_PLUS,
    '-' => Calcus::Parser::TOK_MINUS,
    '*' => Calcus::Parser::TOK_STAR,
    '/' => Calcus::Parser::TOK_SLASH,
    '%' => Calcus::Parser::TOK_MOD,
    '(' => Calcus::Parser::TOK_LPAREN,
    ')' => Calcus::Parser::TOK_RPAREN,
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

sub eval_expression ($source) {
    my $tokens = tokenize($source);
    my $parser = Calcus::Parser->new($tokens);
    my $value  = $parser->parse_expr();
    my $end    = $parser->peek();
    if ($end->{kind} ne Calcus::Parser::TOK_EOF) {
        die Calcus::Error->new("unexpected token '$end->{text}'", $end->{col});
    }
    return require_finite($value);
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
