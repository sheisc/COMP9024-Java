####################################################################################
# 				How to Use  (Java port)
# 
# (1) Build the project
#   make
# (2) Run the program
#   ./main
# (3) Clean the project
#   make clean
#
# If you want to know more about makefile, please refer to:
#
#    https://www.gnu.org/software/make/manual/html_node/Rule-Syntax.html
#
# You can reuse this Makefile in different assignments/projects in COMP9024.
# To be simple, please put your *.java files in the src directory.
#
# 'make' compiles src/*.java into build/*.class and generates a small shell
# script './main' which runs "java -cp build Main".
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

# compile all the src/*.java into build/*.class, and generate the wrapper script
$(TARGET_EXE): $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JFLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)
	@printf '#!/bin/sh\nDIR=$$(cd "$$(dirname "$$0")" && pwd)\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	@chmod +x $(TARGET_EXE)
view:
	find ./images -name "*.png" | sort | xargs feh -F  &

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR) 
	find . -name "*.class" | xargs rm -f
