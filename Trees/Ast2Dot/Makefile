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
# Java port: the sources are in src/*.java; the classes go to build/,
# and ./main is a small shell wrapper that runs "java -cp build Main".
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

# compile all the *.java files and generate the wrapper script
$(TARGET_EXE): $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JFLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)
	@printf '#!/bin/sh\nDIR=$$(cd "$$(dirname "$$0")" && pwd)\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	@chmod +x $(TARGET_EXE)

run: $(TARGET_EXE)
	./$(TARGET_EXE)

view:
	find ./images -name "*.png" | sort | xargs feh -g 1024x768  &

normalize:
	find ./images -name "*.png" | xargs -I {} convert -resize 1024x768\> -gravity center -background white {} {}

animation:
	convert -extent 1024x768 -gravity center -background white -delay 50 -loop 0 images/*.png $(TARGET_EXE).gif

# clean all the files generated
clean:
	rm -rf $(TARGET_EXE) $(BUILD_DIR) $(TARGET_EXE).gif
	find . -name "*.class" | xargs rm -f
	find ./images -name "*.dot" | xargs rm -f
