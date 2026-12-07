public class Main {

    private static final int NUM_OF_NODES = 8;

    public static void main(String[] args) {
        // Create a directed graph with 8 nodes
        Graph pGraph = Graph.CreateGraph(NUM_OF_NODES, true);

        //String[] nodeNames = {"A", "B", "C", "D", "E", "F", "G", "H"};
        String[] nodeNames = {"0", "1", "2", "3", "4", "5", "6", "7"};

        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            Graph.GraphAddNode(pGraph, u, nodeNames[(int) u]);
        }
        // edges: source node id, target/destination node id, value of the edge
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
        for (long i = 0; i < edges.length; i++) {
            Graph.GraphAddEdge(pGraph, edges[(int) i][0], edges[(int) i][1], edges[(int) i][2]);
        }

        Graph.PrintGraph(pGraph);

        // create a sub-directory 'images' (if it is not present) in the current directory
        Graph.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Graph.system("rm -f images/*.dot images/*.png");

        Graph.GenOneImage(pGraph, "OurDirectedGraph", "images/OurDirectedGraph", 0, null);

        Graph.ReleaseGraph(pGraph);
    }
}
