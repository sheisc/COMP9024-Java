import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of DisjointSets.c / DisjointSets.h.

    DisjointSetsUnion(djs, 0, 2);

    DisjointSetsUnion(djs, 4, 2);

    DisjointSetsUnion(djs, 3, 1);

       2              1
      /  \           /
     0    4         3

    DJSET_INT_T (typedef long in C) is Java's long.
 */
public class DisjointSets {
    /*
        If parents[i] == i,
            node i is the representative of a disjoint set.

        It points to an array; node parents[i] is the parent of node i
     */
    private final long[] parents;
    /*
        When parents[i] == i,
            ranks[i] is approximately the height of the tree (representing a disjoint set).
        Due to path compression in find(), the height is not precise enough.
        That is why it is named as rank, rather than height.
     */
    private final long[] ranks;
    // total number of nodes
    private final long n;

    /*
        Java has no pointers. The C version uses &(djs->parents[i]) as dot node names.
        We emulate it with a fake address: a per-object base (derived from
        System.identityHashCode()) + i * sizeof(long).
     */
    private final long fakeBaseAddr;

    private DisjointSets(long n) {
        this.n = n;
        this.parents = new long[(int) n];
        this.ranks = new long[(int) n];
        this.fakeBaseAddr = 0x5550_0000_0000L + ((long) System.identityHashCode(this) << 4);
    }

    private String addrOfParent(long i) {
        return String.format("0x%x", fakeBaseAddr + i * Long.BYTES);
    }

    /*
        Create disjoint sets which contain n node ids.
        At the beginning, there are n disjoint sets, where parents[i] is initialized with i.
        The rank of each disjoint set is set to be 1.
     */
    public static DisjointSets CreateDisjointSets(long n) {
        DisjointSets djs = new DisjointSets(n);

        for (long i = 0; i < n; i++) {
            djs.parents[(int) i] = i;
            djs.ranks[(int) i] = 1;
        }

        return djs;
    }

    /*
        Release the heap space (garbage-collected in Java; kept for mapping to the C code).
     */
    public static void ReleaseDisjointSets(DisjointSets djs) {
    }

    /*
        Return the representative of the set containing node i.
     */
    public static long DisjointSetsFind(DisjointSets djs, long i) {
        assert (djs != null);

        if (djs.parents[(int) i] == i) {
            return i;
        } else {
            long rep = DisjointSetsFind(djs, djs.parents[(int) i]);
            // path compression
            djs.parents[(int) i] = rep;
            return rep;
        }
    }

    /*
        If x and y are in two disjoint sets,
            merge the two disjoint sets into one.
     */
    public static void DisjointSetsUnion(DisjointSets djs, long x, long y) {
        assert (djs != null);

        long xRep = DisjointSetsFind(djs, x);
        long yRep = DisjointSetsFind(djs, y);

        if (xRep == yRep) {
            return;
        }

        if (djs.ranks[(int) xRep] < djs.ranks[(int) yRep]) {
            djs.parents[(int) xRep] = yRep;
        } else if (djs.ranks[(int) xRep] > djs.ranks[(int) yRep]) {
            djs.parents[(int) yRep] = xRep;
        } else {
            djs.parents[(int) xRep] = yRep;
            djs.ranks[(int) yRep]++;
        }
    }

    private static long imgCount;

    public static void DisplayDisjointSets(DisjointSets djs) {
        DisjointSetsGenOneImage(djs, "DisjointSets", "images/DisjointSets", imgCount);
        imgCount++;
    }

    ////////////////////////////// DisjointSets2Dot (for visualizing the algorithm) ///////////////////////////////////////
    /*
        Dot Files
     */
    public static void DisjointSets2Dot(DisjointSets djs,
                                        String filePath,
                                        String graphName,
                                        int displayVisited) {
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s {\n", graphName);
            //dotFile.printf("rankdir=\"LR\";\n");

            long i = 0;

            while (i < djs.n) {
                if (djs.parents[(int) i] != i) {
                    // one edge
                    dotFile.printf("\"%s\" -> \"%s\" \n",
                                   djs.addrOfParent(i),
                                   djs.addrOfParent(djs.parents[(int) i]));
                }
                // one node
                dotFile.printf("\"%s\" [label=\"i=%d_r=%d\"] [shape=box]\n",
                               djs.addrOfParent(i),
                               i,
                               djs.ranks[(int) i]);
                i++;
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: silently skip
        }
    }

    public static void DisjointSetsGenOneImage(DisjointSets djs,
                                               String graphName,
                                               String fileName,
                                               long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        DisjointSets2Dot(djs, dotFileName, graphName, 1);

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
