import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of Graph.h / Graph.c

    C's "struct Graph *pGraph" becomes a Graph object; the C functions are kept as
    static methods with the same names (CreateGraph(), GraphAddEdge(), ...), so the
    code in README.md can be mapped easily.
 */
public class Graph {

    // typedef long AdjMatrixElementTy;
    public static final long CONNECTED = 1;

    // INFINITY_VALUE must align with the type of AdjMatrixElementTy (long)
    public static final long INFINITY_VALUE = Long.MAX_VALUE;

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
       pNodes ----->    pNodes[0]
                       ----------------------------
                        GraphNode[n] on Heap
     */
    private final GraphNode[] pNodes;
    // number of nodes
    private final long n;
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

    private Graph(long n, boolean isDirected) {
        this.n = n;
        this.isDirected = isDirected;
        // In Java, arrays are zero-initialized (like memset(..., 0, ...) in C)
        this.pAdjMatrix = new long[(int) (n * n)];
        this.pNodes = new GraphNode[(int) n];
        this.distances = new long[(int) n];
        for (int i = 0; i < n; i++) {
            pNodes[i] = new GraphNode();
        }
    }

    // 0 <= u < n,  0 <= v < n
    // ELement(u, v) is (n * u + v) elements away from Element(0, 0)
    private static long MatrixElement(Graph pGraph, long u, long v) {
        return pGraph.pAdjMatrix[(int) (pGraph.n * u + v)];
    }

    private static void SetMatrixElement(Graph pGraph, long u, long v, long val) {
        pGraph.pAdjMatrix[(int) (pGraph.n * u + v)] = val;
    }

    /*
        Create a graph which can contain n nodes
     */
    public static Graph CreateGraph(long n, boolean isDirected) {
        assert n > 0;
        return new Graph(n, isDirected);
    }

    // The garbage collector frees the memory in Java; kept to mirror the C code.
    public static void ReleaseGraph(Graph pGraph) {
        assert pGraph != null;
    }

    private static boolean IsLegalNodeNum(Graph pGraph, long u) {
        return (u >= 0) && (u < pGraph.n);
    }

    /*
        Add an undirected edge between u and v
     */
    public static void GraphAddUndirectedEdge(Graph pGraph, long u, long v, long val) {
        if (IsLegalNodeNum(pGraph, u) && IsLegalNodeNum(pGraph, v)) {
            SetMatrixElement(pGraph, u, v, val);
            SetMatrixElement(pGraph, v, u, val);
        }
    }

    /*
        Add a directed edge from u to v
     */
    public static void GraphAddDirectedEdge(Graph pGraph, long u, long v, long val) {
        if (IsLegalNodeNum(pGraph, u) && IsLegalNodeNum(pGraph, v)) {
            SetMatrixElement(pGraph, u, v, val);
        }
    }

    /*
        Add a directed edge from u to v, or an undirected edge between u and v
     */
    public static void GraphAddEdge(Graph pGraph, long u, long v, long val) {
        if (pGraph.isDirected) {
            GraphAddDirectedEdge(pGraph, u, v, val);
        } else {
            GraphAddUndirectedEdge(pGraph, u, v, val);
        }
    }

    public static void GraphAddNode(Graph pGraph, long u, String name) {
        if (IsLegalNodeNum(pGraph, u)) {
            // snprintf(pGraph->pNodes[u].name, MAX_ID_LEN, "%s", name) keeps at most MAX_ID_LEN - 1 chars
            pGraph.pNodes[(int) u].name = name.length() > MAX_ID_LEN - 1 ? name.substring(0, MAX_ID_LEN - 1) : name;
        }
    }

    // for debugging
    public static void PrintGraph(Graph pGraph) {
        System.out.printf("**********  The Adjacency Matrix ************* \n");
        for (long u = 0; u < pGraph.n; u++) {
            for (long v = 0; v < pGraph.n; v++) {
                System.out.printf("%d ", MatrixElement(pGraph, u, v));
            }
            System.out.printf("\n");
        }
        System.out.printf("\n****** Graph Nodes ********\n");
        for (long u = 0; u < pGraph.n; u++) {
            System.out.printf("Graph Node %d: %s\n", u, pGraph.pNodes[(int) u].name);
        }
        System.out.printf("\n");
    }

