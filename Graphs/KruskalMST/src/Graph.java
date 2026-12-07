import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.Arrays;

/*******************************************************************
    Graph.java (Java port of Graph.c / Graph.h)

    Kruskal's algorithm for the minimum spanning tree (MST) of an undirected graph.

    C                                     Java
    ------------------------------------  -------------------------------
    struct Graph *CreateGraph(n, d)       new Graph(n, isDirected)
    ReleaseGraph(pGraph)                  (garbage collector)
    GraphAddEdge(pGraph, u, v, val)       pGraph.addEdge(u, v, val)
    GraphAddNode(pGraph, u, name)         pGraph.addNode(u, name)
    PrintGraph(pGraph)                    pGraph.printGraph()
    MatrixElement(pGraph, u, v)           pGraph.matrixElement(u, v)
    KruskalMST(pGraph)                    pGraph.kruskalMST()
    Graph2Dot(pGraph, ...)                pGraph.graph2Dot(...)
    GenOneImage(pGraph, ...)              pGraph.genOneImage(...)
 *******************************************************************/
public class Graph {

    // Structure to represent an edge
    public record GraphEdge(long u, long v, long weight) {
    }

    // typedef long AdjMatrixElementTy;  (a Java long is 64-bit, like a C long on 64-bit Linux)

    // INFINITY_VALUE must align with the type of AdjMatrixElementTy
    public static final long INFINITY_VALUE = Long.MAX_VALUE;

    public static final long CONNECTED = 1;

    // Max length of an identifier (e.g., a graph node's name) 
    private static final int MAX_ID_LEN = 127;

    // Storing information of a graph node
    private static final class GraphNode {
        String name = "";
    }

    /*
        Memory Layout:
                          -----------------------------------------------------------
        pAdjMatrix ---->  Element(0, 0),   Element(0, 1),    ...,       Element(0, n-1),     // each row has n elements
                          Element(1, 0),   Element(1, 1),    ...,       Element(1, n-1),
      
                          .....                            Element(u, v)     ...             // (n * u + v) elements away from Element(0, 0)
      
                          Element(n-1, 0), Element(n-1, 1),  ...,       Element(n-1, n-1)
                          ----------------------------------------------------------- 
                                      Adjacency Matrix on Heap

     */
    private final long[] pAdjMatrix;
    /*
        Memory Layout
                        ---------------------------
                        pNodes[n-1]
       
       
                        pNodes[1]
        pNodes ----->   pNodes[0]
                       ----------------------------
                        GraphNode[n] on Heap
     */
    private final GraphNode[] pNodes;
    // number of nodes
    private final int n;
    // whether it is a directed graph
    private final boolean isDirected;
    /*
        Added for Dijkstra       

        Memory Layout
                        ---------------------------
                            distances[n-1]
       
       
                            distances[1]
        distances ----->    distances[0]
                       ----------------------------
                              on Heap
     */
    private final long[] distances;

    // 0 <= u < n,  0 <= v < n
    // ELement(u, v) is (n * u + v) elements away from Element(0, 0)
    // (the C macro MatrixElement(pGraph, u, v))
    private long matrixElement(long u, long v) {
        return pAdjMatrix[(int) (n * u + v)];
    }

    private void setMatrixElement(long u, long v, long val) {
        pAdjMatrix[(int) (n * u + v)] = val;
    }

    /*
        Create a graph which can contain n nodes
     */
    public Graph(long n, boolean isDirected) {
        assert n > 0;
        this.n = (int) n;
        // Java arrays are zero-initialized (like memset(..., 0, ...) in C)
        this.pAdjMatrix = new long[this.n * this.n];
        this.pNodes = new GraphNode[this.n];
        for (int i = 0; i < this.n; i++) {
            this.pNodes[i] = new GraphNode();
        }
        this.distances = new long[this.n];
        this.isDirected = isDirected;
    }

    private boolean isLegalNodeNum(long u) {
        return (u >= 0) && (u < n); 
    }

    /*
        Add an undirected edge between u and v
     */
    public void addUndirectedEdge(long u, long v, long val) {
        if (isLegalNodeNum(u) && isLegalNodeNum(v)) {
            setMatrixElement(u, v, val);
            setMatrixElement(v, u, val);
        }
    }

    /*
        Add a directed edge from u to v
     */
    public void addDirectedEdge(long u, long v, long val) {
        if (isLegalNodeNum(u) && isLegalNodeNum(v)) {
            setMatrixElement(u, v, val);
        }
    }

    /*
        Add a directed edge from u to v, or an undirected edge between u and v
     */
    public void addEdge(long u, long v, long val) {
        if (isDirected) {
            addDirectedEdge(u, v, val);
        } else {
            addUndirectedEdge(u, v, val);
        }
    }

    public void addNode(long u, String name) {
        if (isLegalNodeNum(u)) {
            // snprintf(pGraph->pNodes[u].name, MAX_ID_LEN, "%s", name) keeps at most MAX_ID_LEN - 1 chars
            pNodes[(int) u].name = name.length() > MAX_ID_LEN - 1 ? name.substring(0, MAX_ID_LEN - 1) : name;
        }
    }

