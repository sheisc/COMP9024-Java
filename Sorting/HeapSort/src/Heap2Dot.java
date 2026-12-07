import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of Heap2Dot.c / Heap2Dot.h

    In C, "typedef long ArrayElementTy;" is used; here the heap is a long[].

    The C version names each node in the dot file by its address "%p" (ptr + i).
    Java has no pointers, so a FAKE address is used as a stand-in:
        fakeBase + i * sizeof(long),  where fakeBase is derived from System.identityHashCode(arr).
    The node names therefore differ from the C output, but the generated graph is the same.
 */
public final class Heap2Dot {

    private static final long SIZE_OF_LONG = 8;

    private Heap2Dot() {
    }

    // A stand-in for the C pointer value (ptr + i), printed like "%p"
    private static String FakeAddress(long[] ptr, long i) {
        long fakeBase = 0x7ffc00000000L + ((long) System.identityHashCode(ptr) << 4);
        return String.format("0x%x", fakeBase + i * SIZE_OF_LONG);
    }

    private static void PrintOneNode(PrintWriter dotFile, long[] ptr, long i, long root) {
        if (i == root) {
            dotFile.printf("\"%s\" [label=\"[%d]=%d\"] [color=red] \n", FakeAddress(ptr, i), i, ptr[(int) i]);
        } else {
            dotFile.printf("\"%s\" [label=\"[%d]=%d\"] \n", FakeAddress(ptr, i), i, ptr[(int) i]);
        }
    }

    public static void Heap2Dot(long[] ptr,
                                long n,
                                long root,
                                String filePath,
                                String graphName) {

        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s {\n", graphName);

            //for (long i = 0; i <= n / 2 - 1; i++) {
            for (long i = 0; i < n; i++) {
                long leftIndex = 2 * i + 1;
                long rightIndex = 2 * i + 2;

                PrintOneNode(dotFile, ptr, i, root);

                if (leftIndex < n) {
                    dotFile.printf("\"%s\" -> {\"%s\"} [label=\"L\"]\n", FakeAddress(ptr, i), FakeAddress(ptr, leftIndex));
                }

                if (rightIndex < n) {
                    dotFile.printf("\"%s\" -> {\"%s\"} [label=\"R\"]\n", FakeAddress(ptr, i), FakeAddress(ptr, rightIndex));
                }
            }

            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    public static void HeapGenOneImage(String graphName, String fileName, long seqNo, long[] arr, long n, long root) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Heap2Dot(arr, n, root, dotFileName, graphName);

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
