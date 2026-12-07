####################################################################################
# 				How to Use  (Java port)
# 
# (1) Build the project
#   make
# (2) Run the program (./main is a small wrapper script around 'java -cp build Main')
#   ./main
# (3) Clean the project
#   make clean
#
# If you want to know more about makefile, please refer to:
#
#    https://www.gnu.org/software/make/manual/html_node/Rule-Syntax.html
#
# To be simple, please put your *.java files in the src directory (default package).
#
#                                                                 COMP9024
####################################################################################
PROJ_ROOT_PATH = $(shell pwd)

TARGET_EXE = main
BUILD_DIR = build

JAVA_SRC_FILES = $(shell find ./src -name "*.java")

JAVAC = javac
JFLAGS = -Xlint:all -d $(BUILD_DIR)

# the default target
all: $(TARGET_EXE)

# compile all src/*.java into build/*.class, then generate the wrapper script ./main
$(TARGET_EXE): $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JFLAGS) $(JAVA_SRC_FILES)
	@printf '#!/bin/sh\nDIR=$$(cd "$$(dirname "$$0")" && pwd)\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	@chmod +x $(TARGET_EXE)

view:
	find ./images -name "*.png" | sort | xargs feh -g 1280x720  &

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR)
	find . -name "*.class" | xargs rm -f
	find ./images -name "*.dot" | xargs rm -f

.PHONY: all clean view
