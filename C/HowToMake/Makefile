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

# src/*.java  --->  build/*.class
CLASS_FILES_IN_BUILD = $(subst ./src/,$(BUILD_DIR)/,$(JAVA_SRC_FILES:.java=.class))

JAVAC = javac
JFLAGS = -Xlint:all -Werror -g -implicit:none -sourcepath src -cp $(BUILD_DIR)

# create a directory  
$(shell mkdir -p $(BUILD_DIR))

# the default target
all: 
	make $(TARGET_EXE)

# generate the target (a wrapper script running "java -cp build Main"),
# which depends on the "build/*.class" files
$(TARGET_EXE):  $(CLASS_FILES_IN_BUILD)
	@printf '#!/bin/sh\nDIR=$$(cd "$$(dirname "$$0")" && pwd)\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	@chmod +x $(TARGET_EXE)

# How to generate a "build/*.class" from a "src/*.java"
# Like the C version (where a *.o conservatively depends on all *.h files),
# we conservatively assume a *.class file depends on all the *.java files,
# because a Java class may use the methods of other classes (e.g., Main uses MyAdd.add()).
# '-sourcepath src' lets javac find the other classes; '-implicit:none' tells javac
# to generate only the *.class file of the given *.java file.
$(BUILD_DIR)/%.class: src/%.java $(JAVA_SRC_FILES)
	@mkdir -p $(shell dirname $@)
	$(JAVAC) $(JFLAGS) -d $(BUILD_DIR) $<

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR) 
	find . -name "*.class" | xargs rm -f
	find . -name "*.o" | xargs rm -f
	find . -name "*.s" | xargs rm -f
	find . -name "*.i" | xargs rm -f
