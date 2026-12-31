CC ?= cc
CFLAGS ?= -std=c11 -O2 -Wall -Wextra -Werror -Wpedantic
LDLIBS := -lm

BUILD_DIR := build
SRC_DIR := src
TEST_DIR := tests

BIN := $(BUILD_DIR)/calcus
TEST_BIN := $(BUILD_DIR)/test_calcus

.PHONY: all test unit acceptance clean

all: $(BIN)

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

$(BIN): $(SRC_DIR)/main.c $(SRC_DIR)/calcus.c $(SRC_DIR)/calcus.h | $(BUILD_DIR)
	$(CC) $(CFLAGS) -I$(SRC_DIR) -o $@ $(SRC_DIR)/main.c $(SRC_DIR)/calcus.c $(LDLIBS)

$(TEST_BIN): $(TEST_DIR)/test_calcus.c $(SRC_DIR)/calcus.c $(SRC_DIR)/calcus.h | $(BUILD_DIR)
	$(CC) $(CFLAGS) -I$(SRC_DIR) -o $@ $(TEST_DIR)/test_calcus.c $(SRC_DIR)/calcus.c $(LDLIBS)

unit: $(TEST_BIN)
	./$(TEST_BIN)

acceptance: $(BIN)
	python3 ../harness/run_acceptance.py --stage 4 -- ./$(BIN)

test: unit acceptance

clean:
	rm -rf $(BUILD_DIR)
