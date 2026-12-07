import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*******************************************************************
    Graph.java (Java port of Graph.c / Graph.h)

    Ford-Fulkerson's algorithm for the maximum flow in a flow network.

    C                                     Java
    ------------------------------------  -------------------------------
    struct Graph *CreateGraph(n, d)       new Graph(n, isDirected)
    ReleaseGraph(pGraph)                  (garbage collector)
    GraphAddEdge(pGraph, u, v, val)       pGraph.addEdge(u, v, val)
    GraphAddNode(pGraph, u, name)         pGraph.addNode(u, name)
    PrintGraph(pGraph)                    pGraph.printGraph()
    MatrixElement(pGraph, u, v)           pGraph.matrixElement(u, v)
    OrigElement(pGraph, u, v)             pGraph.origElement(u, v)
    GetPathInDfs(pGraph, ...)             pGraph.getPathInDfs(...)
    FordFulkersonMF(pGraph, source, sink)   pGraph.fordFulkersonMF(source, sink)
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

    private final long[] pOrigMatrix;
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
    private long matrixElement(long u, long v) {
        return pAdjMatrix[(int) (n * u + v)];
    }

    private void setMatrixElement(long u, long v, long val) {
        pAdjMatrix[(int) (n * u + v)] = val;
    }

    private long origElement(long u, long v) {
        return pOrigMatrix[(int) (n * u + v)];
    }

    private void setOrigElement(long u, long v, long val) {
        pOrigMatrix[(int) (n * u + v)] = val;
    }

    /*
        Create a graph which can contain n nodes
     */
    public Graph(long n, boolean isDirected) {
        assert n > 0;
        this.n = (int) n;
        // Java arrays are zero-initialized (like memset(..., 0, ...) in C)
        this.pAdjMatrix = new long[this.n * this.n];
        this.pOrigMatrix = new long[this.n * this.n];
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

            setOrigElement(u, v, val);
            setOrigElement(v, u, val);
        }
    }

    /*
        Add a directed edge from u to v
     */
    public void addDirectedEdge(long u, long v, long val) {
        if (isLegalNodeNum(u) && isLegalNodeNum(v)) {
            setMatrixElement(u, v, val);

            setOrigElement(u, v, val);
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

    private void printPath(long source, 
                           long sink, 
                           long[] parents, 
                           long pathFlow) {
        // Print the path from source to sink
        System.out.printf("Path: ");
        long[] path = new long[n];
        int len = 0;
        for (long v = sink; v != source; v = parents[(int) v]) {
            path[len] = v;
            len++;
        }
        path[len] = source;
        len++;

        for (int i = len - 1; i >= 0; i--) {
            System.out.printf("%s", pNodes[(int) path[i]].name);
            if (i > 0) {
                System.out.printf(" -> ");
            }
        }
        System.out.printf(", Flow: %d\n", pathFlow);
    }

    private boolean doGetPathInDfs(long u, 
                                   long source, 
                                   long sink, 
                                   long[] parents, 
                                   int[] visited) {
        visited[(int) u] = 1;
        if (u == sink) {
            return true; 
        }
        for (int v = 0; v < n; v++) {
            if (visited[v] == 0 && matrixElement(u, v) > 0) {
                parents[v] = u;
                if (doGetPathInDfs(v, source, sink, parents, visited)) {
                    return true;
                }
            }
        }
        return false;
    }

    /*
        getPathInDfs() returns true when it finds a path, otherwise it returns false.
     */
    private boolean getPathInDfs(long source, 
                                 long sink, 
                                 long[] parents,
                                 int[] visited) {
        //Arrays.fill(visited, 0);
        for (int i = 0; i < n; i++) {
            visited[i] = 0;
        }
        boolean found = doGetPathInDfs(source, source, sink, parents, visited);
        return found;
    }

    private static long imgCount = 0;

    public long fordFulkersonMF(long source, long sink) {
        long[] parents = new long[n];
        int[] visited = new int[n];
        long[] path = new long[n];

        for (int i = 0; i < n; i++) {
            parents[i] = -1;
            path[i] = -1;
            visited[i] = 0;
        }
        long maxFlow = 0;

        int len = 0;

        genOneImage("FordFulkersonMF", "images/FordFulkersonMF", imgCount, visited, path, 0, false);
        imgCount++;

        while (getPathInDfs(source, sink, parents, visited)) {
            long pathFlow = INFINITY_VALUE;

            len = 0;
            path[len] = sink;
            len++;

            // Get the minimum capacity in the found path
            for (long v = sink; v != source; v = parents[(int) v]) {
                long u = parents[(int) v];

                path[len] = u;
                len++;

                if (matrixElement(u, v) < pathFlow) {
                    pathFlow = matrixElement(u, v);
                }
            }

            genOneImage("FordFulkersonMF", "images/FordFulkersonMF", imgCount, visited, path, len, true);
            imgCount++;

            for (long v = sink; v != source; v = parents[(int) v]) {
                long u = parents[(int) v];
                setMatrixElement(u, v, matrixElement(u, v) - pathFlow);
                setMatrixElement(v, u, matrixElement(v, u) + pathFlow);
            }

            maxFlow += pathFlow;
            //
            printPath(source, sink, parents, pathFlow);

            genOneImage("FordFulkersonMF", "images/FordFulkersonMF", imgCount, visited, path, 0, true);
            imgCount++;

            genOneImage("FordFulkersonMF", "images/FordFulkersonMF", imgCount, visited, path, 0, false);
            imgCount++;
        }

        return maxFlow;
    }

    ////////////////////// Graph2Dot ////////////////////////////////////////////////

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
                            long[] path,
                            long len,
                            boolean displayReversedEdges) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        graph2Dot(dotFileName, graphName, isDirected, true, visited, true, path, len, displayReversedEdges);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command); 
    }

    private static boolean isInPath(long u, long[] path, long len) {
        for (int i = 0; i < len; i++) {
            if (path[i] == u) {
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
                          boolean displayVisited,
                          long[] path,
                          long len,
                          boolean displayReversedEdges) {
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
                    long origVal = origElement(u, v);

                    if (val != 0 || origVal != 0) {
                        if (origVal == 0 && !displayReversedEdges) {
                            continue;
                        }
                        dotFile.printf("\"%s\" %s {\"%s\"}", 
                                       pNodes[u].name, 
                                       edgeConnectorStr, 
                                       pNodes[v].name);
                        if (origVal == 0) {
                            dotFile.printf(" [label=\"0/%d\"]", val);
                            dotFile.printf(" [color=red] ");
                        } else {
                            dotFile.printf(" [label=\"%d/%d\"]", origVal - val, origVal);
                            if (val == 0) {
                                dotFile.printf(" [color=gray] ");
                            }
                        }
                        dotFile.printf("\n"); 
                    }
                }
            }

            /*
            "0" [color=red]
             */
            for (int i = 0; i < n; i++) {
                // if (displayVisited && visited != null && visited[i] != 0) {
                //     dotFile.printf("\"%s\" [color=red]", pNodes[i].name);
                // } else {
                //     dotFile.printf("\"%s\"", pNodes[i].name);
                // }
                dotFile.printf("\"%s\"", pNodes[i].name);
                if (isInPath(i, path, len)) {
                    dotFile.printf(" [shape=box]\n");
                } else {
                    dotFile.printf("\n");
                }
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }
}
