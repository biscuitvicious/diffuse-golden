GRADLE ?= gradle
PYTHON ?= python3
SCRIPT := ./calcus

.PHONY: all build unit acceptance test clean

all: build

build:
	$(GRADLE) installDist testClasses

unit:
	$(GRADLE) unitTest

acceptance: build
	$(PYTHON) ../harness/run_acceptance.py --stage 1 -- $(SCRIPT)

test: unit acceptance

clean:
	$(GRADLE) clean
