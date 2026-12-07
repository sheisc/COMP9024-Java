/*******************************************************************
    Main.java (Java port of main.c)
 *******************************************************************/
public class Main {

    private static final int NUM_OF_NODES = 6;

    private static int testTravelingSalesman(boolean isDirected) {
        // Create a graph with 6 nodes
        Graph pGraph = new Graph(NUM_OF_NODES, isDirected);
        String[] nodeNames = {"City0", "City1", "City2", "City3", "City4", "City5"};


        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            pGraph.addNode(u, nodeNames[(int) u]);
        }
        // edges: source node id, target node id, value of the edge
        long[][] edges = {
            {0, 1, 2},
            {0, 2, 2},
            {0, 3, 5}, 
            {0, 4, 9},
            {0, 5, 3},

            {1, 2, 4},
            {1, 3, 6},
            {1, 4, 7},
            {1, 5, 8},
            {2, 3, 8},

            {2, 4, 6}, 
            {2, 5, 3},
            {3, 4, 4},
            {3, 5, 9},
            {4, 5, 10},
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

        pGraph.tspPermute();

        pGraph.tspNearestNeighbour(0);

        //pGraph.tspNearestNeighbour(1);

        return 0;
    }

    public static void main(String[] args) {
        System.out.printf("\n\n\n\n\n########################### TestTravelingSalesman(undirected) ######################\n\n\n");
        // undirected graph
        testTravelingSalesman(false);
    }
}
