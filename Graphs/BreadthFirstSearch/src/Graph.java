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

    private Graph(long n, boolean isDirected) {
        this.n = n;
        this.isDirected = isDirected;
        // In Java, arrays are zero-initialized (like memset(..., 0, ...) in C)
        this.pAdjMatrix = new long[(int) (n * n)];
        this.pNodes = new GraphNode[(int) n];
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

        Graph2Dot(pGraph, dotFileName, graphName, pGraph.isDirected, false, visited, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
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

    Week5$ dot -T png images/RecursiveDFS_0000.dot -o images/RecursiveDFS_0000.png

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
                    if (val != 0) {
                        dotFile.printf("\"%s\" %s {\"%s\"}",
                                pGraph.pNodes[(int) u].name,
                                edgeConnectorStr,
                                pGraph.pNodes[(int) v].name);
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
                if (displayVisited && visited != null && visited[i] != 0) {
                    dotFile.printf("\"%s\" [color=red]\n", pGraph.pNodes[i].name);
                } else {
                    dotFile.printf("\"%s\"\n", pGraph.pNodes[i].name);
                }
            }
            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    private static long dfsImageCnt = 0;

    /*
    // #if 0
    public static void BreadthFirstSearch2(Graph pGraph, long u, int[] visited) {
        assert IsLegalNodeNum(pGraph, u);

        Queue pQueue = Queue.CreateQueue();

        Queue.QueueEnqueue(pQueue, u);
        visited[(int) u] = 1;
        while (!Queue.QueueIsEmpty(pQueue)) {
            System.out.printf("\t\t\t");
            Queue.PrintQueue(pQueue);
            long curNodeId = Queue.QueueDequeue(pQueue);
            System.out.printf("visiting %s \n", pGraph.pNodes[(int) curNodeId].name);
            for (long v = 0; v < pGraph.n; v++) {
                if (MatrixElement(pGraph, curNodeId, v) == CONNECTED && visited[(int) v] == 0) {
                    Queue.QueueEnqueue(pQueue, v);
                    visited[(int) v] = 1;
                }
            }

        }
        System.out.printf("\n");
        Queue.ReleaseQueue(pQueue);
    }
    // #endif
    */

    public static void BreadthFirstSearch(Graph pGraph, long u, int[] visited) {
        assert IsLegalNodeNum(pGraph, u);

        Queue pQueue = Queue.CreateQueue();
        assert pQueue != null;

        Queue.QueueEnqueue(pQueue, u);
        while (!Queue.QueueIsEmpty(pQueue)) {
            System.out.printf("\t\t\t");
            Queue.PrintQueue(pQueue);
            long curNodeId = Queue.QueueDequeue(pQueue);
            if (visited[(int) curNodeId] == 0) {
                visited[(int) curNodeId] = 1;
                System.out.printf("visiting %s \n", pGraph.pNodes[(int) curNodeId].name);

                dfsImageCnt++;
                if (pGraph.isDirected) {
                    GenOneImage(pGraph, "BfsDirected", "images/BfsDirected", dfsImageCnt, visited);
                } else {
                    GenOneImage(pGraph, "BfsUndirected", "images/BfsUndirected", dfsImageCnt, visited);
                }

                for (long v = 0; v < pGraph.n; v++) {
                    if (MatrixElement(pGraph, curNodeId, v) == CONNECTED && visited[(int) v] == 0) {
                        Queue.QueueEnqueue(pQueue, v);
                    }
                }
            }
        }
        System.out.printf("\n");
        Queue.ReleaseQueue(pQueue);
    }

    public static void BFS(Graph pGraph) {
        int[] visited = new int[(int) pGraph.n];
        for (long v = 0; v < pGraph.n; v++) {
            visited[(int) v] = 0;
        }

        dfsImageCnt = 0;
        if (pGraph.isDirected) {
            GenOneImage(pGraph, "BfsDirected", "images/BfsDirected", dfsImageCnt, visited);
        } else {
            GenOneImage(pGraph, "BfsUndirected", "images/BfsUndirected", dfsImageCnt, visited);
        }

        for (long u = 0; u < pGraph.n; u++) {
            if (visited[(int) u] == 0) {
                System.out.printf("BreadthFirstSearch(%d)\n", u);
                BreadthFirstSearch(pGraph, u, visited);
            }
        }
        System.out.printf("\n");
    }
}
