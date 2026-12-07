public class Main {

    private static final int NUM_OF_NODES = 6;

    public static void main(String[] args) {
        // Create a directed graph with 5 nodes
        Graph pGraph = Graph.CreateGraph(NUM_OF_NODES, true);

        //String[] nodeNames = {"A", "B", "C", "D", "E"};
        String[] nodeNames = {"0", "1", "2", "3", "4", "5"};

        // Add nodes
        for (long u = 0; u < NUM_OF_NODES; u++) {
            Graph.GraphAddNode(pGraph, u, nodeNames[(int) u]);
        }
        // edges: source node id, target node id, value of the edge
        long[][] edges = {
            {5, 4, 15},
            {4, 3, 20},
            {3, 2, 15},
            {2, 1, 10},
            {1, 0, -100},
            {5, 0, 10},

            // Forming a negative cycle
            {0, 5, 20}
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

        long u = 5;

        System.out.printf("BellmanFord() starting from node %d:\n\n", u);
        boolean negCycles = Graph.BellmanFord(pGraph, u);
        if (negCycles) {
            System.out.printf("Negative cycles detected.\n");
        }

        Graph.ReleaseGraph(pGraph);
    }
}
