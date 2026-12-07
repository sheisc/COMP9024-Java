/*
    Diagnostic messages (the Java counterpart of error.h and error.c).

    Note: this class shadows java.lang.Error inside the default package, to mirror error.c.
 */
public class Error {
    // A static field's default value is 0.
    public static int ErrorCount;

    /*
        Generate diagnostic messages as follows:

        Reported by (./src/Stmt.java, 341):   ";" expected in the input file (stdin, 8).

        Reported by (./src/Stmt.java, 341):   ";" expected in the input file (tests/Demo.scc, 8).

        C passes __FILE__ and __LINE__ explicitly; in Java we take the source file and line of
        the caller from the call stack (via StackWalker) instead.
        Like exit(-1) in C, the output streams are flushed and scc exits with status 255.
     */
    public static void Error(String format, Object... args) {
        StackWalker.StackFrame caller = StackWalker.getInstance()
                .walk(frames -> frames.skip(1).findFirst()).orElseThrow();
        DoError(caller.getFileName(), caller.getLineNumber(), format, args);
    }

    public static void DoError(String sccFile, int sccLine, String format, Object... args) {
        Lex.SccIOFileInfo fileInfo = Lex.GetSccIOFileInfo();

        ErrorCount++;

        StringBuilder sb = new StringBuilder();
        sb.append(String.format("Reported by (./src/%s, %d):   ", sccFile, sccLine));
        sb.append(String.format(format, args));
        if (fileInfo.curLine > 0) {
            sb.append(String.format(" in the input file (%s, %d).\n",
                                    fileInfo.inputFileName, fileInfo.curLine));
        }
        Main.stderr.print(sb);
        Main.stderr.flush();
        Main.exit(-1);
    }
}
