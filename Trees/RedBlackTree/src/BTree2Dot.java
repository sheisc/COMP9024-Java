import java.io.FileNotFoundException;
import java.io.PrintWriter;

/*
    Java port of BTree2Dot.c: convert a 2-3-4 tree into a dot file and a png image.
 */
public class BTree2Dot {

    public static void BTreeGenOneImage(BTree.BTreeNode root, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        BTree2Dot(root, dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        Main.system(command);
    }

    /*
        Convert a B-tree to a dot file
     */
    public static void BTree2Dot(BTree.BTreeNode root,
                                 String filePath,
                                 String graphName,
                                 boolean displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            String edgeConnectorStr = "->";
            dotFile.printf("digraph %s {\n", graphName);

            Queue<BTree.BTreeNode> pQueue = Queue.CreateQueue();

            if (root != null) {
                Queue.QueueEnqueue(pQueue, root);
                while (!Queue.QueueIsEmpty(pQueue)) {
                    BTree.BTreeNode curNode = Queue.QueueDequeue(pQueue);

                    long nc = BTree.GetNumberOfChildren(curNode);
                    String nodeName = BTree.GetBTreeNodeName(curNode);
                    for (int i = 0; i < nc; i++) {
                        if (curNode.children[i] != null) {
                            String childName = BTree.GetBTreeNodeName(curNode.children[i]);
                            dotFile.printf("\"%s\" %s {\"%s\"} \n",
                                           nodeName,
                                           edgeConnectorStr,
                                           childName
                                           );
                            Queue.QueueEnqueue(pQueue, curNode.children[i]);
                        }
                    }
                    String visitedShape = "";
                    if (root.visited) {
                        visitedShape = "[shape=box]";
                    }
                    dotFile.printf("\"%s\" %s\n",
                                   nodeName,
                                   visitedShape);
                }
            }
            Queue.ReleaseQueue(pQueue);
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: silently skip
        }
    }
}
