public class Main {

    static final int NUM_OF_NODES = 9;

    static final long CONNECTED = Graph.CONNECTED;

    static int TestTopologicalSort(long[][] edges, long n) {
        // directed graph
        System.out.printf("########################### TestTopologicalSort() ######################\n\n\n");

        Graph pGraph = Graph.CreateGraph(NUM_OF_NODES, true);

        String[] nodeNames = {"Course 0", "Course 1", "Course 2", "Course 3", 
                              "Course 4", "Course 5", "Course 6", "Course 7", "Course 8"};
        //String[] nodeNames = {"0", "1", "2", "3", "4", "5", "6", "7", "8"};

        // Add nodes
        for (int u = 0; u < NUM_OF_NODES; u++) {
            Graph.GraphAddNode(pGraph, u, nodeNames[u]);
        }

        // Add edges
        for (int i = 0; i < n; i++) {
            Graph.GraphAddEdge(pGraph, edges[i][0], edges[i][1], edges[i][2]);
        }

        Graph.PrintGraph(pGraph);

        Graph.TopologicalSort(pGraph);

        Graph.ReleaseGraph(pGraph);

        return 0;
    }

    public static void main(String[] args) {
        // C: srandom(time(NULL));  seeded with the number of seconds since the Epoch
        Graph.srandom(System.currentTimeMillis() / 1000);

        // create a sub-directory 'images' (if it is not present) in the current directory
        Graph.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Graph.system("rm -f images/*.dot images/*.png");


        // edges: source node id, target node id, value of the edge
        long[][] edges = {
            {0, 2, CONNECTED},
            {0, 3, CONNECTED},
            {0, 4, CONNECTED},
            {1, 3, CONNECTED},
            {1, 4, CONNECTED},
            {2, 5, CONNECTED},
            {2, 6, CONNECTED},
            {3, 2, CONNECTED},
            {3, 6, CONNECTED},
            {3, 7, CONNECTED},
            {4, 7, CONNECTED},
            {4, 8, CONNECTED},
            {5, 8, CONNECTED},
            {6, 8, CONNECTED},
            {7, 8, CONNECTED},
        };
        TestTopologicalSort(edges, edges.length);

        // with cycles
        long[][] edges2 = {
            {0, 2, CONNECTED},
            {0, 3, CONNECTED},
            {0, 4, CONNECTED},
            {1, 3, CONNECTED},
            {1, 4, CONNECTED},
            {2, 5, CONNECTED},
            {2, 6, CONNECTED},
            {3, 2, CONNECTED},
            {3, 6, CONNECTED},
            {3, 7, CONNECTED},
            {4, 8, CONNECTED},
            {5, 8, CONNECTED},
            {6, 4, CONNECTED},
            {7, 4, CONNECTED},
            {8, 7, CONNECTED},
            {8, 6, CONNECTED},
        };
        TestTopologicalSort(edges2, edges2.length);
    }
}
