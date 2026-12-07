/*******************************************************************
    Main.java (Java port of main.c)
 *******************************************************************/
public class Main {

    private static final int NUM_OF_NODES = 8;

    private static int testPrimMST() {
        // Create an undirected graph with 8 nodes
        Graph pGraph = new Graph(NUM_OF_NODES, false);

        //String[] nodeNames = {"A", "B", "C", "D", "E", "F", "G", "H"};
        String[] nodeNames = {"0", "1", "2", "3", "4", "5", "6", "7"};

        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            pGraph.addNode(u, nodeNames[(int) u]);
        }

        // edges: source node id, target node id, value of the edge
        long[][] edges = {
            {3, 0, 4},
            {3, 4, 2},
            {0, 2, 3},
            {0, 4, 4},
            {4, 2, 4},

            {4, 6, 5},
            {2, 5, -5},
            {1, 2, 2},
            {1, 5, 2},
            {6, 5, 5},
            {6, 7, 3},  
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

        long u = 0;

        System.out.printf("PrimMST() starting from node %d:\n\n", u);
        if (pGraph.primMST(u) < 0) {
            System.out.printf("The undirected graph is unconnected.\n");
        }

        return 0;
    }

    public static void main(String[] args) {
        System.out.printf("\n\n\n\n\n########################### TestPrimMST(undirected) ######################\n\n\n");
        // undirected graph
        testPrimMST();
    }
}
