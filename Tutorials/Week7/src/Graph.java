import java.io.FileNotFoundException;
import java.io.PrintStream;

/*
    Java port of Graph.c / Graph.h (adjacency-matrix based graph).

    AdjMatrixElementTy is long (also see INFINITY_VALUE).
 */
public class Graph {
    // INFINITY_VALUE must align with the type of AdjMatrixElementTy (LONG_MAX in C)
    static final long INFINITY_VALUE = Long.MAX_VALUE;

    static final long CONNECTED = 1;

    // Max length of an identifier (e.g., a graph node's name)
    static final int MAX_ID_LEN = 127;

    // Storing information of a graph node
    static class GraphNode {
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
    // Added for Dijkstra
    long[] distances;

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
        pGraph.distances = new long[(int) n];

        return pGraph;
    }

    // In C, the heap memory is freed here; in Java, the garbage collector does it.
    static void ReleaseGraph(Graph pGraph) {
        assert pGraph != null;
        pGraph.pNodes = null;
        pGraph.pAdjMatrix = null;
        pGraph.distances = null;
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

        Graph2Dot(pGraph, dotFileName, graphName, pGraph.isDirected, true, visited, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        // Execute the command in a child process (fork() + exec() on Linux)
        Sys.system(command);
    }

    static String GenerateDistanceStr(Graph pGraph, long u) {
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
            for (long i = 0; i < pGraph.n; i++) {
                String iDistance = GenerateDistanceStr(pGraph, i);
                if (displayVisited && visited != null && visited[(int) i] != 0) {
                    dotFile.printf("\"Node %s:%s\" [color=red]\n", pGraph.pNodes[(int) i].name, iDistance);
                } else {
                    dotFile.printf("\"Node %s:%s\"\n", pGraph.pNodes[(int) i].name, iDistance);
                }
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: do nothing
        }
    }

    static long getNodeIdWithMinDistance(long[] distances, int[] visited, long n) {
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

    static void PrintTableLine(Graph pGraph) {
        System.out.printf("\t-----------");
        for (long i = 0; i < pGraph.n; i++) {
            System.out.printf("---------");
        }
        System.out.printf("\n");
    }

    static void PrintDistancesAndVisited(Graph pGraph, long[] distances, int[] visited, long[] preNodeIds) {
        PrintTableLine(pGraph);

        System.out.printf("\tnode id:   ");
        for (long i = 0; i < pGraph.n; i++) {
            System.out.printf("%9d", i);
        }
        System.out.printf("\n");

        PrintTableLine(pGraph);

        System.out.printf("\tdistances: ");
        for (long i = 0; i < pGraph.n; i++) {
            if (distances[(int) i] == INFINITY_VALUE) {
                System.out.printf("%9s", "INF");
            } else {
                System.out.printf("%9d", distances[(int) i]);
            }
        }
        System.out.printf("\n");

        System.out.printf("\tvisited:   ");
        for (long i = 0; i < pGraph.n; i++) {
            System.out.printf("%9d", visited[(int) i]);
        }
        System.out.printf("\n");

        if (preNodeIds != null) {
            System.out.printf("\tpreNodeIds:");
            for (long i = 0; i < pGraph.n; i++) {
                System.out.printf("%9d", preNodeIds[(int) i]);
            }
        }

        System.out.printf("\n");

        PrintTableLine(pGraph);

        System.out.printf("\n");
    }

    // 'static long cnt' inside Dijkstra() in C
    static long dijkstraCnt = 0;

    static void Dijkstra(Graph pGraph, long startNodeId) {
        assert IsLegalNodeNum(pGraph, startNodeId);

        long[] distances = pGraph.distances;
        int[] visited = new int[(int) pGraph.n];

        //
        for (long i = 0; i < pGraph.n; i++) {
            distances[(int) i] = INFINITY_VALUE;
            visited[(int) i] = 0;
        }

        GenOneImage(pGraph, "Dijkstra", "images/Dijkstra", dijkstraCnt, visited);
        //
        distances[(int) startNodeId] = 0;
        // Find the shortest distances
        for (long i = 0; i < pGraph.n; i++) {
            System.out.printf("============================================== Step %d ==============================================\n\n", i+1);
            long u = getNodeIdWithMinDistance(distances, visited, pGraph.n);
            PrintDistancesAndVisited(pGraph, distances, visited, null);

            visited[(int) u] = 1;
            System.out.printf("Node %d is selected\n\n", u);

            dijkstraCnt++;
            GenOneImage(pGraph, "Dijkstra", "images/Dijkstra", dijkstraCnt, visited);

            boolean changed = false;
            for (long v = 0; v < pGraph.n; v++) {
                if (visited[(int) v] == 0 && MatrixElement(pGraph, u, v) != 0 && distances[(int) u] != INFINITY_VALUE) {
                    if (distances[(int) u] + MatrixElement(pGraph, u, v) < distances[(int) v]) {
                        System.out.printf("Updating distances[%d]: %d --> ... --> %d --> %d; distance from %d to %d is %d\n\n", v,
                                startNodeId, u, v, u, v, MatrixElement(pGraph, u, v));
                        distances[(int) v] = distances[(int) u] + MatrixElement(pGraph, u, v);
                        changed = true;
                    }
                }
            }
            if (changed) {
                dijkstraCnt++;
                GenOneImage(pGraph, "Dijkstra", "images/Dijkstra", dijkstraCnt, visited);
            }
            PrintDistancesAndVisited(pGraph, distances, visited, null);
        }
        // Output the shortest distances
        for (long v = 0; v < pGraph.n; v++) {
            if (distances[(int) v] == INFINITY_VALUE) {
                System.out.printf("Shortest path from node %s to node %s: INF \n",
                        pGraph.pNodes[(int) startNodeId].name,
                        pGraph.pNodes[(int) v].name);
            } else {
                System.out.printf("Shortest path from node %s to node %s: %d\n",
                        pGraph.pNodes[(int) startNodeId].name,
                        pGraph.pNodes[(int) v].name,
                        distances[(int) v]);
            }
        }
    }

// #if 0
/*
    //
    //  Please complete the code in Q1-Q5.
    //
    //  Q1:  test whether u and v are the same node or not
    //  Q2:  get v's predecessor and save the predecessor's node id in v
    //  Q3:  get the name of node nid
    //  Q4:  set node startNodeId to be the predecessor of itself
    //  Q5:  set node u to be the predecessor of node v
    //

    //
    //  Display the path from u to v.
    //
    static void DisplayPath(Graph pGraph, long[] preNodeIds, long u, long v) {
        Stack pStack = Stack.CreateStack();
        Stack.StackPush(pStack, v);
        while (______Q1______) {
            ______Q2______;
            Stack.StackPush(pStack, v);
        }
        System.out.printf("\t");
        while (!Stack.StackIsEmpty(pStack)) {
            long nid = Stack.StackPop(pStack);
            System.out.printf("%s",  ______Q3______);
            if (!Stack.StackIsEmpty(pStack)) {
                System.out.printf(" --> ");
            }
        }
        System.out.printf("\n");
        Stack.ReleaseStack(pStack);

    }

    static final long NO_PRE_NODE = -1;

    // 'static long cnt' inside Dijkstra2() in C
    static long dijkstra2Cnt = 0;

    static void Dijkstra2(Graph pGraph, long startNodeId) {
        assert IsLegalNodeNum(pGraph, startNodeId);

        long[] distances = pGraph.distances;
        int[] visited = new int[(int) pGraph.n];
        long[] preNodeIds = new long[(int) pGraph.n];

        //
        for (long i = 0; i < pGraph.n; i++) {
            distances[(int) i] = INFINITY_VALUE;
            visited[(int) i] = 0;
            preNodeIds[(int) i] = NO_PRE_NODE;
        }
        GenOneImage(pGraph, "Dijkstra2", "images/Dijkstra2", dijkstra2Cnt, visited);
        //
        distances[(int) startNodeId] = 0;
        ______Q4______;

        for (long i = 0; i < pGraph.n; i++) {
            long u = getNodeIdWithMinDistance(distances, visited, pGraph.n);
            visited[(int) u] = 1;

            dijkstra2Cnt++;
            GenOneImage(pGraph, "Dijkstra2", "images/Dijkstra2", dijkstra2Cnt, visited);

            for (long v = 0; v < pGraph.n; v++) {
                if (visited[(int) v] == 0 && MatrixElement(pGraph, u, v) != 0 && distances[(int) u] != INFINITY_VALUE) {
                    if (distances[(int) u] + MatrixElement(pGraph, u, v) < distances[(int) v]) {
                        distances[(int) v] = distances[(int) u] + MatrixElement(pGraph, u, v);
                        ______Q5______;
                    }
                }
            }
        }

        for (long v = 0; v < pGraph.n; v++) {
            if (distances[(int) v] == INFINITY_VALUE) {
                System.out.printf("Shortest path from node %s to node %s: INF \n",
                        pGraph.pNodes[(int) startNodeId].name,
                        pGraph.pNodes[(int) v].name);
            } else {
                System.out.printf("Shortest path from node %s to node %s: %d\n",
                        pGraph.pNodes[(int) startNodeId].name,
                        pGraph.pNodes[(int) v].name,
                        distances[(int) v]);
                DisplayPath(pGraph, preNodeIds, startNodeId, v);
            }
        }
    }
*/
// #endif
}
