import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;

/*
    In the command line:
    $ man fgets

    //////////////////////////////////////////////////////////////////////////
    char *fgets(char *s, int size, FILE *stream);
    DESCRIPTION
    fgets()  reads in at most one less than size characters from stream and
    stores them into the buffer pointed to by s.  Reading  stops  after  an
    EOF  or a newline.  If a newline is read, it is stored into the buffer.
    A terminating null byte ('\0') is stored after the  last  character  in
    the buffer.
    /////////////////////////////////////////////////////////////////////////

    $ man system

    int system(const char *command);
    The  system()  library  function uses fork() to create a child process
    that executes the shell command specified in command using execl()  as
    follows:
        execl("/bin/sh", "sh", "-c", command, (char *) NULL);
    system() returns after the command has been completed.

    Java port:
        Java has no fork()/execl()/waitpid(). We use java.lang.ProcessBuilder:
          - system(command)   -->  new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start().waitFor()
          - fork() + execlp() -->  new ProcessBuilder(command).inheritIO().start(), and
            waitpid()         -->  Process.waitFor()
 */
public class Main {
    static final int MAX_LINE_LENGTH = 1024;

    // #if 1 in the C version: true selects the system()-based shell,
    // false selects the fork()/execlp()-based shell (#else part).
    static final boolean USE_SYSTEM = true;

    static String commandBuf;

    /*
        fgets(): read at most (size - 1) characters; stop after EOF or a newline
        (the newline is kept). Returns null on EOF when nothing has been read.
        We read System.in byte by byte, so that the child processes can read the rest of stdin.
     */
    static String fgets(int size, InputStream in) throws IOException {
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        while (buf.size() < size - 1) {
            int c = in.read();
            if (c < 0) {
                break;
            }
            buf.write(c);
            if (c == '\n') {
                break;
            }
        }
        if (buf.size() == 0) {
            return null;
        }
        return buf.toString();
    }

    /*
        int system(const char *command);
     */
    static int system(String command) {
        // System.out is buffered in Java; flush it before the child writes to the same terminal
        System.out.flush();
        try {
            Process p = new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    static void mainWithSystem() throws IOException {
        System.out.printf("#############################   Simple Shell  ############################\n");
        System.out.printf("Press ctrl+c to exit.\n\n");
        //print prompt
        System.out.printf("%% ");
        System.out.flush();
        while ((commandBuf = fgets(MAX_LINE_LENGTH, System.in)) != null) {
            // replace newline with null
            if (commandBuf.endsWith("\n")) {
                commandBuf = commandBuf.substring(0, commandBuf.length() - 1);
            }
            // On Linux: fork() + execl()
            system(commandBuf);
            System.out.printf("%% ");
            System.out.flush();
        }
    }

    static void mainWithForkExec() throws IOException {
        System.out.printf("#############################   Simple Shell  ############################\n");
        System.out.printf("Only supporting commands without any arguments: python3, who, pwd, ls, ...\n");
        System.out.printf("Press ctrl+c to exit.\n\n");
        // print prompt
        System.out.printf("%% ");
        System.out.flush();
        while ((commandBuf = fgets(MAX_LINE_LENGTH, System.in)) != null) {
            // replace newline with null
            if (commandBuf.endsWith("\n")) {
                commandBuf = commandBuf.substring(0, commandBuf.length() - 1);
            }

            Process child;
            try {
                // fork() + execlp(commandBuf, commandBuf, (char *)0) in C;
                // the command is searched in PATH, without any arguments.
                child = new ProcessBuilder(commandBuf).inheritIO().start();
            } catch (IOException | IllegalArgumentException e) {
                // in C, the child process prints this message and calls exit(127)
                System.err.printf("couldn't execute: %s\n", commandBuf);
                child = null;
            }
            if (child != null) { // parent process
                try {
                    child.waitFor();     // waitpid(pid, &status, 0)
                } catch (InterruptedException e) {
                    System.err.printf("waitpid error\n");
                    Thread.currentThread().interrupt();
                }
            }
            System.out.printf("%% ");
            System.out.flush();
        }
    }

    public static void main(String[] args) throws IOException {
        if (USE_SYSTEM) {
            mainWithSystem();
        } else {
            mainWithForkExec();
        }
    }
}
