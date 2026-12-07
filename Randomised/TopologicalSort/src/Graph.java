import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/*
    A graph based on an adjacency matrix (AdjMatrixElementTy is long).

    The C function names (CreateGraph(), GraphAddEdge(pGraph, u, v, val), ...) are kept as static methods.
 */
public class Graph {

    public static final long CONNECTED = 1;

    // Max length of an identifier (e.g., a graph node's name) 
    static final int MAX_ID_LEN = 127;

    // Storing information of a graph node
    static class GraphNode {
        String name = "";
        // for topological sorting
        long inDegree;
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
    private static long MatrixElement(Graph pGraph, long u, long v) {
        return pGraph.pAdjMatrix[(int) (pGraph.n * u + v)];
    }

    private static void SetMatrixElement(Graph pGraph, long u, long v, long val) {
        pGraph.pAdjMatrix[(int) (pGraph.n * u + v)] = val;
    }

    ///////////////////////////// random numbers (C: srandom() and random()) /////////////////////////////
    private static Random rng = new Random(0);

    /*
        Like C's srandom(seed): set the seed for a new sequence of pseudo-random integers.
        main() calls srandom(time(NULL)), i.e., the number of seconds since the Epoch.
        (java.util.Random is a different generator, so the sequence differs from glibc's.)
     */
    public static void srandom(long seed) {
        rng = new Random(seed);
    }

