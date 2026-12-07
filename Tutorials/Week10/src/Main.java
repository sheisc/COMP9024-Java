import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        // Like C, always write the Unicode arrows as UTF-8 bytes, whatever the locale is.
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        // srandom(time(NULL)) in C
        Maze.srandom(System.currentTimeMillis() / 1000);

        // create a sub-directory 'images' (if it is not present) in the current directory
        Sys.system("mkdir -p images");

        // remove the *.dot and *.png files in the directory 'images'
        Sys.system("rm -f images/*.dot images/*.png");

        Maze.ExploreMaze();

        // (__LINE__ + 1) and __FILE__ in C: the current line number + 1 and the source file name
        System.out.printf("After completing the code in Q1-Q5 (Maze.java), please also uncomment line %d in %s:\n\n", (new Throwable().getStackTrace()[0].getLineNumber() + 1), "src/" + new Throwable().getStackTrace()[0].getFileName());
        //Maze.ExploreMazeRandomly();
    }
}
