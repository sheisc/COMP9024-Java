/*
    Java port of error.c

    Note: this class (in the default package) shadows java.lang.Error inside this project.
 */
public class Error {
    // Print the error message on stderr and exit(-1), as in C
    static void Error(String format, Object... args) {
        System.out.flush();
        System.err.print(String.format(format, args));
        System.err.print("\n");
        System.err.flush();
        System.exit(-1);
    }
}
