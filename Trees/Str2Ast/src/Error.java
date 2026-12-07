/*
    Java port of error.h / error.c
 */
public class Error {

    // Print an error message to stderr and terminate the program (like C's exit(-1))
    public static void Error(String format, Object... args) {
        System.out.flush();
        System.err.printf(format, args);
        System.err.printf("\n");
        System.exit(-1);
    }
}
