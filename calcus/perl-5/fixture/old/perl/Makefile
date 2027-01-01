PERL   ?= perl
PYTHON ?= python3
SCRIPT := ./calcus.pl

.PHONY: all lint unit acceptance test clean

all: lint

lint:
	$(PERL) -c calcus.pl
	$(PERL) -c t/calcus.t

unit:
	$(PERL) t/calcus.t

acceptance:
	$(PYTHON) ../harness/run_acceptance.py --stage 4 -- $(SCRIPT)

test: lint unit acceptance

clean:
	@:
