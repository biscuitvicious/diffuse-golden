GRADLE ?= gradle
PYTHON ?= python3
SCRIPT := ./calcus

.PHONY: all build unit acceptance test clean

all: build

build:
	$(GRADLE) --offline installDist testClasses

unit:
	$(GRADLE) --offline unitTest

acceptance: build
	$(PYTHON) ../harness/run_acceptance.py --stage 2 -- $(SCRIPT)

test: unit acceptance

clean:
	$(GRADLE) --offline clean
