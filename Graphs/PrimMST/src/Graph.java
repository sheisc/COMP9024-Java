import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*******************************************************************
    Graph.java (Java port of Graph.c / Graph.h)

    Prim's algorithm for the minimum spanning tree (MST) of an undirected graph.

    C                                     Java
    ------------------------------------  -------------------------------
    struct Graph *CreateGraph(n, d)       new Graph(n, isDirected)
    ReleaseGraph(pGraph)                  (garbage collector)
    GraphAddEdge(pGraph, u, v, val)       pGraph.addEdge(u, v, val)
    GraphAddNode(pGraph, u, name)         pGraph.addNode(u, name)
    PrintGraph(pGraph)                    pGraph.printGraph()
    MatrixElement(pGraph, u, v)           pGraph.matrixElement(u, v)
    PrimMST(pGraph, startNodeId)          pGraph.primMST(startNodeId)
    Graph2Dot(pGraph, ...)                pGraph.graph2Dot(...)
    GenOneImage(pGraph, ...)              pGraph.genOneImage(...)
 *******************************************************************/
public class Graph {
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

    public void genOneImage(String graphName, String fileName, long seqNo, int[] visited, long[] parents) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        graph2Dot(dotFileName, graphName, isDirected, true, visited, parents, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command); 
    }

    private String generateDistanceStr(long u) {
        if (distances[(int) u] == INFINITY_VALUE) {
            return "INF";
        } else {
            return String.format("%d", distances[(int) u]);
        }
    }

    /*
        Dot Files
     */
    public void graph2Dot(String filePath,
                          String graphName,
                          boolean isDirectedGraph,
                          boolean displayLabel,
                          int[] visited,
                          long[] parents,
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

                    String uDistance = generateDistanceStr(u);
                    String vDistance = generateDistanceStr(v);

                    if (val != 0) {
                        dotFile.printf("\"Node %s:%s\" %s {\"Node %s:%s\"}", 
                                       pNodes[u].name, uDistance,
                                       edgeConnectorStr, 
                                       pNodes[v].name, vDistance);
                        if (displayLabel) {
                            dotFile.printf(" [label=\"%d\"]", val);
                        }
                        // FIXME:
                        if ((parents[v] == u || parents[u] == v) && visited[v] != 0 && visited[u] != 0) {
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
                String iDistance = generateDistanceStr(i);
                if (displayVisited && visited != null && visited[i] != 0) {
                    dotFile.printf("\"Node %s:%s\" [color=red]\n", pNodes[i].name, iDistance);
                } else {
                    dotFile.printf("\"Node %s:%s\"\n", pNodes[i].name, iDistance);
                }
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    /*
        When this function returns a node id which is less than 0,
        it means the undirected graph is unconnected.
     */
    private static long getNodeIdWithMinDistance(long[] distances, int[] visited, long n) {
        long min = INFINITY_VALUE;
        long minIndex = -1;
        for (int u = 0; u < n; u++) {
            if (visited[u] == 0 && distances[u] < min) {
                min = distances[u];
                minIndex = u;
            }
        }
        /*
            When minIndex is -1,  the undirected graph might be unconnected
         */
        //assert minIndex != -1;
        return minIndex;
    }

    // a 'static long imgCnt' local variable inside PrimMST() in C
    private static long imgCnt = 0;

    /*
    
        (1) The distances of paths are accumulated in Dijkstra's algorithm
        (2) Only the distances of single edges are tracked in PrimMST's algorithm

     */
    public int primMST(long startNodeId) {
        assert isLegalNodeNum(startNodeId);

        long[] distances = this.distances;
        int[] visited = new int[n];
        long[] parents = new long[n];

        // 
        for (int i = 0; i < n; i++) {
            distances[i] = INFINITY_VALUE;
            visited[i] = 0;
            parents[i] = -1;
        }

        genOneImage("PrimMST", "images/PrimMST", imgCnt, visited, parents);

        //
        distances[(int) startNodeId] = 0;
        // Find the shortest distances
        for (long i = 0; i < n; i++) {
            System.out.printf("============================================== Step %d ==============================================\n\n", i+1);
            long u = getNodeIdWithMinDistance(distances, visited, n);
            //PrintDistancesAndVisited(pGraph, distances, visited, NULL);
            if (u < 0) {
                // The undirected graph is unconnected
                return -1;
            }

            visited[(int) u] = 1;
            System.out.printf("Node %d is selected\n\n", u);
            if (parents[(int) u] != -1) {
                System.out.printf("\tAdd: %s -- %s\n\n", pNodes[(int) parents[(int) u]].name, pNodes[(int) u].name);
            }

            imgCnt++;
            genOneImage("PrimMST", "images/PrimMST", imgCnt, visited, parents);

            boolean changed = false;
            for (int v = 0; v < n; v++) {
                if (visited[v] == 0 && matrixElement(u, v) != 0 && distances[(int) u] != INFINITY_VALUE) {
                    if (matrixElement(u, v) < distances[v]) {
                        distances[v] = matrixElement(u, v);
                        parents[v] = u;
                        changed = true;
                    }
                }
            }
            if (changed) {
                imgCnt++;
                genOneImage("PrimMST", "images/PrimMST", imgCnt, visited, parents);
            }
        }

        return 0;
    }
}