    // for debugging
    public void printGraph() {
        System.out.printf("**********  The Adjacency Matrix ************* \n");
        for (long u = 0; u < n; u++) {
            for (long v = 0; v < n; v++) {
                System.out.printf("%d ", matrixElement(u, v));
            }
            System.out.printf("\n");
        }
        System.out.printf("\n****** Graph Nodes ********\n");
        for (int u = 0; u < n; u++) {
            System.out.printf("Graph Node %d: %s\n", u, pNodes[u].name);
        }
        System.out.printf("\n");
    }

    /*
        Execute the command in a child process (like system() in C, which does fork() + exec() on Linux)
     */
    public static void system(String command) {
        System.out.flush();
        try {
            new ProcessBuilder("sh", "-c", command).inheritIO().start().waitFor();
        } catch (IOException e) {
            System.err.println(e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public void genOneImage(String graphName, 
                            String fileName, 
                            long seqNo, 
                            int[] visited, 
                            GraphEdge[] pMstEdges,
                            long edgesAdded) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        graph2Dot(dotFileName, graphName, isDirected, 
                  true, visited, pMstEdges, edgesAdded, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command); 
    }

    // FIXME:
    private static boolean isEdgeInMst(long u, long v, GraphEdge[] pMstEdges, long edgesAdded) {
        for (int i = 0; i < edgesAdded; i++) {
            // undirected edge:  u --> v,  v --> u
            if ((u == pMstEdges[i].u() && v == pMstEdges[i].v()) || (v == pMstEdges[i].u() && u == pMstEdges[i].v())) {
                return true;
            }
        }
        return false;
    }

    /*
        Dot Files
     */
    public void graph2Dot(String filePath,
                          String graphName,
                          boolean isDirectedGraph,
                          boolean displayLabel,
                          int[] visited,
                          GraphEdge[] pMstEdges,
                          long edgesAdded,
                          boolean displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            String edgeConnectorStr = "";
            if (isDirectedGraph) {
                edgeConnectorStr = "->";
                dotFile.printf("digraph %s {\n", graphName);
            } else {
                edgeConnectorStr = "--";
                dotFile.printf("graph %s {\n", graphName);
            }

            for (int u = 0; u < n; u++) {
                int vStart = u;
                if (isDirectedGraph) {
                    vStart = 0;
                }
                for (int v = vStart; v < n; v++) {
                    long val = matrixElement(u, v);

                    if (val != 0) {
                        dotFile.printf("\"Node %s\" %s {\"Node %s\"}", 
                                       pNodes[u].name, 
                                       edgeConnectorStr, 
                                       pNodes[v].name);
                        if (displayLabel) {
                            dotFile.printf(" [label=\"%d\"]", val);
                        }
                        // FIXME:
                        if (isEdgeInMst(u, v, pMstEdges, edgesAdded)) {
                            dotFile.printf("[color=red]");
                        }
                        dotFile.printf("\n"); 
                    }
                }
            }

            /*
            "0" [color=red]
             */
            for (int i = 0; i < n; i++) {
                if (displayVisited && visited != null && visited[i] != 0) {
                    dotFile.printf("\"Node %s\" [color=red]\n", pNodes[i].name);
                } else {
                    dotFile.printf("\"Node %s\"\n", pNodes[i].name);
                }
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    private static int compareTwoEdges(GraphEdge edgeA, GraphEdge edgeB) {
        return Long.compare(edgeA.weight(), edgeB.weight());
    }


    private static long imgCount = 0;

    public void kruskalMST() {
        assert !isDirected;
        int edgeCount = 0;
        // calculate the number of edges
        for (long u = 0; u < n; u++) {
            for (long v = u; v < n; v++) {
                // FIXME:
                if (matrixElement(u, v) != 0) {
                    edgeCount++;
                }
            }
        }
        if (edgeCount == 0) {
            return;
        }

        GraphEdge[] pAllEdges = new GraphEdge[edgeCount];
        GraphEdge[] pMstEdges = new GraphEdge[n];

        DisjointSets djs = new DisjointSets(n);

        int i = 0;
        int edgesAdded = 0;
        for (long u = 0; u < n; u++) {
            for (long v = u; v < n; v++) {
                // FIXME:
                if (matrixElement(u, v) != 0) {
                    pAllEdges[i] = new GraphEdge(u, v, matrixElement(u, v));
                    i++;
                }
            }
        }

        // qsort() in C;  Arrays.sort() on objects is a stable merge sort in Java
        Arrays.sort(pAllEdges, Graph::compareTwoEdges);
        genOneImage("KruskalMST", "images/KruskalMST", 
                    imgCount, null, pMstEdges, edgesAdded);
        imgCount++;
        for (i = 0; i < edgeCount; i++) {
            long uRep = djs.find(pAllEdges[i].u());
            long vRep = djs.find(pAllEdges[i].v());

            System.out.printf("============================================== Step %d ==============================================\n\n", (i + 1));
            System.out.printf("\tAdd: %s -- %s\n\n", pNodes[(int) pAllEdges[i].u()].name, pNodes[(int) pAllEdges[i].v()].name); 


            pMstEdges[edgesAdded] = pAllEdges[i];

            //           
            genOneImage("KruskalMST", "images/KruskalMST", 
                        imgCount, null, pMstEdges, edgesAdded + 1);
            imgCount++;
            if (uRep != vRep) {
                djs.union(uRep, vRep);
                edgesAdded++;
            } else {
                System.out.printf("Cycle detected.\n");
            }
        }
    }
}
