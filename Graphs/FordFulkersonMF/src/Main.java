/*******************************************************************
    Main.java (Java port of main.c)
 *******************************************************************/
public class Main {

    private static final int NUM_OF_NODES = 6;

    private static int testFordFulkersonMF() {
        // Create a directed graph with 6 nodes
        Graph pGraph = new Graph(NUM_OF_NODES, true);

        String[] nodeNames = {"Source", "Node1", "Node2", "Node3", "Node4", "Sink"};
        //String[] nodeNames = {"0", "1", "2", "3", "4", "5"};

        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            pGraph.addNode(u, nodeNames[(int) u]);
        }

        // edges: source node id, target node id, value of the edge  
        long[][] edges = {
            {0, 1, 3},
            {0, 2, 7},
            {1, 3, 3},
            {1, 4, 4},
            {2, 1, 5},

            {2, 4, 3},
            {3, 4, 3},
            {3, 5, 2}, 
            {4, 5, 6} 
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

        long maxFlow = pGraph.fordFulkersonMF(0, 5);

        System.out.printf("Max flow is %d \n\n", maxFlow);

        return 0;
    }

    public static void main(String[] args) {
        System.out.printf("\n########################### TestFordFulkersonMF() ######################\n\n");
        testFordFulkersonMF();
    }
}
