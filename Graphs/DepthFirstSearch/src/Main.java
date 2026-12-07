public class Main {

    private static final int NUM_OF_NODES = 8;

    static int TestDFS(boolean isDirected) {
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
            {0, 2, Graph.CONNECTED},
            {1, 5, Graph.CONNECTED},
            {2, 1, Graph.CONNECTED},
            {2, 4, Graph.CONNECTED},
            {2, 5, Graph.CONNECTED},
            {3, 0, Graph.CONNECTED},
            {4, 0, Graph.CONNECTED},
            {4, 7, Graph.CONNECTED},
            {6, 2, Graph.CONNECTED},
            {7, 6, Graph.CONNECTED},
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

        Graph.RecursiveDFS(pGraph);

        Graph.ReleaseGraph(pGraph);

        return 0;
    }

    public static void main(String[] args) {
        // directed graph
        System.out.printf("########################### TestDFS(directed) ######################\n\n\n");
        TestDFS(true);
        System.out.printf("\n\n\n\n\n########################### TestDFS(undirected) ######################\n\n\n");
        // undirected graph
        TestDFS(false);
    }
}
