package Calcus::Lexer;
use v5.40;
use Exporter 'import';
use Calcus::Error qw(byte_column is_finite);

=head1 NAME

Calcus::Lexer - Sticky-regex tokenizer for calcus expressions

=head1 DESCRIPTION

Tokenizes numeric literals, imaginary literals (C<3i>), identifiers, operators,
and grouping delimiters while recording 1-based UTF-8 byte columns.

=cut

our @EXPORT_OK = qw(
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

my %SINGLE_CHAR = (
    '+' => TOK_PLUS,
    '-' => TOK_MINUS,
    '*' => TOK_STAR,
    '/' => TOK_SLASH,
    '%' => TOK_MOD,
    '^' => TOK_CARET,
    ',' => TOK_COMMA,
    '(' => TOK_LPAREN,
    ')' => TOK_RPAREN,
);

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
            my $kind = defined($imag_suffix) ? TOK_IMAG : TOK_NUMBER;
            push @tokens, {
                kind  => $kind,
                text  => defined($imag_suffix) ? "${lexeme}i" : $lexeme,
                value => $val,
                col   => $col,
            };
            next;
        }
        if ($source =~ /\G([A-Za-z_][A-Za-z0-9_]*)/gc) {
            push @tokens, { kind => TOK_IDENT, text => $1, value => 0.0, col => $col };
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
        kind  => TOK_EOF,
        text  => '',
        value => 0.0,
        col   => byte_column($source, $len),
    };
    return \@tokens;
}

1;
