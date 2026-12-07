import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*******************************************************************
    Graph.java (Java port of Graph.c / Graph.h)

    An undirected (or directed) graph stored as an adjacency matrix.

    C                                   Java
    ----------------------------------  -------------------------------
    struct Graph *CreateGraph(n, d)     new Graph(n, isDirected)
    ReleaseGraph(pGraph)                (garbage collector)
    GraphAddUndirectedEdge(pGraph,...)  graph.addUndirectedEdge(...)
    GraphAddDirectedEdge(pGraph,...)    graph.addDirectedEdge(...)
    GraphAddEdge(pGraph,...)            graph.addEdge(...)
    GraphAddNode(pGraph,...)            graph.addNode(...)
    PrintGraph(pGraph)                  graph.printGraph()
    Graph2Dot(pGraph,...)               graph.graph2Dot(...)
    GenOneImage(pGraph,...)             graph.genOneImage(...)
 *******************************************************************/
public class Graph {
    // typedef long AdjMatrixElementTy;   (a Java long is 64-bit, like a C long on 64-bit Linux)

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
    private final int n;
    // whether it is a directed graph
    private final boolean isDirected;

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
        this.isDirected = isDirected;
    }

    public boolean isDirected() {
        return isDirected;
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

    public void genOneImage(String graphName, String fileName, long seqNo, int[] visited) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        graph2Dot(dotFileName, graphName, isDirected, false, visited, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        System.out.printf("%s\n", command);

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
    public void graph2Dot(String filePath,
                          String graphName,
                          boolean isDirectedGraph,
                          boolean displayLabel,
                          int[] visited,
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
                        dotFile.printf("\"%s\" %s {\"%s\"}", 
                                       pNodes[u].name, 
                                       edgeConnectorStr, 
                                       pNodes[v].name);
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
            // if (displayVisited && visited != null) {
            //     for (int i = 0; i < n; i++) {
            //         if (visited[i] != 0) {
            //             dotFile.printf("\"%s\" [color=red]\n", pNodes[i].name);
            //         }
            //     }
            // }
            for (int i = 0; i < n; i++) {
                if (displayVisited && visited != null && visited[i] != 0) {
                    dotFile.printf("\"%s\" [color=red]\n", pNodes[i].name);
                } else {
                    dotFile.printf("\"%s\"\n", pNodes[i].name);
                }
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C: if fopen() fails, nothing is written
        }
    }
}
