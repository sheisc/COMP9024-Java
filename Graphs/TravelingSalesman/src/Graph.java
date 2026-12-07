import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*******************************************************************
    Graph.java (Java port of Graph.c / Graph.h)

    The Traveling Salesman Problem (TSP): brute-force permutations and the nearest neighbour heuristic.

    NOTE: the C version uses the addresses of the graph nodes (&pGraph->pNodes[i], printed with %p)
    as the node ids in the generated dot files. Java has no pointers, so a fake address is used
    instead: FAKE_NODES_ADDR + i * sizeof(struct GraphNode), see addrOfNode().

    C                                     Java
    ------------------------------------  -------------------------------
    struct Graph *CreateGraph(n, d)       new Graph(n, isDirected)
    ReleaseGraph(pGraph)                  (garbage collector)
    GraphAddEdge(pGraph, u, v, val)       pGraph.addEdge(u, v, val)
    GraphAddNode(pGraph, u, name)         pGraph.addNode(u, name)
    PrintGraph(pGraph)                    pGraph.printGraph()
    MatrixElement(pGraph, u, v)           pGraph.matrixElement(u, v)
    TspPermute(pGraph)                    pGraph.tspPermute()
    TspNearestNeighbour(pGraph, u)        pGraph.tspNearestNeighbour(u)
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

    /////////////////////////////////////  TravelingSalesman() ///////////////////////////////////////////
    private static long imgCount = 0;

    // Swap(&route[a], &route[b]) in C
    private static void swap(long[] route, int a, int b) {
        long t = route[a];
        route[a] = route[b];
        route[b] = t;
    }

    private long getRouteLength(long[] route, long n) {
        long length = 0;

        for (int i = 0; i < n; i++) {
            long u = route[i];
            long v = route[(int) ((i + 1) % n)];
            long val = matrixElement(u, v);
            if (val == 0) { // not connected
                return INFINITY_VALUE;
            } else {
                length += val;
            }
        }
        return length;
    }

    private void printCurrentRoute(long[] route, long n, long minVal) {
        System.out.printf("The length of the route is %d: ", minVal);
        for (int i = 0; i < n; i++) {
            long u = route[i];
            System.out.printf("%s -> ", pNodes[(int) u].name);
            if (i == n - 1) {
                long v = route[(int) ((i + 1) % n)];
                System.out.printf("%s\n\n", pNodes[(int) v].name);
            }
        }
    }

    /*
        [left, right]

        pMinVal is a one-element array, standing in for the pointer 'AdjMatrixElementTy *pMinVal' in C.
     */
    private void permuteAllRoutes(long[] route, int left, int right, 
                                  long[] minRoute, long n, long[] pMinVal) {
        if (left >= right) {
            long length = getRouteLength(route, n);
            // if (length != INFINITY_VALUE) {
            //     printCurrentRoute(route, n, length);
            // }
            if (length < pMinVal[0]) {
                pMinVal[0] = length;
                System.arraycopy(route, 0, minRoute, 0, (int) n);
                printCurrentRoute(route, n, length);
                genOneImage("TravelingSalesman", "images/TravelingSalesman", imgCount, null, route);
                imgCount++;
            }
        } else {
            for (int i = left; i <= right; i++) {
                swap(route, left, i);
                permuteAllRoutes(route, left + 1, right, minRoute, n, pMinVal);
                swap(route, left, i);
            }
        }
    }

    public void tspPermute() {
        long n = this.n;
        long[] route = new long[(int) n];
        long[] minRoute = new long[(int) n];
        long[] minVal = {INFINITY_VALUE};

        for (int u = 0; u < n; u++) {
            route[u] = u;
        }

        permuteAllRoutes(route, 0, (int) n - 1, minRoute, n, minVal);

        if (minVal[0] != INFINITY_VALUE) {
            System.out.printf("\n\n******** The shortest route found in TspPermute()  ************ \n\n");
            printCurrentRoute(minRoute, n, minVal[0]);
        } else {
            System.out.printf("\n\nNo route found in TspPermute().\n\n");
        }

        genOneImage("TravelingSalesman", "images/TravelingSalesman", imgCount, null, minRoute);
        imgCount++;
    }

    /*
        Starting from node u
     */
    public void tspNearestNeighbour(long u) {
        assert isLegalNodeNum(u);
        long n = this.n;
        long[] visited = new long[(int) n];
        long[] route = new long[(int) n];
        for (int i = 0; i < n; i++) {
            visited[i] = 0;
        }
        route[0] = u;
        visited[(int) u] = 1;
        int step = 1;
        for ( ; step < n; step++) {
            long minDistance = INFINITY_VALUE;
            long minNodeId = -1;
            // find the nearest unvisited neighbour
            for (int v = 0; v < n; v++) {
                if (visited[v] == 0) {
                    long distance = matrixElement(u, v);
                    if (distance != 0 && distance < minDistance) {
                        minNodeId = v;
                        minDistance = distance;
                    }
                }
            }
            u = minNodeId;
            if (minNodeId != -1) {
                route[step] = minNodeId;
                visited[(int) minNodeId] = 1;
            } else {
                break;
            }
        }
        if (step < n) {
            System.out.printf("\n\nNo route found in TspNearestNeighbour().\n\n");
        } else {
            long length = getRouteLength(route, n);
            System.out.printf("\n\n******** The shortest route in TspNearestNeighbour(%d) ************ \n\n", route[0]);
            printCurrentRoute(route, n, length);
            genOneImage("TravelingSalesman", "images/TravelingSalesman", imgCount, null, route);
            imgCount++;
        }
    }

    ///////////////////////// Graph2Dot() ////////////////////////////////////////////////////////////////

    public void genOneImage(String graphName, String fileName, long seqNo, int[] visited, long[] route) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        graph2Dot(dotFileName, graphName, isDirected, true, visited, true, route);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command); 
    }

    // Test whether edge u-->v or v-->u is in the route[]
    private static boolean isInRoute(long u, long v, long[] route, long n, boolean isDirected) {
        for (int i = 0; i < n; i++) {
            boolean u2v = (route[i] == u && route[(int) ((i + 1) % n)] == v);
            boolean v2u = (route[i] == v && route[(int) ((i + 1) % n)] == u);
            if (isDirected && u2v) {
                return true;
            }
            if (!isDirected && (u2v || v2u)) {
                return true;
            }
        }
        return false;
    }

    // fake start address of the pNodes[] array (stand-in for C's %p output)
    private static final long FAKE_NODES_ADDR = 0x5555555592a0L;
    // sizeof(struct GraphNode) in C, i.e., MAX_ID_LEN + 1
    private static final long SIZEOF_GRAPH_NODE = MAX_ID_LEN + 1;

    // stand-in for printf("%p", &(pGraph->pNodes[u]))
    private static String addrOfNode(long u) {
        return String.format("0x%x", FAKE_NODES_ADDR + u * SIZEOF_GRAPH_NODE);
    }

    public void graph2Dot(String filePath,
                          String graphName,
                          boolean isDirectedGraph,
                          boolean displayLabel,
                          int[] visited,
                          boolean displayVisited,
                          long[] route) {
        long n = this.n;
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
                        dotFile.printf("\"%s\" %s \"%s\"", 
                                       addrOfNode(u),
                                       edgeConnectorStr, 
                                       addrOfNode(v));
                        if (displayLabel) {
                            dotFile.printf(" [label=\"%d\"]", val);
                        }
                        if (route != null && isInRoute(u, v, route, n, isDirected)) {
                            dotFile.printf(" [color=red]");
                        }
                        dotFile.printf("\n"); 
                    }
                }
            }
            for (int i = 0; i < n; i++) {
                if (displayVisited && visited != null && visited[i] != 0) {
                    dotFile.printf("\"%s\" [label=\"%s\"] [color=red]\n", addrOfNode(i), pNodes[i].name);
                } else {
                    dotFile.printf("\"%s\" [label=\"%s\"] \n", addrOfNode(i), pNodes[i].name);
                }
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }
}
