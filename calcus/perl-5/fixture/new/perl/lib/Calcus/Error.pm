package Calcus::Error;
use v5.40;
use Exporter 'import';
use POSIX qw(ceil floor);

=head1 NAME

Calcus::Error - Exception type and numeric guards for calcus

=head1 DESCRIPTION

Defines the structured C<Calcus::Error> exception carrying an optional 1-based
UTF-8 byte column, along with shared numeric constants and finiteness helpers.

=cut

our @EXPORT_OK = qw(
    ZERO_SNAP
    DEFAULT_PRECISION
    VERSION
    PI
    EULER
    DEG_TO_RAD
    RAD_TO_DEG
    is_finite
    snap_zero
    require_finite
    round_half_away
    byte_column
);

use constant {
    ZERO_SNAP         => 1e-12,
    DEFAULT_PRECISION => 9,
    VERSION           => '0.1.0',
    POS_INF           => 9**9**9,
    NEG_INF           => -(9**9**9),
    PI                => 3.14159265358979323846,
    EULER             => 2.71828182845904523536,
};

use constant {
    DEG_TO_RAD => PI / 180.0,
    RAD_TO_DEG => 180.0 / PI,
};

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

sub byte_column ($source, $char_pos) {
    my $prefix = substr($source, 0, $char_pos);
    utf8::encode($prefix) if utf8::is_utf8($prefix);
    return length($prefix) + 1;
}

1;
