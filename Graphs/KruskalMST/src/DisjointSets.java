import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*******************************************************************
    DisjointSets.java (Java port of DisjointSets.c / DisjointSets.h)

    DJSET_INT_T is long (see AdjMatrixElementTy in Graph.java).

    C                                   Java
    ----------------------------------  ---------------------------------
    CreateDisjointSets(n)               new DisjointSets(n)
    ReleaseDisjointSets(djs)            (garbage collector)
    DisjointSetsFind(djs, i)            djs.find(i)
    DisjointSetsUnion(djs, x, y)        djs.union(x, y)
    DisplayDisjointSets(djs)            djs.display()
    DisjointSets2Dot(djs, ...)          djs.disjointSets2Dot(...)
    DisjointSetsGenOneImage(djs, ...)   djs.genOneImage(...)

    NOTE: the C version uses the addresses of parents[i] (printed with %p)
    as the node ids in the generated dot file. Java has no pointers, so a
    fake address is used instead:  FAKE_PARENTS_ADDR + i * sizeof(long).
 *******************************************************************/
public class DisjointSets {
    /*
        union(0, 2);

        union(4, 2);

        union(3, 1);

           2              1
          /  \           /
         0    4         3
     */

    /*
        If parents[i] == i, 
            node i is the representative of ta disjoint set.
        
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

    // fake start address of the parents[] array (stand-in for C's %p output)
    private static final long FAKE_PARENTS_ADDR = 0x5555555592a0L;
    // sizeof(DJSET_INT_T) in C
    private static final long SIZEOF_DJSET_INT_T = 8;

    /*
        Create disjoint sets which contain n node ids.
        At the beginning, there are n disjoint sets, where parents[i] is initialized with i.
        The rank of each disjoint set is set to be 1.
     */
    public DisjointSets(long n) {
        this.n = n;
        this.parents = new long[(int) n];
        this.ranks = new long[(int) n];

        for (int i = 0; i < n; i++) {
            parents[i] = i;
            ranks[i] = 1;
        }
    }

    /*
        Return the representative of the set containing node i.
     */
    public long find(long i) {
        if (parents[(int) i] == i) {
            return i;
        } else {
            long rep = find(parents[(int) i]);
            // path compression
            parents[(int) i] = rep;
            return rep;
        }
    }

    /*
        If x and y are in two disjoint sets, 
            merge the two disjoint sets into one.
     */
    public void union(long x, long y) {
        int xRep = (int) find(x);
        int yRep = (int) find(y);

        if (xRep == yRep) {
            return;
        }

        if (ranks[xRep] < ranks[yRep]) {
            parents[xRep] = yRep;
        } else if (ranks[xRep] > ranks[yRep]) {
            parents[yRep] = xRep;
        } else {
            parents[xRep] = yRep;
            ranks[yRep]++;
        }
    }

    private static long imgCount;

    public void display() {
        genOneImage("DisjointSets", "images/DisjointSets", imgCount);
        imgCount++;
    }


    ////////////////////////////// DisjointSets2Dot (for visualizing the algorithm) ///////////////////////////////////////

    // stand-in for printf("%p", &(djs->parents[i]))
    private static String addrOfParent(long i) {
        return String.format("0x%x", FAKE_PARENTS_ADDR + i * SIZEOF_DJSET_INT_T);
    }

    /*
        Dot Files
     */
    public void disjointSets2Dot(String filePath,
                                 String graphName,
                                 boolean displayVisited) {
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s {\n", graphName);
            //dotFile.printf("rankdir=\"LR\";\n");

            int i = 0;

            while (i < n) {
                if (parents[i] != i) {
                    // one edge
                    dotFile.printf("\"%s\" -> \"%s\" \n", 
                                   addrOfParent(i), 
                                   addrOfParent(parents[i]));
                }
                // one node
                dotFile.printf("\"%s\" [label=\"i=%d_r=%d\"] [shape=box]\n", 
                               addrOfParent(i), 
                               (long) i, 
                               ranks[i]);
                i++;
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    public void genOneImage(String graphName, 
                            String fileName, 
                            long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        disjointSets2Dot(dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        System.out.flush();
        try {
            new ProcessBuilder("sh", "-c", command).inheritIO().start().waitFor();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
