#!/usr/bin/env perl
use v5.40;
use File::Basename qw(dirname);
use File::Spec;

use lib File::Spec->catdir(dirname(File::Spec->rel2abs(__FILE__)), 'lib');
use Calcus::CLI qw(run);

=head1 NAME

calcus - command-line arithmetic, complex, and scientific calculator

=head1 SYNOPSIS

    calcus [--deg] [--precision N] [--json] [--] <EXPR>...

=cut

exit run(@ARGV);