    /*
        Like C's system(): execute the command in a child process ("sh -c command")
     */
    static int system(String command) {
        System.out.flush();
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

    public static void GenOneImage(Graph pGraph, String graphName, String fileName, long seqNo, int[] visited) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Graph2Dot(pGraph, dotFileName, graphName, pGraph.isDirected, true, visited, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    private static String GenerateDistanceStr(Graph pGraph, long u) {
        if (pGraph.distances[(int) u] == INFINITY_VALUE) {
            return "INF";
        } else {
            return String.format("%d", pGraph.distances[(int) u]);
        }
    }

    /*
        Dot Files

    1.  Directed graph with labels

        digraph ShortestGraph {
        "3" -> {"0"} [label="4"]
        "3" -> {"4"} [label="2"]
        "0" -> {"2"} [label="3"]
        "0" -> {"4"} [label="4"]
        "4" -> {"2"} [label="4"]
        "4" -> {"6"} [label="5"]
        "2" -> {"5"} [label="5"]
        "1" -> {"2"} [label="2"]
        "1" -> {"5"} [label="2"]
        "6" -> {"5"} [label="5"]
        "6" -> {"7"} [label="3"]
        }

    2. Undirected graph without labels

        graph DfsGraph {
        "3" -- {"0"}
        "0" -- {"2"}
        "0" -- {"4"}
        "4" -- {"2"}
        "2" -- {"5"}
        "2" -- {"1"}
        "2" -- {"6"}
        "1" -- {"5"}
        "6" -- {"7"}
        }

    3.  Once we get a dot file, we can convert it into a png file.

    $ dot -T png images/RecursiveDFS_0000.dot -o images/RecursiveDFS_0000.png

     */
    public static void Graph2Dot(Graph pGraph,
                                 String filePath,
                                 String graphName,
                                 boolean isDirectedGraph,
                                 boolean displayLabel,
                                 int[] visited,
                                 boolean displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(new FileWriter(filePath))) {
            String edgeConnectorStr = "";
            if (isDirectedGraph) {
                edgeConnectorStr = "->";
                dotFile.printf("digraph %s {\n", graphName);
            } else {
                edgeConnectorStr = "--";
                dotFile.printf("graph %s {\n", graphName);
            }

            for (long u = 0; u < pGraph.n; u++) {
                long vStart = u;
                if (isDirectedGraph) {
                    vStart = 0;
                }
                for (long v = vStart; v < pGraph.n; v++) {
                    long val = MatrixElement(pGraph, u, v);

                    String uDistance = GenerateDistanceStr(pGraph, u);
                    String vDistance = GenerateDistanceStr(pGraph, v);

                    if (val != 0) {
                        dotFile.printf("\"Node %s:%s\" %s {\"Node %s:%s\"}",
                                pGraph.pNodes[(int) u].name, uDistance,
                                edgeConnectorStr,
                                pGraph.pNodes[(int) v].name, vDistance);
                        if (displayLabel) {
                            dotFile.printf(" [label=\"%d\"]", val);
                        }
                        dotFile.printf("\n");
                    }
                }
            }
            /*
            "0" [color=red]
             */
            for (int i = 0; i < pGraph.n; i++) {
                String iDistance = GenerateDistanceStr(pGraph, i);
                if (displayVisited && visited != null && visited[i] != 0) {
                    dotFile.printf("\"Node %s:%s\" [color=red]\n", pGraph.pNodes[i].name, iDistance);
                } else {
                    dotFile.printf("\"Node %s:%s\"\n", pGraph.pNodes[i].name, iDistance);
                }
            }
            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    private static long getNodeIdWithMinDistance(long[] distances, int[] visited, long n) {
        long min = INFINITY_VALUE;
        long minIndex = -1;
        for (long u = 0; u < n; u++) {
            if (visited[(int) u] == 0 && distances[(int) u] <= min) {
                min = distances[(int) u];
                minIndex = u;
            }
        }
        assert minIndex != -1;
        return minIndex;
    }

    private static void PrintTableLine(Graph pGraph) {
        System.out.printf("\t-----------");
        for (long i = 0; i < pGraph.n; i++) {
            System.out.printf("---------");
        }
        System.out.printf("\n");
    }

    private static void PrintDistancesAndVisited(Graph pGraph, long[] distances, int[] visited, long[] preNodeIds) {
        PrintTableLine(pGraph);

        System.out.printf("\tnode id:   ");
        for (long i = 0; i < pGraph.n; i++) {
            System.out.printf("%9d", i);
        }
        System.out.printf("\n");

        PrintTableLine(pGraph);

        System.out.printf("\tdistances: ");
        for (int i = 0; i < pGraph.n; i++) {
            if (distances[i] == INFINITY_VALUE) {
                System.out.printf("%9s", "INF");
            } else {
                System.out.printf("%9d", distances[i]);
            }
        }
        System.out.printf("\n");

        System.out.printf("\tvisited:   ");
        for (int i = 0; i < pGraph.n; i++) {
            System.out.printf("%9d", visited[i]);
        }
        System.out.printf("\n");

        if (preNodeIds != null) {
            System.out.printf("\tpreNodeIds:");
            for (int i = 0; i < pGraph.n; i++) {
                System.out.printf("%9d", preNodeIds[i]);
            }
        }

        System.out.printf("\n");

        PrintTableLine(pGraph);

        System.out.printf("\n");
    }

    private static long imgCnt = 0;

    public static void Dijkstra(Graph pGraph, long startNodeId) {
        assert IsLegalNodeNum(pGraph, startNodeId);

        long[] distances = pGraph.distances;
        int[] visited = new int[(int) pGraph.n];

        imgCnt = 0;

        //
        for (int i = 0; i < pGraph.n; i++) {
            distances[i] = INFINITY_VALUE;
            visited[i] = 0;
        }

        if (pGraph.isDirected) {
            GenOneImage(pGraph, "DijkstraDirected", "images/DijkstraDirected", imgCnt, visited);
        } else {
            GenOneImage(pGraph, "DijkstraUndirected", "images/DijkstraUndirected", imgCnt, visited);
        }
        //
        distances[(int) startNodeId] = 0;
        // Find the shortest distances
        for (long i = 0; i < pGraph.n; i++) {
            System.out.printf("============================================== Step %d ==============================================\n\n", i + 1);
            int u = (int) getNodeIdWithMinDistance(distances, visited, pGraph.n);
            PrintDistancesAndVisited(pGraph, distances, visited, null);

            visited[u] = 1;
            System.out.printf("Node %d is selected\n\n", u);

            imgCnt++;

            if (pGraph.isDirected) {
                GenOneImage(pGraph, "DijkstraDirected", "images/DijkstraDirected", imgCnt, visited);
            } else {
                GenOneImage(pGraph, "DijkstraUndirected", "images/DijkstraUndirected", imgCnt, visited);
            }
            boolean changed = false;
            for (int v = 0; v < pGraph.n; v++) {
                if (visited[v] == 0 && MatrixElement(pGraph, u, v) != 0 && distances[u] != INFINITY_VALUE) {
                    if (distances[u] + MatrixElement(pGraph, u, v) < distances[v]) {
                        System.out.printf("Updating distances[%d]: %d --> ... --> %d --> %d; distance from %d to %d is %d\n\n", v,
                                startNodeId, u, v, u, v, MatrixElement(pGraph, u, v));
                        distances[v] = distances[u] + MatrixElement(pGraph, u, v);
                        changed = true;
                    }
                }
            }
            if (changed) {
                imgCnt++;

                if (pGraph.isDirected) {
                    GenOneImage(pGraph, "DijkstraDirected", "images/DijkstraDirected", imgCnt, visited);
                } else {
                    GenOneImage(pGraph, "DijkstraUndirected", "images/DijkstraUndirected", imgCnt, visited);
                }
            }
            PrintDistancesAndVisited(pGraph, distances, visited, null);
        }
        // Output the shortest distances
        for (int v = 0; v < pGraph.n; v++) {
            if (distances[v] == INFINITY_VALUE) {
                System.out.printf("Shortest path from node %s to node %s: INF \n",
                        pGraph.pNodes[(int) startNodeId].name,
                        pGraph.pNodes[v].name);
            } else {
                System.out.printf("Shortest path from node %s to node %s: %d\n",
                        pGraph.pNodes[(int) startNodeId].name,
                        pGraph.pNodes[v].name,
                        distances[v]);
            }
        }
    }
}
