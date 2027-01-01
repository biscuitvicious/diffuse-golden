package Calcus::Format;
use v5.40;
use Exporter 'import';
use Calcus::Error qw(DEFAULT_PRECISION ZERO_SNAP snap_zero);

=head1 NAME

Calcus::Format - Canonical real, complex, and RFC-8259 JSON formatters

=head1 DESCRIPTION

Formats snapped real and complex results per C<SPEC.md> section 2, including
single-line RFC-8259 JSON serialization without external dependencies.

=cut

our @EXPORT_OK = qw(format_real format_complex format_json);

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

sub format_complex ($z, $precision = DEFAULT_PRECISION) {
    my $re = snap_zero($z->re());
    my $im = snap_zero($z->im());
    return format_real($re, $precision) if $im == 0.0;

    if ($re == 0.0) {
        return 'i'  if abs($im - 1.0) < ZERO_SNAP;
        return '-i' if abs($im + 1.0) < ZERO_SNAP;
        return format_real($im, $precision) . 'i';
    }

    my $sign = $im > 0.0 ? '+' : '-';
    my $aim = abs($im);
    my $mag = abs($aim - 1.0) < ZERO_SNAP ? 'i' : format_real($aim, $precision) . 'i';
    return format_real($re, $precision) . " $sign $mag";
}

sub _json_escape ($s) {
    my $out = '';
    for my $ch (split //, $s) {
        my $ord = ord($ch);
        if    ($ch eq '\\') { $out .= '\\\\'; }
        elsif ($ch eq '"')  { $out .= '\\"'; }
        elsif ($ch eq "\n") { $out .= '\\n'; }
        elsif ($ch eq "\r") { $out .= '\\r'; }
        elsif ($ch eq "\t") { $out .= '\\t'; }
        elsif ($ord < 0x20) { $out .= sprintf('\\u%04x', $ord); }
        else                { $out .= $ch; }
    }
    return $out;
}

sub format_json ($expr, $z, $precision = DEFAULT_PRECISION) {
    my $re_str = format_real($z->re(), $precision);
    my $im_str = format_real($z->im(), $precision);
    my $formatted = format_complex($z, $precision);
    return sprintf(
        '{"expr":"%s","real":%s,"imag":%s,"formatted":"%s"}',
        _json_escape($expr),
        $re_str,
        $im_str,
        _json_escape($formatted),
    );
}

1;
