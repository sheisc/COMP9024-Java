/*******************************************************************
    Main.java (Java port of main.c)
 *******************************************************************/
public class Main {

    private static final int NUM_OF_NODES = 8;

    public static void main(String[] args) {
        // Create an undirected graph with 8 nodes
        Graph pGraph = new Graph(NUM_OF_NODES, false);

        //String[] nodeNames = {"A", "B", "C", "D", "E", "F", "G", "H"};
        String[] nodeNames = {"0", "1", "2", "3", "4", "5", "6", "7"};

        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            pGraph.addNode(u, nodeNames[(int) u]);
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
        for (int i = 0; i < edges.length; i++) {
            pGraph.addEdge(edges[i][0], edges[i][1], edges[i][2]);
        }

        pGraph.printGraph();

        // create a sub-directory 'images' (if it is not present) in the current directory
        Graph.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Graph.system("rm -f images/*.dot images/*.png");

        pGraph.genOneImage("OurUndirectedGraph", "images/OurUndirectedGraph", 0, null);

        // ReleaseGraph(pGraph) is not needed: the garbage collector reclaims the graph
    }
}
