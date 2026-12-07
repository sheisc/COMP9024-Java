####################################################################################
# How to Use in CSE VLAB
# 
# 1. Test all testcases in tests
#
#   make
#   make compileAll
#   make runAll
#
# 2. Test one testcase
#
#   make 
#   make compileOne SCC_SRC_FILE=tests/Factorial.scc
#   make runOne SCC_SRC_FILE=tests/Factorial.scc
#
# Java port: src/*.java are compiled into build/*.class, and an executable
# wrapper script ./scc (java -cp build Main) is generated.
# gcc is still used to assemble/link the generated code with libs/*.c.
#
####################################################################################


PROJ_ROOT_PATH = $(shell pwd)

JAVA_SRC_FILES = $(shell find ./src -name "*.java")

TARGET_EXE = scc
BUILD_DIR = build
JAVAC = javac
JAVAC_FLAGS = -Xlint:all -Werror -encoding UTF-8

#ALL_SCC_SRC_FILES = $(shell find ./tests -name "*.scc")
#ALL_SCC_SRC_FILES = ./tests/Factorial.scc ./tests/Stack.scc ./tests/BinaryTree.scc ./tests/EnvVars.scc ./tests/MultipleArguments.scc ./tests/DoWhile.scc ./tests/Associativity.scc ./tests/SystemPython3.scc
ALL_SCC_SRC_FILES = ./tests/Factorial.scc ./tests/Stack.scc ./tests/BinaryTree.scc ./tests/EnvVars.scc ./tests/MultipleArguments.scc ./tests/Associativity.scc ./tests/SystemPython3.scc


SCC_SRC_FILE = tests/Factorial.scc

#OBJS        = $(C_SRC:.c=.o)
CC          = gcc -g

all:
	make scc

scc:  $(BUILD_DIR)/Main.class
	@printf '#!/bin/sh\nDIR="$$(cd "$$(dirname "$$0")" && pwd)"\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	chmod +x $(TARGET_EXE)

$(BUILD_DIR)/Main.class: $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JAVAC_FLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)

compileOne: scc
	./scc < ${SCC_SRC_FILE} > ${SCC_SRC_FILE}.s
	@echo "\n\n   x86_64 assembly code generated in ${SCC_SRC_FILE}.s\n\n"
	
runOne: scc
	./scc < ${SCC_SRC_FILE} > ${SCC_SRC_FILE}.s
	$(CC) -no-pie ${SCC_SRC_FILE}.s libs/SccHeap.c libs/SccLib.c -I ${PROJ_ROOT_PATH}/libs -o ${SCC_SRC_FILE}.exe
	${SCC_SRC_FILE}.exe


compileAll: scc
	@for testCase in ${ALL_SCC_SRC_FILES}; do \
		echo "\n\n...... $$testCase .... \n\n"; \
		./scc < $$testCase > $$testCase.s; \
		echo "   x86_64 assembly code generated in $$testCase.s\n"; \
	done

runAll: scc
	@for testCase in ${ALL_SCC_SRC_FILES}; do \
		echo "\n\n...... $$testCase .... \n\n"; \
		./scc < $$testCase > $$testCase.s; \
		$(CC) -no-pie $$testCase.s libs/SccHeap.c libs/SccLib.c -I ${PROJ_ROOT_PATH}/libs -o $$testCase.exe; \
		$$testCase.exe; \
	done
	
# https://gcc.gnu.org/onlinedocs/gcc-4.9.2/gcc/Preprocessor-Options.html	
testHeap:
	$(CC) -D USE_OUR_MALLOC_FREE libs/TestSccHeap.c libs/SccHeap.c -I ${PROJ_ROOT_PATH}/libs -o TestSccHeap
	./TestSccHeap
	
clean:
	rm -f *.o *.scc.s scc TestSccHeap
	rm -rf $(BUILD_DIR)
	make -C tests
	


