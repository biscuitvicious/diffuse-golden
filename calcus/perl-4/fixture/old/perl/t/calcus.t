#!/usr/bin/env perl
use v5.40;
use File::Basename qw(dirname);
use File::Spec;

my $dir = dirname(File::Spec->rel2abs(__FILE__));
require File::Spec->catfile($dir, '..', 'calcus.pl');

my $passed = 0;
my $failed = 0;
my $count  = 0;

sub ok ($cond, $name) {
    $count++;
    if ($cond) {
        $passed++;
        say "ok $count - $name";
    } else {
        $failed++;
        say "not ok $count - $name";
    }
}

sub is ($got, $want, $name) {
    my $match = defined($got) && defined($want) && "$got" eq "$want";
    ok($match, $name);
    say "#   got:  " . (defined($got) ? $got : 'undef') . "\n#   want: $want" unless $match;
}

sub throws_calc_error ($code, $pattern, $col, $name) {
    try {
        $code->();
        ok(false, "$name (did not die)");
    } catch ($err) {
        my $is_err = ref($err) eq 'Calcus::Error';
        my $msg_ok = $is_err && $err->message() =~ $pattern;
        my $col_ok = $is_err && (defined($col) ? (defined($err->col()) && $err->col() == $col) : !defined($err->col()));
        ok($msg_ok && $col_ok, $name);
        say "#   got: $err" unless $msg_ok && $col_ok;
    }
}

# Canonical formatting edge cases.
is(Calcus::format_real(-0.0), '0', 'negative zero formats as 0');
is(Calcus::format_real(5e-13), '0', 'below ZERO_SNAP snaps to 0');
is(Calcus::format_real(1e12), '1e12', 'scientific notation omits + sign');
is(Calcus::format_real(2.5e-7), '2.5e-7', 'scientific notation strips leading zeros');
is(Calcus::format_real(3.500, 3), '3.5', 'fixed notation strips trailing zeros');

# Stage 3 AST & domain error coverage.
throws_calc_error(sub { Calcus::tokenize('1e999') }, qr/out of range/, 1, 'overflow literal column');
throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'division by zero');
throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'modulo by zero');
throws_calc_error(sub { Calcus::eval_expression('0^-1') }, qr/negative power/, 2, 'zero to negative power');
throws_calc_error(sub { Calcus::eval_expression('(-2)^0.5') }, qr/non-integer exponent/, 5, 'neg base non-int exp');
throws_calc_error(sub { Calcus::eval_expression('sqrt(-1)') }, qr/negative number/, 1, 'sqrt negative');
throws_calc_error(sub { Calcus::eval_expression('ln(0)') }, qr/non-positive/, 1, 'ln zero');
throws_calc_error(sub { Calcus::eval_expression('log10(-2)') }, qr/non-positive/, 1, 'log10 negative');
throws_calc_error(sub { Calcus::eval_expression('foo') }, qr/unknown identifier/, 1, 'unknown ident');
throws_calc_error(sub { Calcus::eval_expression('bar(1)') }, qr/unknown function/, 1, 'unknown func');
throws_calc_error(sub { Calcus::eval_expression('sqrt()') }, qr/expects 1 argument, got 0/, 1, 'arity 1');
throws_calc_error(sub { Calcus::eval_expression('min(1)') }, qr/expects 2 arguments, got 1/, 1, 'arity 2');
throws_calc_error(sub { Calcus::eval_expression('min(1, 2') }, qr/expected '\)'/, 9, 'missing call rparen');
throws_calc_error(sub { Calcus::eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens');
throws_calc_error(sub { Calcus::eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token');
throws_calc_error(sub { Calcus::eval_expression('+') }, qr/expected expression/, 2, 'dangling unary');
throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII byte col');
throws_calc_error(sub { Calcus::eval_ast({ kind => 'bogus', col => 1 }) }, qr/invalid AST/, 1, 'invalid AST kind');
throws_calc_error(
    sub {
        Calcus::eval_ast(
            Calcus::AST::binary('&', Calcus::AST::number(1, 1), Calcus::AST::number(2, 3), 2)
        );
    },
    qr/unsupported operator/,
    2,
    'unsupported binary operator',
);

# Non-located error formatting.
is(Calcus::Error->new('non-finite result')->format_message(), 'error: non-finite result', 'unlocated error');

say "1..$count";
exit($failed == 0 ? 0 : 1);