    // Like C's random(): returns a random number in the range from 0 to ((2**31) - 1)
    public static long random() {
        return rng.nextInt() & 0x7FFFFFFFL;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////////////

    /*
        Create a graph which can contain n nodes
     */
    public static Graph CreateGraph(long n, boolean isDirected) {
        assert n > 0;
        Graph pGraph = new Graph();
        // Java arrays are zero-initialized (C: malloc() + memset())
        pGraph.pAdjMatrix = new long[(int) (n * n)];
        pGraph.pNodes = new GraphNode[(int) n];
        for (int i = 0; i < n; i++) {
            pGraph.pNodes[i] = new GraphNode();
        }
        pGraph.n = n;
        pGraph.isDirected = isDirected;

        return pGraph;
    }

    // In C: free(); in Java, the garbage collector reclaims unreachable objects
    public static void ReleaseGraph(Graph pGraph) {
        assert pGraph != null;
        pGraph.pNodes = null;
        pGraph.pAdjMatrix = null;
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
            // like snprintf(..., MAX_ID_LEN, "%s", name): at most MAX_ID_LEN - 1 characters
            pGraph.pNodes[(int) u].name = name.length() < MAX_ID_LEN ? name : name.substring(0, MAX_ID_LEN - 1);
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

    // Execute the command in a child process (like C's system(), fork() + exec() on Linux)
    static int system(String command) {
        try {
            return new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start().waitFor();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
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

        system(command);

    }

    /*

    digraph topoSort {
    "Job 0_In=0" -> {"Job 2_In=0"} [style=invis]
    "Job 0_In=0" -> {"Job 3_In=0"} [style=invis]
    "Job 0_In=0" -> {"Job 4_In=0"} [style=invis]
    "Job 1_In=0" -> {"Job 3_In=0"} [style=invis]
    "Job 1_In=0" -> {"Job 4_In=0"} [style=invis]
    "Job 2_In=0" -> {"Job 5_In=0"} [style=invis]
    "Job 2_In=0" -> {"Job 6_In=0"} [style=invis]
    "Job 3_In=0" -> {"Job 2_In=0"} [style=invis]
    "Job 3_In=0" -> {"Job 6_In=0"} [style=invis]
    "Job 3_In=0" -> {"Job 7_In=0"} [style=invis]
    "Job 4_In=0" -> {"Job 7_In=0"} [style=invis]
    "Job 4_In=0" -> {"Job 8_In=3"} [style=invis]
    "Job 5_In=0" -> {"Job 8_In=3"} 
    "Job 6_In=0" -> {"Job 8_In=3"} 
    "Job 7_In=0" -> {"Job 8_In=3"} 
    "Job 0_In=0" [color=red]
    "Job 1_In=0" [color=red]
    "Job 2_In=0" [color=red]
    "Job 3_In=0" [color=red]
    "Job 4_In=0" [color=red]
    "Job 5_In=0"
    "Job 6_In=0"
    "Job 7_In=0"
    "Job 8_In=3"
    }
     */

    public static void Graph2Dot(Graph pGraph, 
                                 String filePath,
                                 String graphName,
                                 boolean isDirectedGraph,
                                 boolean displayLabel,
                                 int[] visited,
                                 boolean displayVisited) {
        try (PrintWriter dotFile = new PrintWriter(Files.newBufferedWriter(Path.of(filePath)))) {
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
                        String edgeStyleStr = "";
                        if (visited != null && visited[(int) u] != 0) {
                            edgeStyleStr = "[style=invis]";
                        }
                        dotFile.printf("\"%s_In=%d\" %s {\"%s_In=%d\"} %s", 
                                       pGraph.pNodes[(int) u].name, pGraph.pNodes[(int) u].inDegree,
                                       edgeConnectorStr, 
                                       pGraph.pNodes[(int) v].name, pGraph.pNodes[(int) v].inDegree,
                                       edgeStyleStr);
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
                    dotFile.printf("\"%s_In=%d\" [color=red]\n", 
                                   pGraph.pNodes[i].name,
                                   pGraph.pNodes[i].inDegree);
                } else {
                    dotFile.printf("\"%s_In=%d\"\n", 
                                   pGraph.pNodes[i].name,
                                   pGraph.pNodes[i].inDegree);
                }
            }
            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C: silently ignore it if the file cannot be opened
        }
    }

    static final long ILLEGAL_NODE_ID = -1;

    private static void EnqueueNodeIds(long[] nodeIds, long count, Queue pQueue, boolean randomly) {
        if (randomly) {
            long x;
            long n = 0;
            while (n < count) {
                x = random();
                x %= count;
                // If nodeIds[x] has not been processed yet
                if (nodeIds[(int) x] != ILLEGAL_NODE_ID) {
                    Queue.QueueEnqueue(pQueue, nodeIds[(int) x]);
                    nodeIds[(int) x] = ILLEGAL_NODE_ID;
                    n++;
                }
            }
        } else {
            for (int i = 0; i < count; i++) {
                Queue.QueueEnqueue(pQueue, nodeIds[i]);
            }
        }
    }

    public static long GetInDegree(Graph pGraph, long v) {
        assert IsLegalNodeNum(pGraph, v);
        long inDegree = 0;
        for (long u = 0; u < pGraph.n; u++) {
            if (MatrixElement(pGraph, u, v) != 0) {
                inDegree++;
            }
        }
        return inDegree;
    }

    private static long topoImageCnt = 0;

    public static void TopologicalSort(Graph pGraph) {
        int[] visited = new int[(int) pGraph.n];
        long[] nodeIds = new long[(int) pGraph.n];

        for (int v = 0; v < pGraph.n; v++) {
            pGraph.pNodes[v].inDegree = GetInDegree(pGraph, v);
            visited[v] = 0;
        }

        topoImageCnt++;
        GenOneImage(pGraph, "TopologicalSort", "images/TopologicalSort", topoImageCnt, visited);

        Queue pQueue = Queue.CreateQueue();

        // number of nodes waiting to be enqueued
        long waitingCount = 0;
        for (int v = 0; v < pGraph.n; v++) {
            if (pGraph.pNodes[v].inDegree == 0) {
                // Start from the nodes that don't have any predecessor
                nodeIds[(int) waitingCount] = v;
                waitingCount++;
            }
        } 
        // enqueue node ids randomly
        EnqueueNodeIds(nodeIds, waitingCount, pQueue, true);

        // the number of nodes in the topological order list
        long sortedNodesCount = 0;
        while (!Queue.QueueIsEmpty(pQueue)) {
            int u = (int) Queue.QueueDequeue(pQueue);
            System.out.printf("%s\n", pGraph.pNodes[u].name);

            waitingCount = 0;
            for (int v = 0; v < pGraph.n; v++) {
                if (MatrixElement(pGraph, u, v) != 0) {
                    pGraph.pNodes[v].inDegree--;
                    // When inDegrees[v] is 0, it means all its predecessors have been visited
                    if (pGraph.pNodes[v].inDegree == 0) {
                        nodeIds[(int) waitingCount] = v;
                        waitingCount++;
                    }
                }
            }
            // enqueue node ids randomly
            EnqueueNodeIds(nodeIds, waitingCount, pQueue, true);
            sortedNodesCount++;
            // Generate the image
            visited[u] = 1;
            topoImageCnt++;
            GenOneImage(pGraph, "TopologicalSort", "images/TopologicalSort", topoImageCnt, visited);
        }

        if (sortedNodesCount != pGraph.n) {
            System.out.printf("\n\nThe graph is cyclic.\n\n");
        } 

        Queue.ReleaseQueue(pQueue);
    }
}
