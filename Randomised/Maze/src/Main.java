import java.io.FileDescriptor;
import java.io.FileOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

public class Main {
    public static void main(String[] args) {
        // print the Unicode arrows in UTF-8, whatever the locale is (like the C version)
        System.setOut(new PrintStream(new FileOutputStream(FileDescriptor.out), true, StandardCharsets.UTF_8));

        // C: srandom(time(NULL));  seeded with the number of seconds since the Epoch
        Maze.srandom(System.currentTimeMillis() / 1000);

        // create a sub-directory 'images' (if it is not present) in the current directory
        Maze.system("mkdir -p images");

        // remove the *.dot and *.png files in the directory 'images'
        Maze.system("rm -f images/*.dot images/*.png");

        Maze.ExploreMaze();

        System.out.printf("After completing the code in Q1-Q5 (Maze.java), please also uncomment line %d in %s:\n\n", (new Throwable().getStackTrace()[0].getLineNumber() + 1), "src/Main.java");
        //Maze.ExploreMazeRandomly();
    }
}
