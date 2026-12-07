import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/*
    Suppose we execute "./main aa bb cc dd".

    In C, main() receives argc, argv and env:

        int main(int argc, char **argv, char **env)

    Memory Layout (C)
   
    ///////////////// Command Line Arguments ///////////////////////

                 -------------
                     NULL
                  argv[argc-1]    ---------->  "dd"

                    ....

                    argv[1]       ---------->  "aa"
    argv  ------>   argv[0]       ---------->  "./main"
                  -------------     
    char **       array of (char *)
                 
    ///////////////// Environment Variables ///////////////////////

                 -------------
                     NULL
                     ...         ---------->  "...=....."

                     ...

                    env[1]       ---------->  "...=....."
    env  ------>    env[0]       ---------->  "SHELL=/bin/bash"
                  -------------     
    char **       array of (char *)                 

    Java port:
        In Java, args[] does NOT contain the program name (C's argv[0]).
        The wrapper script ./main exports its own path in the environment variable
        COMP9024_ARGV0, which we use as argv[0] (falling back to "Main").
        The environment is read from /proc/self/environ (same order as C's env[]); note that
        the /bin/sh wrapper may add variables such as PWD.
  */
public class Main {
    /*
        C's env[]: "NAME=value" strings in their original order.
        On Linux we read /proc/self/environ (NUL-separated, same order as C's env[]);
        elsewhere we fall back to System.getenv() (unspecified order).
     */
    private static List<String> environ() {
        List<String> env = new ArrayList<>();
        try {
            byte[] bytes = Files.readAllBytes(Path.of("/proc/self/environ"));
            for (String s : new String(bytes, StandardCharsets.UTF_8).split("\0")) {
                if (!s.isEmpty()) {
                    env.add(s);
                }
            }
        } catch (IOException e) {
            for (Map.Entry<String, String> kv : System.getenv().entrySet()) {
                env.add(kv.getKey() + "=" + kv.getValue());
            }
        }
        return env;
    }

    public static void main(String[] args) {
        // build C's argv[]: argv[0] is the program name
        List<String> argv = new ArrayList<>();
        String argv0 = System.getenv("COMP9024_ARGV0");
        argv.add(argv0 != null ? argv0 : "Main");
        argv.addAll(List.of(args));
        int argc = argv.size();

        System.out.printf("\n\n*************** COMP9024 TestEnvironment() ***************\n\n");

        // print the command-line arguments
        System.out.printf("\n");
        System.out.printf("argc = %d\n\n", argc);
        for (int i = 0; i < argc; i++) {
            System.out.printf("argv[%d] = %s\n", i, argv.get(i));
        }

        // print the command-line arguments in another way
        System.out.printf("\n");
        for (String s : argv) {
            System.out.printf("%s\n", s);
        }

        // print all the environment variables (passed to this program by the shell)
        System.out.printf("\n\n");
        for (String s : environ()) {
            if (s.startsWith("COMP9024_ARGV0=")) {
                continue;   // set by our wrapper script ./main, not by the shell
            }
            System.out.printf("%s\n", s);
        }

        //
        System.out.printf("\n");
        String name = System.getenv("HOME");
        String shell = System.getenv("SHELL");
        if ((name != null) && shell != null) {
            System.out.printf("Your HOME directory is %s.\nYour SHELL is %s.\n", name, shell);
        }
    }
}
