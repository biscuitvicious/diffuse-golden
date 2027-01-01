package Calcus::CLI;
use v5.40;
use Exporter 'import';
use Calcus::Error qw(DEFAULT_PRECISION VERSION);
use Calcus::Eval qw(eval_expression);
use Calcus::Format qw(format_complex format_json);

=head1 NAME

Calcus::CLI - Command-line option parsing and process runner

=head1 DESCRIPTION

Parses C<--deg>, C<--precision>, C<--json>, C<--help>/C<-h>, and
C<--version>/C<-V>, dispatches evaluation, and maps errors to exit codes
C<0>/C<1>/C<2>.

=cut

our @EXPORT_OK = qw(usage parse_args run);

sub usage () {
    return <<'END_USAGE';
usage: calcus [OPTIONS] [--] <EXPR>...

Options:
  --deg              Use degrees for real trig inputs and inverse/arg outputs
  --precision <N>    Decimal precision (0..=15, default 9)
  --json             Emit a single-line JSON result
  -h, --help         Show this help text and exit
  -V, --version      Show version and exit
END_USAGE
}

sub _parse_precision ($raw) {
    if (!defined($raw) || $raw !~ /^\d+$/) {
        die "invalid precision value '" . (defined($raw) ? $raw : '') . "'\n";
    }
    my $n = 0 + $raw;
    if ($n < 0 || $n > 15) {
        die "precision must be in 0..=15, got $n\n";
    }
    return $n;
}

sub parse_args (@argv) {
    my %opts = (
        deg       => false,
        precision => DEFAULT_PRECISION,
        json      => false,
        help      => false,
        version   => false,
        parts     => [],
    );

    my $after_dd = false;
    my $idx = 0;
    while ($idx < @argv) {
        my $arg = $argv[$idx++];
        if (!$after_dd && $arg eq '--') {
            $after_dd = true;
            next;
        }
        if ($after_dd) {
            push $opts{parts}->@*, $arg;
            next;
        }
        if ($arg eq '--deg') {
            $opts{deg} = true;
        } elsif ($arg eq '--json') {
            $opts{json} = true;
        } elsif ($arg eq '-h' || $arg eq '--help') {
            $opts{help} = true;
        } elsif ($arg eq '-V' || $arg eq '--version') {
            $opts{version} = true;
        } elsif ($arg eq '--precision') {
            die "option '--precision' requires an argument\n" if $idx >= @argv;
            $opts{precision} = _parse_precision($argv[$idx++]);
        } elsif ($arg =~ /^--precision=(.*)$/s) {
            $opts{precision} = _parse_precision($1);
        } elsif ($arg =~ /^-/ && $arg !~ /^-(?:\d|\.)/) {
            die "unknown option '$arg'\n";
        } else {
            push $opts{parts}->@*, $arg;
        }
    }

    return \%opts;
}

sub run (@argv) {
    my $out_fh = \*STDOUT;
    my $err_fh = \*STDERR;

    my $opts;
    try {
        $opts = parse_args(@argv);
    } catch ($err) {
        chomp $err;
        print {$err_fh} "error: $err\n";
        return 2;
    }

    if ($opts->{help}) {
        print {$out_fh} usage();
        return 0;
    }
    if ($opts->{version}) {
        print {$out_fh} 'calcus ' . VERSION . "\n";
        return 0;
    }
    if (!$opts->{parts}->@*) {
        print {$err_fh} usage();
        return 2;
    }

    my $expr = join(' ', $opts->{parts}->@*);
    try {
        my $value = eval_expression($expr, { deg => $opts->{deg} });
        if ($opts->{json}) {
            print {$out_fh} format_json($expr, $value, $opts->{precision}) . "\n";
        } else {
            print {$out_fh} format_complex($value, $opts->{precision}) . "\n";
        }
        return 0;
    } catch ($err) {
        if (ref($err) eq 'Calcus::Error') {
            print {$err_fh} $err->format_message() . "\n";
        } else {
            chomp $err;
            print {$err_fh} "error: $err\n";
        }
        return 1;
    }
}

1;
