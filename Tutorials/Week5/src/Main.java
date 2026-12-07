public class Main {
    static final int NUM_OF_NODES = 8;

    public static void main(String[] args) {
        // Create a directed graph with 8 nodes
        Graph pGraph = Graph.CreateGraph(NUM_OF_NODES, true);

        //String[] nodeNames = {"A", "B", "C", "D", "E", "F", "G", "H"};
        String[] nodeNames = {"0", "1", "2", "3", "4", "5", "6", "7"};

        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            Graph.GraphAddNode(pGraph, u, nodeNames[(int) u]);
        }
        // edges: source node id, target node id, value of the edge
        long[][] edges = {
            {3, 0, Graph.CONNECTED},
            {0, 2, Graph.CONNECTED},
            {0, 4, Graph.CONNECTED},
            {4, 2, Graph.CONNECTED},

            {2, 5, Graph.CONNECTED},
            {2, 1, Graph.CONNECTED},
            {2, 6, Graph.CONNECTED},
            {1, 5, Graph.CONNECTED},
            {6, 7, Graph.CONNECTED},
        };

        // Add edges
        for (int i = 0; i < edges.length; i++) {
            Graph.GraphAddEdge(pGraph, edges[i][0], edges[i][1], edges[i][2]);
        }

        Graph.PrintGraph(pGraph);

        // create a sub-directory 'images' (if it is not present) in the current directory
        Sys.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Sys.system("rm -f images/*.dot images/*.png");

        long u = 3;

        System.out.printf("RecursiveDFS() starting from node %d:\n\n", u);
        Graph.RecursiveDFS(pGraph, u);

        System.out.printf("\n\nNonRecursiveDFS() starting from node %d:\n", u);
        // (__LINE__ + 1) and __FILE__ in C: the current line number + 1 and the source file name
        System.out.printf("After completing the code in Q1-Q5 (Graph.java), please also uncomment line %d in %s:\n\n", (new Throwable().getStackTrace()[0].getLineNumber() + 1), "src/" + new Throwable().getStackTrace()[0].getFileName());
        //Graph.NonRecursiveDFS(pGraph, u);

        Graph.ReleaseGraph(pGraph);
    }
}
