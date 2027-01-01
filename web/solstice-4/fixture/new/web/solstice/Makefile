STAGE = 4
PYTHON ?= python3
PORT ?= 8081

.PHONY: verify serve clean

verify:
	$(PYTHON) ../harness/verify_solstice.py --stage $(STAGE) --dir .

serve:
	$(PYTHON) -m http.server $(PORT)

clean:
	@true
