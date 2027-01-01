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
        my $col_ok = $is_err && ((defined($col) ? (defined($err->col()) && $err->col() == $col) : !defined($err->col())));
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

# Span-bearing errors.
throws_calc_error(sub { Calcus::tokenize('1e999') }, qr/out of range/, 1, 'overflow literal column');
throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'division by zero column');
throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'modulo by zero column');
throws_calc_error(sub { Calcus::eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens column');
throws_calc_error(sub { Calcus::eval_expression('(1 + 2') }, qr/expected '\)'/, 7, 'missing rparen column');
throws_calc_error(sub { Calcus::eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token column');
throws_calc_error(sub { Calcus::eval_expression('+') }, qr/expected expression/, 2, 'dangling unary plus column');
throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII byte column');

# Non-located error formatting.
my $unlocated = Calcus::Error->new('non-finite result');
is($unlocated->format_message(), 'error: non-finite result', 'unlocated error omits [col]');

say "1..$count";
exit($failed == 0 ? 0 : 1);
