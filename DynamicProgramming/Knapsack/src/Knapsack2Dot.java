import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of Knapsack2Dot.c / Knapsack2Dot.h (for visualizing the algorithm).
 */
public class Knapsack2Dot {

    ////////////////////////////// Knapsack2Dot (for visualizing the algorithm) ///////////////////////////////////////
    private static boolean IsInChoiceDag(Knapsack.KnapsackInfo pKnapsack, long row, long col) {
        return Knapsack.DpTableElementVisited(pKnapsack, row, col) != 0;
    }

    private static void PrintHtmlTable(PrintWriter dotFile, Knapsack.KnapsackInfo pKnapsack) {
        dotFile.printf("<table border=\"0\" cellborder=\"1\" cellspacing=\"0\" cellpadding=\"0\"> \n");

        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">weights</td> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">values</td> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">items/capacity</td> \n");

        for (long j = 0; j <= pKnapsack.capacity; j++) {
            dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"gray\">%d</td> \n", j);
        }
        dotFile.printf("</tr> \n");

        for (long i = 0; i <= pKnapsack.numOfItems; i++) {
            dotFile.printf("<tr> \n");
            if (i != 0) {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">%d</td> \n", Knapsack.ItemWeight(pKnapsack, i));
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">%d</td> \n", Knapsack.ItemValue(pKnapsack, i));
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"gray\">%d</td> \n", i);
            } else {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\"> </td> \n");
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\"> </td> \n");
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"gray\"> 0 </td> \n");
            }
            for (long j = 0; j <= pKnapsack.capacity; j++) {
                if (IsInChoiceDag(pKnapsack, i, j)) {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"green\">%d</td> \n", Knapsack.DpTableElement(pKnapsack, i, j));
                } else {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\">%d</td> \n", Knapsack.DpTableElement(pKnapsack, i, j));
                }
            }
            dotFile.printf("</tr> \n");
        }

        dotFile.printf("</table> \n");
    }

    private static void PrintChoiceDagInDot(PrintWriter dotFile, Knapsack.KnapsackInfo pKnapsack, long row, long col) {
        if (Knapsack.DpTableElementVisited(pKnapsack, row, col) != 0) {
            return;
        }
        Knapsack.SetDpTableElementVisited(pKnapsack, row, col, 1);
        if (row == 0) {
            // leaf node
            return;
        } else {
            if (col < Knapsack.ItemWeight(pKnapsack, row)) {
                // Add edge (row, col) --> (row - 1, col)
                if (Knapsack.DpTableElement(pKnapsack, row - 1, col) > 0) {
                    dotFile.printf("\"(%d,%d)\" -> {\"(%d,%d)\"} \n",
                                   row, col, row - 1, col);
                }
            } else {
                long k = col - Knapsack.ItemWeight(pKnapsack, row);
                long included = Knapsack.ItemValue(pKnapsack, row) + Knapsack.DpTableElement(pKnapsack, row - 1, k);
                long excluded = Knapsack.DpTableElement(pKnapsack, row - 1, col);
                // Add edge (row, col) --> (row, k)
                if (included >= excluded && included > 0) {
                    dotFile.printf("\"(%d,%d)\" -> {\"(%d,%d)\"} [label=\"%d\"]\n",
                                   row, col, row - 1, k, Knapsack.ItemValue(pKnapsack, row));
                    PrintChoiceDagInDot(dotFile, pKnapsack, row - 1, k);
                }
                // Add edge (row, col) --> (row - 1, col)
                if (included <= excluded && excluded > 0) {
                    dotFile.printf("\"(%d,%d)\" -> {\"(%d,%d)\"} \n",
                                   row, col, row - 1, col);
                    PrintChoiceDagInDot(dotFile, pKnapsack, row - 1, col);
                }
            }
        }
    }

    /*
        Dot Files
     */
    public static void Knapsack2Dot(String filePath, String graphName, Knapsack.KnapsackInfo pKnapsack, long row, long col) {
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s { \n", graphName);

            // dag
            dotFile.printf("rankdir=\"LR\"\n");
            for (long i = 0; i <= pKnapsack.numOfItems; i++) {
                for (long j = 0; j <= pKnapsack.capacity; j++) {
                    Knapsack.SetDpTableElementVisited(pKnapsack, i, j, 0);
                }
            }
            PrintChoiceDagInDot(dotFile, pKnapsack, row, col);

            // table
            dotFile.printf("Array [shape=none, margin=0, label=< \n");
            PrintHtmlTable(dotFile, pKnapsack);
            dotFile.printf("  >]; \n");

            dotFile.printf("} \n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: silently skip
        }
    }

    public static void KnapsackGenOneImage(String graphName, String fileName, long seqNo, Knapsack.KnapsackInfo pKnapsack, long n, long capacity) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Knapsack2Dot(dotFileName, graphName, pKnapsack, n, capacity);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    // C's system(): run the command via "/bin/sh -c" and wait for it
    public static int system(String command) {
        try {
            System.out.flush();
            return new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start().waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }
}
