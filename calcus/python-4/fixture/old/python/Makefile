PYTHON ?= python3
SCRIPT := ./calcus.py

.PHONY: all lint unit acceptance test clean

all: lint

lint:
	$(PYTHON) -W error -m py_compile calcus.py test_calcus.py

unit:
	$(PYTHON) -W error -m unittest discover -s . -p 'test_*.py' -v

acceptance:
	$(PYTHON) ../harness/run_acceptance.py --stage 3 -- $(SCRIPT)

test: lint unit acceptance

clean:
	rm -rf __pycache__ tests/__pycache__ calcus/__pycache__
