STAGE = 2
PYTHON ?= python3
PORT ?= 8080

.PHONY: verify serve clean

verify:
	$(PYTHON) ../harness/verify_site.py --stage $(STAGE) --dir .

serve:
	$(PYTHON) -m http.server $(PORT)

clean:
	@true
