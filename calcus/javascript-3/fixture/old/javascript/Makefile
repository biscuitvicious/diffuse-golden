NODE ?= node
PYTHON ?= python3
SCRIPT := ./calcus.js

.PHONY: all lint unit acceptance test clean

all: lint

lint:
	$(NODE) --check calcus.js calcus.test.js

unit:
	$(NODE) --test calcus.test.js

acceptance:
	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)

test: lint unit acceptance

clean:
	@:
