public class Main {

    private static final int NUM_OF_NODES = 8;

    static int TestDijkstra(boolean isDirected) {
        // Create a directed graph with 8 nodes
        Graph pGraph = Graph.CreateGraph(NUM_OF_NODES, isDirected);

        //String[] nodeNames = {"A", "B", "C", "D", "E", "F", "G", "H"};
        String[] nodeNames = {"0", "1", "2", "3", "4", "5", "6", "7"};

        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            Graph.GraphAddNode(pGraph, u, nodeNames[(int) u]);
        }
        // edges: source node id, target node id, value of the edge
        long[][] edges = {
            {3, 0, 4},
            {3, 4, 2},
            {0, 2, 3},
            {0, 4, 4},
            {4, 2, 4},

            {4, 6, 5},
            {2, 5, 5},
            {1, 2, 2},
            {1, 5, 2},
            {6, 5, 5},
            {6, 7, 3},
        };

        // Add edges
        for (long i = 0; i < edges.length; i++) {
            Graph.GraphAddEdge(pGraph, edges[(int) i][0], edges[(int) i][1], edges[(int) i][2]);
        }

        Graph.PrintGraph(pGraph);

        // create a sub-directory 'images' (if it is not present) in the current directory
        Graph.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        //Graph.system("rm -f images/*.dot images/*.png");

        long u = 3;

        System.out.printf("Dijkstra() starting from node %d:\n\n", u);
        Graph.Dijkstra(pGraph, u);

        Graph.ReleaseGraph(pGraph);

        return 0;
    }

    public static void main(String[] args) {
        // directed graph
        System.out.printf("########################### TestDijkstra(directed) ######################\n\n\n");
        TestDijkstra(true);
        System.out.printf("\n\n\n\n\n########################### TestDijkstra(undirected) ######################\n\n\n");
        // undirected graph
        TestDijkstra(false);
    }
}
