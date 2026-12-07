import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of Array2Dot.c / Array2Dot.h (RadixSort version)
 */
public final class Array2Dot {

    private Array2Dot() {
    }

    ////////////////////////////// Array2Dot (for visualizing the algorithm) ///////////////////////////////////////

    private static void PrintHtmlTable(PrintWriter dotFile, RadixSort.RadixInfo pRadixInfo) {
        dotFile.printf("<table border=\"0\" cellborder=\"1\" cellspacing=\"0\" cellpadding=\"0\"> \n");
        for (int r = 0; r < RadixSort.DEFAULT_RADIX; r++) {
            dotFile.printf("<tr> \n");
            // radix
            dotFile.printf("<td width=\"50\" height=\"50\" bgcolor=\"green\">r=%d</td> \n", r);
            // put elements with the same radix in the same row
            for (int c = 0; c < pRadixInfo.arr[r].count; c++) {
                dotFile.printf("<td width=\"50\" height=\"50\" bgcolor=\"white\">%d</td> \n",
                               pRadixInfo.arr[r].elements[c]);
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
                                 RadixSort.RadixInfo radixArr) {
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s { \n", graphName);
            dotFile.printf("Array [shape=none, margin=0, label=< \n");

            PrintHtmlTable(dotFile, radixArr);

            dotFile.printf("  >]; \n");
            dotFile.printf("} \n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    public static void ArrayGenOneImage(String graphName, String fileName, long seqNo,
                                        RadixSort.RadixInfo radixArr) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Array2Dot(dotFileName, graphName, radixArr);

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
