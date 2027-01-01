PERL   ?= perl
PYTHON ?= python3
SCRIPT := ./calcus.pl

.PHONY: all lint unit acceptance test clean

all: lint

lint:
	$(PERL) -Ilib -c calcus.pl
	for f in lib/Calcus/*.pm t/*.t; do $(PERL) -Ilib -c "$$f" || exit 1; done

unit:
	$(PERL) t/calcus.t

acceptance:
	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)

test: lint unit acceptance

clean:
	@:
