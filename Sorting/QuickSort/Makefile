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
# Java port: please put your *.java files in the src directory.
# "make" compiles them into build/ and generates a wrapper script ./main,
# so that "make && ./main" works like the C version.
#
#                                                                 COMP9024
####################################################################################
PROJ_ROOT_PATH = $(shell pwd)

TARGET_EXE = main
BUILD_DIR = build

JAVA_SRC_FILES = $(shell find ./src -name "*.java")

JAVAC = javac
JFLAGS = -Xlint:all -Werror

# the default target
all: $(TARGET_EXE)

# compile src/*.java into build/*.class, and generate the wrapper script
# (java -ea enables assert, like the C build without -DNDEBUG)
$(TARGET_EXE): $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JFLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)
	@echo '#!/bin/sh' > $(TARGET_EXE)
	@echo 'DIR=$$(cd "$$(dirname "$$0")" && pwd)' >> $(TARGET_EXE)
	@echo 'exec java -ea -cp "$$DIR/$(BUILD_DIR)" Main "$$@"' >> $(TARGET_EXE)
	@chmod +x $(TARGET_EXE)

view:
	find ./images -name "*.png" | sort | xargs feh -g 1024x768  &

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR) 
	find . -name "*.class" | xargs rm -f
	find ./images -name "*.dot" | xargs rm -f
