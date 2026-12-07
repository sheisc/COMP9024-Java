####################################################################################
# 				How to Use
# 
# (1) Build the project
#   make
# (2) Run the executable
#   ./main
# (3) Clean the project
#   make clean
#
# If you want to know more about makefile, please refer to:
#
#    https://www.gnu.org/software/make/manual/html_node/Rule-Syntax.html
#
# Java port: the *.java files are in the src directory.
# 'make' compiles them into build/*.class and creates a wrapper script ./main,
# so that 'make && ./main' works just like the C version.
#
#                                                                 COMP9024
####################################################################################
PROJ_ROOT_PATH = $(shell pwd)

TARGET_EXE = main
BUILD_DIR = build

JAVA_SRC_FILES = $(shell find ./src -name "*.java")

JAVAC = javac
JFLAGS = -Xlint:all -Werror -g

# the default target
all: $(TARGET_EXE)

# compile src/*.java into build/*.class and generate the wrapper script ./main
$(TARGET_EXE): $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JFLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)
	@printf '#!/bin/sh\nDIR=$$(cd "$$(dirname "$$0")" && pwd)\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	@chmod +x $(TARGET_EXE)

run: $(TARGET_EXE)
	./$(TARGET_EXE)

view:
	find ./images -name "*.png" | sort | xargs feh -g 1024x768 &

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR) 
	find . -name "*.class" | xargs rm -f
	find ./images -name "*.dot" | xargs rm -f

.PHONY: all run view clean
