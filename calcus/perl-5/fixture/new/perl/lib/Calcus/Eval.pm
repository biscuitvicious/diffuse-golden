package Calcus::Eval;
use v5.40;
use Exporter 'import';
use POSIX qw(ceil floor fmod);
use Calcus::Complex;
use Calcus::Error qw(DEG_TO_RAD EULER PI RAD_TO_DEG require_finite round_half_away);
use Calcus::Parser qw(parse_expression);

=head1 NAME

Calcus::Eval - AST evaluator and built-in dispatch table

=head1 DESCRIPTION

Evaluates C<Calcus::Parser> AST nodes over C<Calcus::Complex> scalars, honoring
the optional C<deg> flag for real trigonometric inputs and inverse/argument
outputs.

=cut

our @EXPORT_OK = qw(%CONSTANTS %BUILTINS eval_ast eval_expression);

our %CONSTANTS = (
    pi  => Calcus::Complex->real(PI),
    e   => Calcus::Complex->real(EULER),
    tau => Calcus::Complex->real(2.0 * PI),
    i   => Calcus::Complex->imag(1.0),
);

sub _scale_trig_input ($z, $deg) {
    return ($deg && $z->is_real()) ? Calcus::Complex->real($z->re() * DEG_TO_RAD) : $z;
}

sub _scale_trig_output ($z, $deg) {
    return ($deg && $z->is_real()) ? Calcus::Complex->real($z->re() * RAD_TO_DEG) : $z;
}

our %BUILTINS = (
    sqrt => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_sqrt($col); },
    },
    abs => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return Calcus::Complex->real($args->[0]->modulus()); },
    },
    floor => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return Calcus::Complex->real(POSIX::floor($args->[0]->require_real('floor', $col)));
        },
    },
    ceil => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return Calcus::Complex->real(POSIX::ceil($args->[0]->require_real('ceil', $col)));
        },
    },
    round => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return Calcus::Complex->real(round_half_away($args->[0]->require_real('round', $col)));
        },
    },
    ln => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_ln($col); },
    },
    log10 => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_log10($col); },
    },
    exp => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_exp($col); },
    },
    conj => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->conj(); },
    },
    re => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return Calcus::Complex->real($args->[0]->re()); },
    },
    im => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return Calcus::Complex->real($args->[0]->im()); },
    },
    arg => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            my $angle = $args->[0]->arg();
            $angle *= RAD_TO_DEG if $opts->{deg};
            return Calcus::Complex->real($angle);
        },
    },
    sin => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return _scale_trig_input($args->[0], $opts->{deg})->c_sin($col);
        },
    },
    cos => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return _scale_trig_input($args->[0], $opts->{deg})->c_cos($col);
        },
    },
    tan => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return _scale_trig_input($args->[0], $opts->{deg})->c_tan($col);
        },
    },
    asin => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return _scale_trig_output($args->[0]->c_asin($col), $opts->{deg});
        },
    },
    acos => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return _scale_trig_output($args->[0]->c_acos($col), $opts->{deg});
        },
    },
    atan => {
        arity => 1,
        fn    => sub ($args, $opts, $col) {
            return _scale_trig_output($args->[0]->c_atan($col), $opts->{deg});
        },
    },
    sinh => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_sinh($col); },
    },
    cosh => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_cosh($col); },
    },
    tanh => {
        arity => 1,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_tanh($col); },
    },
    atan2 => {
        arity => 2,
        fn    => sub ($args, $opts, $col) {
            my $y = $args->[0]->require_real('atan2', $col);
            my $x = $args->[1]->require_real('atan2', $col);
            my $angle = atan2($y, $x);
            $angle *= RAD_TO_DEG if $opts->{deg};
            return Calcus::Complex->real($angle);
        },
    },
    min => {
        arity => 2,
        fn    => sub ($args, $opts, $col) {
            my $a = $args->[0]->require_real('min', $col);
            my $b = $args->[1]->require_real('min', $col);
            return Calcus::Complex->real($a < $b ? $a : $b);
        },
    },
    max => {
        arity => 2,
        fn    => sub ($args, $opts, $col) {
            my $a = $args->[0]->require_real('max', $col);
            my $b = $args->[1]->require_real('max', $col);
            return Calcus::Complex->real($a > $b ? $a : $b);
        },
    },
    pow => {
        arity => 2,
        fn    => sub ($args, $opts, $col) { return $args->[0]->c_pow($args->[1], $col); },
    },
);

sub eval_ast ($node, $opts = {}) {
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
        my $v = eval_ast($node->{operand}, $opts);
        return $node->{op} eq '-' ? $v->neg() : $v;
    }
    if ($kind eq 'binary') {
        my $l = eval_ast($node->{left}, $opts);
        my $r = eval_ast($node->{right}, $opts);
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
        my @vals = map { eval_ast($_, $opts) } $node->{args}->@*;
        my $res = $entry->{fn}->(\@vals, $opts, $node->{col});
        require_finite($res->re(), $node->{col});
        require_finite($res->im(), $node->{col});
        return $res;
    }
    die Calcus::Error->new("invalid AST node '$kind'", $node->{col});
}

sub eval_expression ($source, $opts = {}) {
    my $ast = parse_expression($source);
    my $res = eval_ast($ast, $opts);
    require_finite($res->re());
    require_finite($res->im());
    return $res;
}

1;
