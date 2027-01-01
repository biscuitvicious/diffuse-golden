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

# Real & complex formatting.
is(Calcus::format_real(-0.0), '0', 'negative zero formats as 0');
is(Calcus::format_real(5e-13), '0', 'below ZERO_SNAP snaps to 0');
is(Calcus::format_real(1e12), '1e12', 'scientific notation omits + sign');
is(Calcus::format_real(2.5e-7), '2.5e-7', 'scientific notation strips leading zeros');
is(Calcus::format_real(3.500, 3), '3.5', 'fixed notation strips trailing zeros');
is(Calcus::format_complex(Calcus::Complex->new(0, 1)), 'i', 'unit imag formats as i');
is(Calcus::format_complex(Calcus::Complex->new(0, -1)), '-i', 'neg unit imag formats as -i');
is(Calcus::format_complex(Calcus::Complex->new(2, -1)), '2 - i', '2 - i formats cleanly');
is(Calcus::format_complex(Calcus::Complex->new(0, 3)), '3i', 'pure imag 3i');

# Complex edge branches (Smith scaling, -0 normalization on arg).
my $scaled = Calcus::Complex->new(1, 2)->div(Calcus::Complex->new(1, 3), 1);
is(Calcus::format_complex($scaled, 4), '0.7 - 0.1i', 'Smith division |d| > |c|');
is(Calcus::format_real(Calcus::Complex->new(-1, -0.0)->arg(), 4), '3.1416', 'arg(-1) is +pi');
is(Calcus::Complex->new(0, 0)->modulus(), '0', 'modulus of zero is 0');
is(Calcus::format_complex(Calcus::Complex->new(0, 0)->c_sqrt()), '0', 'sqrt(0) is 0');

# Error paths.
throws_calc_error(sub { Calcus::tokenize('1e999') }, qr/out of range/, 1, 'overflow literal');
throws_calc_error(sub { Calcus::eval_expression('1 / 0') }, qr/division by zero/, 3, 'div by zero');
throws_calc_error(sub { Calcus::eval_expression('5 % 0') }, qr/modulo by zero/, 3, 'mod by zero');
throws_calc_error(sub { Calcus::eval_expression('i % 2') }, qr/requires a real value/, 3, 'complex modulo');
throws_calc_error(sub { Calcus::eval_expression('floor(i)') }, qr/requires a real value/, 1, 'complex floor');
throws_calc_error(sub { Calcus::eval_expression('min(1, i)') }, qr/requires a real value/, 1, 'complex min');
throws_calc_error(sub { Calcus::eval_expression('0^-1') }, qr/raised to this exponent/, 2, '0^-1');
throws_calc_error(sub { Calcus::eval_expression('0^i') }, qr/raised to this exponent/, 2, '0^i');
throws_calc_error(sub { Calcus::eval_expression('ln(0)') }, qr/ln domain error/, 1, 'ln(0)');
throws_calc_error(sub { Calcus::eval_expression('log10(0)') }, qr/log10 domain error/, 1, 'log10(0)');
throws_calc_error(sub { Calcus::eval_expression('foo') }, qr/unknown identifier/, 1, 'unknown ident');
throws_calc_error(sub { Calcus::eval_expression('bar(1)') }, qr/unknown function/, 1, 'unknown func');
throws_calc_error(sub { Calcus::eval_expression('conj()') }, qr/expects 1 argument/, 1, 'arity 1');
throws_calc_error(sub { Calcus::eval_expression('min(1)') }, qr/expects 2 arguments/, 1, 'arity 2');
throws_calc_error(sub { Calcus::eval_expression('min(1, 2') }, qr/expected '\)'/, 9, 'missing rparen');
throws_calc_error(sub { Calcus::eval_expression('()') }, qr/empty parentheses/, 1, 'empty parens');
throws_calc_error(sub { Calcus::eval_expression('1 2') }, qr/unexpected token/, 3, 'trailing token');
throws_calc_error(sub { Calcus::eval_expression('+') }, qr/expected expression/, 2, 'dangling unary');
throws_calc_error(sub { Calcus::eval_expression("1 + \x{e9}") }, qr/unexpected character/, 5, 'non-ASCII col');
throws_calc_error(sub { Calcus::eval_ast({ kind => 'bogus', col => 1 }) }, qr/invalid AST/, 1, 'bad AST');
throws_calc_error(
    sub {
        Calcus::eval_ast(
            Calcus::AST::binary('&', Calcus::AST::number(1, 1), Calcus::AST::number(2, 3), 2)
        );
    },
    qr/unsupported operator/,
    2,
    'unsupported operator',
);

is(Calcus::Error->new('non-finite result')->format_message(), 'error: non-finite result', 'unlocated error');

say "1..$count";
exit($failed == 0 ? 0 : 1);
