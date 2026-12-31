GO ?= go
BUILD_DIR := build
BIN := $(BUILD_DIR)/calcus

.PHONY: all vet unit acceptance test clean

all: $(BIN)

$(BIN):
	mkdir -p $(BUILD_DIR)
	$(GO) build -o $(BIN) ./cmd/calcus

vet:
	$(GO) vet ./...

unit:
	$(GO) test -race -cover ./...

acceptance: $(BIN)
	python3 ../harness/run_acceptance.py --stage 5 -- ./$(BIN)

test: vet unit acceptance

clean:
	rm -rf $(BUILD_DIR)
