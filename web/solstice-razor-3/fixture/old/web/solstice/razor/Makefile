STAGE = 2
PYTHON ?= python3

.PHONY: verify build clean

build:
	dotnet build --nologo -v q

verify:
	$(PYTHON) ../harness/verify_razor.py --stage $(STAGE) --dir .

clean:
	rm -rf bin obj
