import java.io.IOException;

/*
    A tiny helper emulating C's system() from <stdlib.h>.

    system(command) runs "/bin/sh -c command" in a child process (fork() + exec() on Linux)
    and waits for it. Here we use ProcessBuilder, sharing our stdin/stdout/stderr.
 */
public class Sys {
    static int system(String command) {
        // flush our own buffered output first, as the child writes to the same stdout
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
}
