// calcus is a command-line arithmetic and scientific expression calculator.
package main

import (
	"fmt"
	"os"
	"strconv"
	"strings"

	"calcus/internal/calc"
)

const usageText = `usage: calcus [OPTIONS] [--] <EXPR>...

options:
  --deg              use degrees for real trig inputs and outputs
  --precision <N>    decimal precision (0..=15, default 9)
  --json             emit result as single-line JSON
  -h, --help         show this help text and exit
  -V, --version      show version and exit
`

func isDigit(b byte) bool {
	return b >= '0' && b <= '9'
}

func isLeadingNegativeNumber(arg string) bool {
	return len(arg) >= 2 && arg[0] == '-' && (isDigit(arg[1]) || arg[1] == '.')
}

func parsePrecision(raw string) (int, error) {
	val, err := strconv.Atoi(raw)
	if err != nil || val < calc.MinPrecision || val > calc.MaxPrecision {
		return 0, fmt.Errorf("invalid precision %q (expected %d..=%d)", raw, calc.MinPrecision, calc.MaxPrecision)
	}
	return val, nil
}

func parseArgs(args []string) (expr string, opts calc.Options, showHelp, showVersion bool, err error) {
	opts = calc.DefaultOptions()
	var parts []string
	afterDashDash := false

	for i := 0; i < len(args); i++ {
		arg := args[i]
		if !afterDashDash {
			switch {
			case arg == "--":
				afterDashDash = true
				continue
			case arg == "--deg":
				opts.Degrees = true
				continue
			case arg == "--json":
				opts.JSON = true
				continue
			case arg == "-h" || arg == "--help":
				return "", opts, true, false, nil
			case arg == "-V" || arg == "--version":
				return "", opts, false, true, nil
			case arg == "--precision":
				if i+1 >= len(args) {
					return "", opts, false, false, fmt.Errorf("missing value for --precision")
				}
				i++
				p, perr := parsePrecision(args[i])
				if perr != nil {
					return "", opts, false, false, perr
				}
				opts.Precision = p
				continue
			case strings.HasPrefix(arg, "--precision="):
				p, perr := parsePrecision(strings.TrimPrefix(arg, "--precision="))
				if perr != nil {
					return "", opts, false, false, perr
				}
				opts.Precision = p
				continue
			case strings.HasPrefix(arg, "-") && arg != "-" && !isLeadingNegativeNumber(arg):
				return "", opts, false, false, fmt.Errorf("unknown option %q", arg)
			}
		}
		parts = append(parts, arg)
	}

	if len(parts) == 0 {
		return "", opts, false, false, fmt.Errorf("missing expression")
	}
	return strings.Join(parts, " "), opts, false, false, nil
}

func run(args []string) (stdout string, code int, stderr string) {
	expr, opts, showHelp, showVersion, err := parseArgs(args)
	if err != nil {
		return "", 2, fmt.Sprintf("error: %s\n%s", err, usageText)
	}
	if showHelp {
		return usageText, 0, ""
	}
	if showVersion {
		return fmt.Sprintf("calcus %s\n", calc.Version), 0, ""
	}
	val, err := calc.Evaluate(expr, opts)
	if err != nil {
		return "", 1, err.Error() + "\n"
	}
	return calc.FormatResult(expr, val, opts) + "\n", 0, ""
}

func main() {
	out, code, errOut := run(os.Args[1:])
	if out != "" {
		_, _ = os.Stdout.WriteString(out)
	}
	if errOut != "" {
		_, _ = os.Stderr.WriteString(errOut)
	}
	os.Exit(code)
}
