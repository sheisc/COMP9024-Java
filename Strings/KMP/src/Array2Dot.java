import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/**
 * Array2Dot (for visualizing the algorithm).
 *
 * Java port of Array2Dot.c/Array2Dot.h.
 */
public final class Array2Dot {

    private Array2Dot() {
    }

    ////////////////////////////// Array2Dot (for visualizing the algorithm) ///////////////////////////////////////
    private static final int ROWS = 1;

    private static void printHtmlTable(PrintWriter dotFile,
                                       long[] lppsArr, String pattern, long m, String text, long n,
                                       long indexPat, long indexTxt) {
        dotFile.printf("<table border=\"0\" cellborder=\"1\" cellspacing=\"0\" cellpadding=\"0\"> \n");

        long startTxt = indexTxt - indexPat;

        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">m=%d, n=%d</td> \n", m, n);
        dotFile.printf("</tr> \n");

        // text
        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">index i</td> \n");
        for (long i = 0; i < n; i++) {
            dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">%d</td> \n", i);
        }
        dotFile.printf("</tr> \n");
        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">text[%d]</td> \n", indexTxt);
        for (long i = 0; i < n; i++) {
            if (i >= startTxt && i < indexTxt) {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"yellow\">%c</td> \n", text.charAt((int) i));
            } else if (i == indexTxt && indexPat != m) {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"green\">%c</td> \n", text.charAt((int) i));
            } else {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">%c</td> \n", text.charAt((int) i));
            }
        }
        dotFile.printf("</tr> \n");

        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">i=%d, j=%d</td> \n", indexTxt, indexPat);
        dotFile.printf("</tr> \n");

        // pattern
        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">pattern[%d]</td> \n", indexPat);

        long len = n;
        if (startTxt + m  > n) {
            len = startTxt + m;
        }

        for (long i = 0; i < len; i++) {
            if (i < startTxt) {
                dotFile.printf("<td border=\"0\" width=\"30\" height=\"30\" bgcolor=\"white\"> </td> \n");
            } else if (i - startTxt < m) {
                if (i >= startTxt && i < indexTxt) {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"yellow\">%c</td> \n", pattern.charAt((int) (i - startTxt)));
                } else if (i == indexTxt) {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"green\">%c</td> \n", pattern.charAt((int) (i - startTxt)));
                } else if (i - startTxt < m) {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">%c</td> \n", pattern.charAt((int) (i - startTxt)));
                }
            } else {
                dotFile.printf("<td border=\"0\" width=\"30\" height=\"30\" bgcolor=\"white\"> </td> \n");
            }
        }
        dotFile.printf("</tr> \n");

        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">index j</td> \n");
        for (long i = 0; i < len; i++) {
            if (i < startTxt || i >= startTxt + m) {
                dotFile.printf("<td border=\"0\" width=\"30\" height=\"30\" bgcolor=\"white\"> </td> \n");
            } else {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">%d</td> \n", i-startTxt);
            }
        }
        dotFile.printf("</tr> \n");

        // lppsArr
        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"gray\"> lppsArr </td> \n");
        for (long i = 0; i < len; i++) {
            if (i < startTxt) {
                dotFile.printf("<td border=\"0\" width=\"30\" height=\"30\" bgcolor=\"white\"> </td> \n");
            } else if (i - startTxt < m) {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"gray\">%d</td> \n", lppsArr[(int) (i - startTxt)]);
            } else {
                dotFile.printf("<td  border=\"0\"  width=\"30\" height=\"30\" bgcolor=\"white\"> </td> \n");
            }
        }

        dotFile.printf("</tr> \n");

        dotFile.printf("</table> \n");
    }

    /*
        Dot Files
     */
    public static void array2Dot(String filePath, String graphName,
                                 long[] lppsArr, String pattern, long m, String text, long n,
                                 long indexPat, long indexTxt) {
        try (PrintWriter dotFile = new PrintWriter(filePath, "UTF-8")) {
            dotFile.printf("digraph %s { \n", graphName);
            dotFile.printf("Array [shape=none, margin=0, label=< \n");

            printHtmlTable(dotFile,
                           lppsArr, pattern, m, text, n,
                           indexPat, indexTxt);

            dotFile.printf("  >]; \n");
            dotFile.printf("} \n");
        } catch (FileNotFoundException | java.io.UnsupportedEncodingException e) {
            // like C's "if (dotFile)": silently skip when the file cannot be opened
        }
    }

    public static void arrayGenOneImage(String graphName, String fileName, long seqNo,
                                        long[] lppsArr, String pattern, long m, String text, long n,
                                        long indexPat, long indexTxt) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        array2Dot(dotFileName, graphName,
                  lppsArr, pattern, m, text, n,
                  indexPat, indexTxt);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    /**
     * Emulates C's system(): runs the command with /bin/sh -c and waits for it.
     */
    public static int system(String command) {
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
