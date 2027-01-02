PHP    ?= php
PYTHON ?= python3
SCRIPT := ./calcus.php

.PHONY: all lint unit acceptance test clean

all: lint

lint:
	$(PHP) -l calcus.php
	for f in src/*.php tests/*.php; do $(PHP) -l "$$f" || exit 1; done

unit:
	$(PHP) tests/calcus_test.php

acceptance:
	$(PYTHON) ../harness/run_acceptance.py --stage 5 -- $(SCRIPT)

test: lint unit acceptance

clean:
	@:
