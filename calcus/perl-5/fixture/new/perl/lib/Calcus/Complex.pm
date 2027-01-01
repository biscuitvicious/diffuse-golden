package Calcus::Complex;
use v5.40;
use POSIX qw(cosh floor sinh);
use Calcus::Error qw(ZERO_SNAP require_finite);

=head1 NAME

Calcus::Complex - Immutable IEEE-754 complex scalar arithmetic

=head1 DESCRIPTION

Implements complex arithmetic, Smith's scaled division, principal branches for
C<sqrt>, C<ln>, C<log10>, and C<pow>, plus trigonometric and hyperbolic
functions with singularity checks.

=cut

sub _check_finite ($z, $col = undef) {
    require_finite($z->{re}, $col);
    require_finite($z->{im}, $col);
    return $z;
}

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
    return abs($self->{im}) < ZERO_SNAP;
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
    return _check_finite(
        Calcus::Complex->new($self->{re} + $rhs->{re}, $self->{im} + $rhs->{im}),
        $col,
    );
}

sub sub ($self, $rhs, $col = undef) {
    return _check_finite(
        Calcus::Complex->new($self->{re} - $rhs->{re}, $self->{im} - $rhs->{im}),
        $col,
    );
}

sub mul ($self, $rhs, $col = undef) {
    my $re = $self->{re} * $rhs->{re} - $self->{im} * $rhs->{im};
    my $im = $self->{re} * $rhs->{im} + $self->{im} * $rhs->{re};
    return _check_finite(Calcus::Complex->new($re, $im), $col);
}

sub div ($self, $rhs, $col = undef) {
    if ($rhs->{re} == 0.0 && $rhs->{im} == 0.0) {
        die Calcus::Error->new('division by zero', $col);
    }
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
    return _check_finite(Calcus::Complex->new($re, $im), $col);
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
    return _check_finite(Calcus::Complex->new($re, $im), $col);
}

sub c_exp ($self, $col = undef) {
    my $ea = exp($self->{re});
    return _check_finite(
        Calcus::Complex->new($ea * cos($self->{im}), $ea * sin($self->{im})),
        $col,
    );
}

sub c_ln ($self, $col = undef) {
    my $m = $self->modulus();
    if ($m == 0.0) {
        die Calcus::Error->new('ln domain error: zero', $col);
    }
    return _check_finite(Calcus::Complex->new(log($m), $self->arg()), $col);
}

sub c_log10 ($self, $col = undef) {
    my $m = $self->modulus();
    if ($m == 0.0) {
        die Calcus::Error->new('log10 domain error: zero', $col);
    }
    my $ln10 = log(10.0);
    return _check_finite(
        Calcus::Complex->new(log($m) / $ln10, $self->arg() / $ln10),
        $col,
    );
}

sub c_pow ($self, $exp, $col = undef) {
    if ($self->{re} == 0.0 && $self->{im} == 0.0) {
        if ($exp->{re} == 0.0 && $exp->{im} == 0.0) {
            return Calcus::Complex->real(1.0);
        }
        if ($exp->{re} < 0.0 || abs($exp->{im}) >= ZERO_SNAP) {
            die Calcus::Error->new('zero cannot be raised to this exponent', $col);
        }
        return Calcus::Complex->real(0.0);
    }
    if ($self->is_real() && $exp->is_real()) {
        my ($b, $e) = ($self->{re}, $exp->{re});
        if ($b > 0.0 || $e == POSIX::floor($e)) {
            return Calcus::Complex->real(require_finite($b**$e, $col));
        }
    }
    return $self->c_ln($col)->mul($exp, $col)->c_exp($col);
}

sub c_sin ($self, $col = undef) {
    my ($a, $b) = ($self->{re}, $self->{im});
    return _check_finite(
        Calcus::Complex->new(sin($a) * POSIX::cosh($b), cos($a) * POSIX::sinh($b)),
        $col,
    );
}

sub c_cos ($self, $col = undef) {
    my ($a, $b) = ($self->{re}, $self->{im});
    return _check_finite(
        Calcus::Complex->new(cos($a) * POSIX::cosh($b), -sin($a) * POSIX::sinh($b)),
        $col,
    );
}

sub c_tan ($self, $col = undef) {
    my $denom = $self->c_cos($col);
    if ($denom->modulus() < ZERO_SNAP) {
        die Calcus::Error->new('tan singularity', $col);
    }
    return $self->c_sin($col)->div($denom, $col);
}

sub c_sinh ($self, $col = undef) {
    my ($a, $b) = ($self->{re}, $self->{im});
    return _check_finite(
        Calcus::Complex->new(POSIX::sinh($a) * cos($b), POSIX::cosh($a) * sin($b)),
        $col,
    );
}

sub c_cosh ($self, $col = undef) {
    my ($a, $b) = ($self->{re}, $self->{im});
    return _check_finite(
        Calcus::Complex->new(POSIX::cosh($a) * cos($b), POSIX::sinh($a) * sin($b)),
        $col,
    );
}

sub c_tanh ($self, $col = undef) {
    my $denom = $self->c_cosh($col);
    if ($denom->modulus() < ZERO_SNAP) {
        die Calcus::Error->new('tanh singularity', $col);
    }
    return $self->c_sinh($col)->div($denom, $col);
}

sub c_asin ($self, $col = undef) {
    my $i = Calcus::Complex->imag(1.0);
    my $one = Calcus::Complex->real(1.0);
    my $inner = $i->mul($self, $col)->add($one->sub($self->mul($self, $col), $col)->c_sqrt($col), $col);
    return $i->neg()->mul($inner->c_ln($col), $col);
}

sub c_acos ($self, $col = undef) {
    my $i = Calcus::Complex->imag(1.0);
    my $one = Calcus::Complex->real(1.0);
    my $root = $one->sub($self->mul($self, $col), $col)->c_sqrt($col);
    my $inner = $self->add($i->mul($root, $col), $col);
    return $i->neg()->mul($inner->c_ln($col), $col);
}

sub c_atan ($self, $col = undef) {
    my $i = Calcus::Complex->imag(1.0);
    my $denom = $i->sub($self, $col);
    if ($denom->modulus() < ZERO_SNAP || $i->add($self, $col)->modulus() < ZERO_SNAP) {
        die Calcus::Error->new('atan singularity', $col);
    }
    my $ratio = $i->add($self, $col)->div($denom, $col);
    return Calcus::Complex->imag(0.5)->mul($ratio->c_ln($col), $col);
}

1;
