NODE ?= node
PYTHON ?= python3
SCRIPT := ./calcus.ts

.PHONY: all lint unit acceptance test clean

all: lint

lint:
	$(NODE) --check calcus.ts calcus.test.ts

unit:
	$(NODE) --test calcus.test.ts

acceptance:
	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)

test: lint unit acceptance

clean:
	@:
