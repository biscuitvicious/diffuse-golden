CXX ?= g++
CXXFLAGS ?= -std=c++20 -O2 -Wall -Wextra -Werror -Wpedantic

BUILD_DIR := build
SRC_DIR := src
TEST_DIR := tests

BIN := $(BUILD_DIR)/calcus
TEST_BIN := $(BUILD_DIR)/test_calcus

.PHONY: all test unit acceptance clean

all: $(BIN)

$(BUILD_DIR):
	mkdir -p $(BUILD_DIR)

$(BIN): $(SRC_DIR)/main.cpp $(SRC_DIR)/calcus.cpp $(SRC_DIR)/calcus.hpp | $(BUILD_DIR)
	$(CXX) $(CXXFLAGS) -I$(SRC_DIR) -o $@ $(SRC_DIR)/main.cpp $(SRC_DIR)/calcus.cpp

$(TEST_BIN): $(TEST_DIR)/test_calcus.cpp $(SRC_DIR)/calcus.cpp $(SRC_DIR)/calcus.hpp | $(BUILD_DIR)
	$(CXX) $(CXXFLAGS) -I$(SRC_DIR) -o $@ $(TEST_DIR)/test_calcus.cpp $(SRC_DIR)/calcus.cpp

unit: $(TEST_BIN)
	./$(TEST_BIN)

acceptance: $(BIN)
	python3 ../harness/run_acceptance.py --stage 3 -- ./$(BIN)

test: unit acceptance

clean:
	rm -rf $(BUILD_DIR)
