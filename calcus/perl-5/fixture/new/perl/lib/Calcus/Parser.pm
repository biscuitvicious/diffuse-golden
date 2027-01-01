package Calcus::Parser;
use v5.40;
use Exporter 'import';
use Calcus::Error;
use Calcus::Lexer qw(
    TOK_NUMBER
    TOK_IMAG
    TOK_IDENT
    TOK_PLUS
    TOK_MINUS
    TOK_STAR
    TOK_SLASH
    TOK_MOD
    TOK_CARET
    TOK_COMMA
    TOK_LPAREN
    TOK_RPAREN
    TOK_EOF
    tokenize
);

=head1 NAME

Calcus::Parser - Recursive-descent AST parser for calcus

=head1 DESCRIPTION

Builds an explicit AST respecting operator precedence and associativity
(binary C<+>/C<-> < C<*>/C</>/C<%> < unary C<+>/C<-> < right-associative C<^>
< primary).

=cut

our @EXPORT_OK = qw(
    ast_number
    ast_imag
    ast_ident
    ast_unary
    ast_binary
    ast_call
    parse_expression
);

sub ast_number ($value, $col)       { return { kind => 'number', value => $value, col => $col }; }
sub ast_imag ($value, $col)         { return { kind => 'imag', value => $value, col => $col }; }
sub ast_ident ($name, $col)         { return { kind => 'ident', name => $name, col => $col }; }
sub ast_unary ($op, $operand, $col) { return { kind => 'unary', op => $op, operand => $operand, col => $col }; }
sub ast_binary ($op, $l, $r, $col)  { return { kind => 'binary', op => $op, left => $l, right => $r, col => $col }; }
sub ast_call ($name, $args, $col)   { return { kind => 'call', name => $name, args => $args, col => $col }; }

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
            $left = ast_binary($tok->{text}, $left, $right, $tok->{col});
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
            $left = ast_binary($tok->{text}, $left, $right, $tok->{col});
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
        return ast_unary($tok->{text}, $operand, $tok->{col});
    }
    return $self->parse_power();
}

sub parse_power ($self) {
    my $base = $self->parse_primary();
    my $tok = $self->peek();
    if ($tok->{kind} eq TOK_CARET) {
        $self->advance();
        my $exp = $self->parse_unary();
        return ast_binary('^', $base, $exp, $tok->{col});
    }
    return $base;
}

sub parse_primary ($self) {
    my $tok = $self->peek();
    if ($tok->{kind} eq TOK_NUMBER) {
        $self->advance();
        return ast_number($tok->{value}, $tok->{col});
    }
    if ($tok->{kind} eq TOK_IMAG) {
        $self->advance();
        return ast_imag($tok->{value}, $tok->{col});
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
            return ast_call($tok->{text}, \@args, $tok->{col});
        }
        return ast_ident($tok->{text}, $tok->{col});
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

sub parse_expression ($source) {
    my $tokens = tokenize($source);
    my $parser = Calcus::Parser->new($tokens);
    my $ast    = $parser->parse_expr();
    my $end    = $parser->peek();
    if ($end->{kind} ne TOK_EOF) {
        die Calcus::Error->new("unexpected token '$end->{text}'", $end->{col});
    }
    return $ast;
}

1;
