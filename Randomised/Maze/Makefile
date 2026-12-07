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

# the extra programs (CounterLock.java, CounterNoLock.java, AccessImage.java and ASLR.java),
# each with its own main(), compiled into $(BUILD_DIR)/extra and run via a wrapper script
EXTRA_EXES = CounterLock CounterNoLock AccessImage ASLR
EXTRA_BUILD_DIR = $(BUILD_DIR)/extra

# the default target
all: 
	$(MAKE) $(TARGET_EXE)
	$(MAKE) $(EXTRA_EXES)

$(EXTRA_EXES): %: %.java
	@mkdir -p $(EXTRA_BUILD_DIR)
	$(JAVAC) $(JAVAC_FLAGS) -d $(EXTRA_BUILD_DIR) $<
	@printf '#!/bin/sh\nDIR="$$(cd "$$(dirname "$$0")" && pwd)"\nexec java -cp "$$DIR/$(EXTRA_BUILD_DIR)" $@ "$$@"\n' > $@
	chmod +x $@

# generate the target, which depends on the "build/*.class" files
$(TARGET_EXE): $(BUILD_DIR)/Main.class
	@printf '#!/bin/sh\nDIR="$$(cd "$$(dirname "$$0")" && pwd)"\nexec java -cp "$$DIR/$(BUILD_DIR)" Main "$$@"\n' > $(TARGET_EXE)
	chmod +x $(TARGET_EXE)

# How to generate "build/*.class" from "src/*.java"
$(BUILD_DIR)/Main.class: $(JAVA_SRC_FILES)
	@mkdir -p $(BUILD_DIR)
	$(JAVAC) $(JAVAC_FLAGS) -d $(BUILD_DIR) $(JAVA_SRC_FILES)

game:
	python3 MineSweeper.py

# clean all the files generated	
clean:
	rm -rf $(TARGET_EXE) $(EXTRA_EXES) $(BUILD_DIR) $(TARGET_EXE).gif
	find . -name "*.class" | xargs rm -f
	find ./images -name "*.dot" | xargs rm -f

view:
	find ./images -name "*.png" | sort | xargs feh -g 720x540 &

normalize:
	find ./images -name "*.png" | xargs -I {} convert -resize 720x540\> -gravity center -background white {} {}
	
animation:	
	convert -extent 720x540 -gravity center -background white -delay 30 -loop 0 images/*.png $(TARGET_EXE).gif

.PHONY: all clean view normalize animation game
