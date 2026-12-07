import java.io.FileNotFoundException;
import java.io.PrintStream;

/*
    Java port of Graph.c / Graph.h (adjacency-matrix based graph).

    AdjMatrixElementTy is long.
 */
public class Graph {
    static final long CONNECTED = 1;

    // Max length of an identifier (e.g., a graph node's name)
    static final int MAX_ID_LEN = 127;

    // Storing information of a graph node
    static class GraphNode {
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
    long[] pAdjMatrix;
    /*
       Memory Layout
                        ---------------------------
                        pNodes[n-1]


                        pNodes[1]
       pNodes ----->    pNodes[0]
                       ----------------------------
                        GraphNode[n] on Heap
     */
    GraphNode[] pNodes;
    // number of nodes
    long n;
    // whether it is a directed graph
    boolean isDirected;

    // 0 <= u < n,  0 <= v < n
    // ELement(u, v) is (n * u + v) elements away from Element(0, 0)
    // (the macro MatrixElement(pGraph, u, v) in C; here a getter and a setter)
    static long MatrixElement(Graph pGraph, long u, long v) {
        return pGraph.pAdjMatrix[(int) (pGraph.n * u + v)];
    }

    static void SetMatrixElement(Graph pGraph, long u, long v, long val) {
        pGraph.pAdjMatrix[(int) (pGraph.n * u + v)] = val;
    }

    /*
        Create a graph which can contain n nodes
     */
    static Graph CreateGraph(long n, boolean isDirected) {
        assert n > 0;
        Graph pGraph = new Graph();
        // Java arrays are zero-initialized (memset() in C)
        pGraph.pAdjMatrix = new long[(int) (n * n)];
        pGraph.pNodes = new GraphNode[(int) n];
        for (int i = 0; i < n; i++) {
            pGraph.pNodes[i] = new GraphNode();
        }
        pGraph.n = n;
        pGraph.isDirected = isDirected;

        return pGraph;
    }

    // In C, the heap memory is freed here; in Java, the garbage collector does it.
    static void ReleaseGraph(Graph pGraph) {
        assert pGraph != null;
        pGraph.pNodes = null;
        pGraph.pAdjMatrix = null;
    }

    static boolean IsLegalNodeNum(Graph pGraph, long u) {
        return (u >= 0) && (u < pGraph.n);
    }

    /*
        Add an undirected edge between u and v
     */
    static void GraphAddUndirectedEdge(Graph pGraph, long u, long v, long val) {
        if (IsLegalNodeNum(pGraph, u) && IsLegalNodeNum(pGraph, v)) {
            SetMatrixElement(pGraph, u, v, val);
            SetMatrixElement(pGraph, v, u, val);
        }
    }

    /*
        Add a directed edge from u to v
     */
    static void GraphAddDirectedEdge(Graph pGraph, long u, long v, long val) {
        if (IsLegalNodeNum(pGraph, u) && IsLegalNodeNum(pGraph, v)) {
            SetMatrixElement(pGraph, u, v, val);
        }
    }

    /*
        Add a directed edge from u to v, or an undirected edge between u and v
     */
    static void GraphAddEdge(Graph pGraph, long u, long v, long val) {
        if (pGraph.isDirected) {
            GraphAddDirectedEdge(pGraph, u, v, val);
        } else {
            GraphAddUndirectedEdge(pGraph, u, v, val);
        }
    }

    static void GraphAddNode(Graph pGraph, long u, String name) {
        if (IsLegalNodeNum(pGraph, u)) {
            pGraph.pNodes[(int) u].name = name;
        }
    }

