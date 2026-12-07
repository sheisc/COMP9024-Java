import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of Array2Dot.c / Array2Dot.h

    In C, "typedef long ArrayElementTy;" is used for array elements.
    In Java, the elements are simply stored in a long[] (ArrayElementTy == long).
 */
public final class Array2Dot {

    private static final int ROWS = 1;

    private Array2Dot() {
    }

    ////////////////////////////// Array2Dot (for visualizing the algorithm) ///////////////////////////////////////
    /*
        For the n elements arr[0],  ...,  arr[n-1]:

        Highlight the elements arr[left], arr[left+1], ..., arr[right]

        Highlight a special element arr[index]
     */
    private static void PrintHtmlTable(PrintWriter dotFile, long[] arr, long n, long left, long right, long index) {
        dotFile.printf("<table border=\"0\" cellborder=\"1\" cellspacing=\"0\" cellpadding=\"0\"> \n");
        for (long r = 0; r < ROWS; r++) {
            dotFile.printf("<tr> \n");
            for (long c = 0; c < n; c++) {
                if (c == index) {
                    dotFile.printf("<td width=\"80\" height=\"80\" bgcolor=\"green\">[%d]=%d</td> \n", c, arr[(int) c]);
                } else if (c >= left && c <= right) {
                    dotFile.printf("<td width=\"80\" height=\"80\" bgcolor=\"yellow\">[%d]=%d</td> \n", c, arr[(int) c]);
                } else {
                    dotFile.printf("<td width=\"80\" height=\"80\" bgcolor=\"white\">[%d]=%d</td> \n", c, arr[(int) c]);
                }
            }
            dotFile.printf("</tr> \n");
        }
        dotFile.printf("</table> \n");
    }

    /*
        Dot Files
     */
    public static void Array2Dot(String filePath,
                                 String graphName,
                                 long[] arr, long n, long left, long right, long index) {
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s { \n", graphName);
            dotFile.printf("Array [shape=none, margin=0, label=< \n");

            PrintHtmlTable(dotFile, arr, n, left, right, index);

            dotFile.printf("  >]; \n");
            dotFile.printf("} \n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    public static void ArrayGenOneImage(String graphName, String fileName, long seqNo,
                                        long[] arr, long n, long left, long right, long index) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Array2Dot(dotFileName, graphName, arr, n, left, right, index);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (like system() in C)
        system(command);
    }

    /*
        A stand-in for C's system(): run the command via /bin/sh and wait for it.
     */
    static int system(String command) {
        try {
            Process p = new ProcessBuilder("sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }
}
