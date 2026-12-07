####################################################################################
# 				How to Use
# 
# (1) Build the project
#   make
# (2) Run the program
#   ./main
# (3) Clean the project
#   make clean
#
# 'make' compiles src/*.java into build/ and creates the wrapper script ./main,
# which runs 'java -ea -cp build Main' (-ea: enable assert, like assert() in C).
#
#                                                                 COMP9024
####################################################################################
PROJ_ROOT_PATH = $(shell pwd)

TARGET_EXE = main
BUILD_DIR = build

JAVA_SRC_FILES = $(shell find ./src -name "*.java")

JAVAC = javac
JAVAC_FLAGS = -Xlint:all -Werror

# the default target
all: $(TARGET_EXE)

# compile all the *.java files and generate the wrapper script
$(TARGET_EXE): $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JAVAC_FLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)
	@printf '#!/bin/sh\nDIR="$$(cd "$$(dirname "$$0")" && pwd)"\nexec java -ea -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	@chmod +x $(TARGET_EXE)

view:
	find ./images -name "*.png" | sort | xargs feh --scale-down -g 1024x768  &	

normalize:
	find ./images -name "*.png" | xargs -I {} convert -resize 1024x768\> -gravity center -background white {} {}
	
animation:	
	convert -extent 1024x768 -gravity center -background white -delay 200 -loop 0 images/*.png $(TARGET_EXE).gif

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR) $(TARGET_EXE).gif
	find ./images -name "*.dot" | xargs rm -f
