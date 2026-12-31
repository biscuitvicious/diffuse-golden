CC ?= cc
CFLAGS ?= -std=c11 -O2 -Wall -Wextra -Werror -Wpedantic
LDLIBS := -lm

BUILD_DIR := build
OBJ_DIR := $(BUILD_DIR)/obj
SRC_DIR := src
TEST_DIR := tests

LIB_SRCS := \
	$(SRC_DIR)/complex_math.c \
	$(SRC_DIR)/lexer.c \
	$(SRC_DIR)/parser.c \
	$(SRC_DIR)/eval.c \
	$(SRC_DIR)/format.c

LIB_OBJS := $(patsubst $(SRC_DIR)/%.c,$(OBJ_DIR)/%.o,$(LIB_SRCS))
MAIN_OBJ := $(OBJ_DIR)/main.o
TEST_OBJ := $(OBJ_DIR)/test_calcus.o

BIN := $(BUILD_DIR)/calcus
TEST_BIN := $(BUILD_DIR)/test_calcus

.PHONY: all test unit acceptance clean

all: $(BIN)

$(OBJ_DIR):
	mkdir -p $(OBJ_DIR)

$(OBJ_DIR)/%.o: $(SRC_DIR)/%.c $(SRC_DIR)/calcus.h $(SRC_DIR)/complex_math.h $(SRC_DIR)/lexer.h $(SRC_DIR)/parser.h | $(OBJ_DIR)
	$(CC) $(CFLAGS) -I$(SRC_DIR) -c -o $@ $<

$(TEST_OBJ): $(TEST_DIR)/test_calcus.c $(SRC_DIR)/calcus.h $(SRC_DIR)/complex_math.h | $(OBJ_DIR)
	$(CC) $(CFLAGS) -I$(SRC_DIR) -c -o $@ $<

$(BIN): $(MAIN_OBJ) $(LIB_OBJS)
	$(CC) $(CFLAGS) -o $@ $(MAIN_OBJ) $(LIB_OBJS) $(LDLIBS)

$(TEST_BIN): $(TEST_OBJ) $(LIB_OBJS)
	$(CC) $(CFLAGS) -o $@ $(TEST_OBJ) $(LIB_OBJS) $(LDLIBS)

unit: $(TEST_BIN)
	./$(TEST_BIN)

acceptance: $(BIN)
	python3 ../harness/run_acceptance.py --stage 5 -- ./$(BIN)

test: unit acceptance

clean:
	rm -rf $(BUILD_DIR)