    // for debugging
    static void PrintGraph(Graph pGraph) {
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

    static void GenOneImage(Graph pGraph, String graphName, String fileName, long seqNo, int[] visited) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Graph2Dot(pGraph, dotFileName, graphName, pGraph.isDirected, false, visited, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        Sys.system(command);
    }

// #if 0
/*
    // 'static long cnt' inside NonRecursiveDFS() in C
    static long nonRecursiveDfsCnt = 0;

    //
    //  Please complete the code in Q1-Q5:
    //
    //  Q1:  create a data stack
    //  Q2:  push u onto the data stack
    //  Q3:  test whether the data stack is empty
    //  Q4:  push v onto the data stack
    //  Q5:  free the heap space occupied by the data stack
    //
    static void NonRecursiveDFS(Graph pGraph, long u) {
        assert IsLegalNodeNum(pGraph, u);

        int[] visited = new int[(int) pGraph.n];
        Stack pStack = ______Q1______;
        assert pStack != null;

        for (long i = 0; i < pGraph.n; i++) {
            visited[(int) i] = 0;
        }
        GenOneImage(pGraph, "dfs", "images/NonRecursiveDFS", nonRecursiveDfsCnt, visited);
        System.out.printf("\n\t\t\t\tpush %d\n", u);
        ______Q2______;

        while (______Q3______) {
            System.out.printf("\n");
            Stack.PrintStack(pStack);
            long curNodeId = Stack.StackPop(pStack);
            System.out.printf("\t\t\t\tpop %d\n", curNodeId);
            if (visited[(int) curNodeId] == 0) {
                visited[(int) curNodeId] = 1;
                System.out.printf("\t\t\t\t\t\tvisiting %s\n", pGraph.pNodes[(int) curNodeId].name);

                nonRecursiveDfsCnt++;
                GenOneImage(pGraph, "dfs", "images/NonRecursiveDFS", nonRecursiveDfsCnt, visited);

                //for (long v = 0; v < pGraph.n; v++) {
                for (long v = pGraph.n - 1; v >= 0; v--) {
                    if (MatrixElement(pGraph, curNodeId, v) == CONNECTED && visited[(int) v] == 0) {
                        ______Q4______;
                        System.out.printf("\t\t\t\tpush %d\n", v);
                    }
                }
            }
        }
        System.out.printf("\n");
        ______Q5______;
    }
*/
// #endif

    // 'static long i' inside DepthFirstSearch() in C
    static long dfsImageCnt = 0;

    static void DepthFirstSearch(Graph pGraph, long u, int[] visited) {
        visited[(int) u] = 1;
        pGraph.pNodes[(int) u].onstack = true;
        System.out.printf("visiting %s\n", pGraph.pNodes[(int) u].name);

        dfsImageCnt++;
        GenOneImage(pGraph, "dfs", "images/RecursiveDFS", dfsImageCnt, visited);

        // recursively visit the adjacent nodes of u, if they have not been visited yet
        for (long v = 0; v < pGraph.n; v++) {
            if (MatrixElement(pGraph, u, v) == CONNECTED && visited[(int) v] == 0) {
                DepthFirstSearch(pGraph, v, visited);
            }
        }
        pGraph.pNodes[(int) u].onstack = false;
    }

    static void RecursiveDFS(Graph pGraph, long u) {
        int[] visited = new int[(int) pGraph.n];
        for (long v = 0; v < pGraph.n; v++) {
            visited[(int) v] = 0;
            pGraph.pNodes[(int) v].onstack = false;
        }
        GenOneImage(pGraph, "dfs", "images/RecursiveDFS", 0, visited);
        DepthFirstSearch(pGraph, u, visited);
        System.out.printf("\n");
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
    static void Graph2Dot(Graph pGraph,
                          String filePath,
                          String graphName,
                          boolean isDirectedGraph,
                          boolean displayLabel,
                          int[] visited,
                          boolean displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintStream dotFile = new PrintStream(filePath)) {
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
            for (long i = 0; i < pGraph.n; i++) {
                GraphNode node = pGraph.pNodes[(int) i];
                if (displayVisited && visited != null && visited[(int) i] != 0) {
                    if (node.onstack) {
                        dotFile.printf("\"%s\" [color=red] [shape=box]\n", node.name);
                    } else {
                        dotFile.printf("\"%s\" [color=red]\n", node.name);
                    }
                } else {
                    if (node.onstack) {
                        dotFile.printf("\"%s\"  [shape=box]\n", node.name);
                    } else {
                        dotFile.printf("\"%s\"\n", node.name);
                    }
                }
            }

            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: do nothing
        }
    }
}
