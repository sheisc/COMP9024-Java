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
# Java port: src/*.java are compiled into build/*.class, and an executable
# wrapper script ./main (java -cp build Main) is generated.
#
#                                                                 COMP9024
####################################################################################
PROJ_ROOT_PATH = $(shell pwd)

TARGET_EXE = main
BUILD_DIR = build

JAVA_SRC_FILES = $(shell find ./src -name "*.java")

JAVAC = javac
JAVAC_FLAGS = -Xlint:all -Werror -encoding UTF-8

# the default target
all: 
	$(MAKE) $(TARGET_EXE)

# generate the target, which depends on the "build/*.class" files
$(TARGET_EXE): $(BUILD_DIR)/Main.class
	@printf '#!/bin/sh\nDIR="$$(cd "$$(dirname "$$0")" && pwd)"\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	chmod +x $(TARGET_EXE)

# How to generate "build/*.class" from "src/*.java"
$(BUILD_DIR)/Main.class: $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JAVAC_FLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)

view:
	find ./images -name "*.png" | sort | xargs feh -g 1280x720  &

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR)
	find . -name "*.class" | xargs rm -f
	find ./images -name "*.dot" | xargs rm -f
