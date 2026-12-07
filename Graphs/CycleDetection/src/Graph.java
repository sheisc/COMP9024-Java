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
        boolean onstack;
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

        digraph OutDirectedGraph {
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

        graph OutUndirectedGraph {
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
            for (int i = 0; i < pGraph.n; i++) {
                if (displayVisited && visited != null && visited[i] != 0) {
                    if (pGraph.pNodes[i].onstack) {
                        dotFile.printf("\"%s\" [color=red] [shape=box]\n", pGraph.pNodes[i].name);
                    } else {
                        dotFile.printf("\"%s\" [color=red]\n", pGraph.pNodes[i].name);
                    }
                } else {
                    if (pGraph.pNodes[i].onstack) {
                        dotFile.printf("\"%s\"  [shape=box]\n", pGraph.pNodes[i].name);
                    } else {
                        dotFile.printf("\"%s\"\n", pGraph.pNodes[i].name);
                    }
                }
            }
            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C: if fopen() fails, nothing is written
        }
    }

    // #if 1
    private static long dfsImageCnt = 0;

    private static void DepthFirstSearch(Graph pGraph, long u, int[] visited) {
        visited[(int) u] = 1;
        System.out.printf("visiting %s\n", pGraph.pNodes[(int) u].name);

        dfsImageCnt++;

        if (pGraph.isDirected) {
            GenOneImage(pGraph, "DfsDirected", "images/DfsDirected", dfsImageCnt, visited);
        } else {
            GenOneImage(pGraph, "DfsUndirected", "images/DfsUndirected", dfsImageCnt, visited);
        }

        // recursively visit the adjacent nodes of u, if they have not been visited yet
        for (long v = 0; v < pGraph.n; v++) {
            if (MatrixElement(pGraph, u, v) == CONNECTED && visited[(int) v] == 0) {
                DepthFirstSearch(pGraph, v, visited);
            }
        }
    }

    public static void RecursiveDFS(Graph pGraph) {
        int[] visited = new int[(int) pGraph.n];
        for (long v = 0; v < pGraph.n; v++) {
            visited[(int) v] = 0;
        }

        dfsImageCnt = 0;

        if (pGraph.isDirected) {
            GenOneImage(pGraph, "DfsDirected", "images/DfsDirected", dfsImageCnt, visited);
        } else {
            GenOneImage(pGraph, "DfsUndirected", "images/DfsUndirected", dfsImageCnt, visited);
        }

        for (long u = 0; u < pGraph.n; u++) {
            if (visited[(int) u] == 0) {
                DepthFirstSearch(pGraph, u, visited);
            }
        }
        System.out.printf("\n");
    }
    // #endif

    /*
        if v is already on stack
            return the number of nodes in a cycle
        else
            return 0
     */
    private static int GetNumOfNodesInCycle(Graph pGraph, long v, Stack pNodesOnStack) {
        // number of node in a cycle
        int n = 0;
        // whether v is on stack
        boolean isOnStack = false;
        // Get an iterator of the stack
        Stack.StackIterator it = Stack.GetIterator(pNodesOnStack);

        // visit each element
        while (Stack.HasNext(it)) {
            long nodeId = Stack.NextItem(it);
            n++;
            if (nodeId == v) {
                isOnStack = true;
                break;
                //return n;
            }
        }
        if (!isOnStack) {
            n = 0;
        }
        System.out.printf("\n----- Test whether node %d is on stack: NumOfNodesInCycle = %d -----\n", v, n);
        Stack.PrintStack(pNodesOnStack);
        System.out.printf("------------------------------------------------------------------\n\n");
        return n;
    }

    // Like '//#define  STOP_DETECTION_AT_FIRST_CYCLE' in C: set it to true to stop at the first cycle
    private static final boolean STOP_DETECTION_AT_FIRST_CYCLE = false;

    private static long cycles = 0;
    private static long imgCnt = 0;

    private static void PrintNodesInCycle(Graph pGraph, long v, Stack pNodesOnStack) {
        // Get an iterator of the stack
        Stack.StackIterator it = Stack.GetIterator(pNodesOnStack);

        cycles++;

        if (pGraph.isDirected) {
            System.out.printf("\n\t\t****************** Cycle %d detected (directed) *****************\n\t\t", cycles);
        } else {
            System.out.printf("\n\t\t****************** Cycle %d detected (undirected) *****************\n\t\t", cycles);
        }
        /*
            v == 2
            Stack: 6  7  4  2  0

            Nodes in a cycle:
            6 7 4 2

         */
        Stack.PrintStack(pNodesOnStack);
        System.out.printf("\t\tnode %d is on stack\n", v);
        System.out.printf("\t\tNodes in a cycle: \n\t\t");
        // visit each element
        while (Stack.HasNext(it)) {
            long nodeId = Stack.NextItem(it);
            System.out.printf("%d ", nodeId);
            if (nodeId == v) {
                break;
            }
        }
        System.out.printf("\n\t\t****************************************************************\n");
    }

    private static boolean DetectCycle(Graph pGraph, long u, int[] visited, Stack pNodesOnStack) {
        visited[(int) u] = 1;
        pGraph.pNodes[(int) u].onstack = true;
        // Push u onto the data stack
        Stack.StackPush(pNodesOnStack, u);

        imgCnt++;
        if (pGraph.isDirected) {
            GenOneImage(pGraph, "HasCycleDirected", "images/HasCycleDirected", imgCnt, visited);
        } else {
            GenOneImage(pGraph, "HasCycleUndirected", "images/HasCycleUndirected", imgCnt, visited);
        }
        boolean cycleDetected = false;

        // recursively visit the adjacent nodes of u, if they have not been visited yet
        for (long v = 0; v < pGraph.n; v++) {
            if (MatrixElement(pGraph, u, v) != 0) {
                if (visited[(int) v] == 0) {
                    if (DetectCycle(pGraph, v, visited, pNodesOnStack)) {
                        cycleDetected = true;
                        if (STOP_DETECTION_AT_FIRST_CYCLE) {
                            break;
                        }
                    }
                } else {
                    if (pGraph.pNodes[(int) v].onstack) {
                        int nodesInCycle = GetNumOfNodesInCycle(pGraph, v, pNodesOnStack);
                        if (nodesInCycle > 0) {
                            if (!pGraph.isDirected) {
                                /*
                                    In an undirected graph,

                                    an edge 'n0 -- n2' is represented as two directed edges:

                                        n0 -> n2
                                        n2 -> n0

                                    We should not treat n2 -> n0 and n0 -> n2 as a cycle in an undirected edge.
                                    So we need to check it here.
                                */
                                if (nodesInCycle == 2) {
                                    continue;
                                }
                            }
                            PrintNodesInCycle(pGraph, v, pNodesOnStack);
                            cycleDetected = true;
                            if (STOP_DETECTION_AT_FIRST_CYCLE) {
                                break;
                            }
                        }
                    }
                }
            }
        }
        Stack.StackPop(pNodesOnStack);
        pGraph.pNodes[(int) u].onstack = false;
        return cycleDetected;
    }

    public static boolean HasCycle(Graph pGraph) {
        boolean cyclic = false;
        int[] visited = new int[(int) pGraph.n];
        Stack pNodesOnStack = Stack.CreateStack();
        for (long v = 0; v < pGraph.n; v++) {
            visited[(int) v] = 0;
            pGraph.pNodes[(int) v].onstack = false;
        }

        imgCnt = 0;
        cycles = 0;
        if (pGraph.isDirected) {
            GenOneImage(pGraph, "HasCycleDirected", "images/HasCycleDirected", imgCnt, visited);
        } else {
            GenOneImage(pGraph, "HasCycleUndirected", "images/HasCycleUndirected", imgCnt, visited);
        }

        for (long u = 0; u < pGraph.n; u++) {
            if (visited[(int) u] == 0) {
                if (DetectCycle(pGraph, u, visited, pNodesOnStack)) {
                    cyclic = true;
                    if (STOP_DETECTION_AT_FIRST_CYCLE) {
                        break;
                    }
                }
            }
        }
        //assert(StackIsEmpty(pNodesOnStack));
        Stack.ReleaseStack(pNodesOnStack);
        return cyclic;
    }
}
