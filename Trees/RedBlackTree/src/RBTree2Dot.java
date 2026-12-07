import java.io.FileNotFoundException;
import java.io.PrintWriter;

/*
    Java port of RBTree2Dot.c: convert a red-black tree into a dot file and a png image.

    C prints node addresses with "%p" (e.g., "0x5555555592a0").
    Java has no addresses, so each node carries a fake unique address (RBTreeNode.fakeAddr),
    printed in the same "0x..." format.
 */
public class RBTree2Dot {

    private static long hiddenNodeId;

    // "%p" in C
    private static String ptr(long addr) {
        return String.format("0x%x", addr);
    }

    private static String ptr(RedBlackTree.RBTreeNode pNode) {
        return ptr(pNode.fakeAddr);
    }

    public static void RBTreeGenOneImage(RedBlackTree.RBTreeNode root, String graphName, String fileName,
                                         long seqNo, String comment, long nodeKey) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        hiddenNodeId = 0;
        RedBlackTree2Dot(root, dotFileName, graphName, true, comment, nodeKey);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        Main.system(command);
    }

    private static void DisplayVisited(PrintWriter dotFile, RedBlackTree.RBTreeNode root) {
        if (root != null) {
            String visitedShape = "";
            if (root.visited) {
                visitedShape = "[shape=box]";
            }

            if (root.color == RedBlackTree.NodeColor.RED) {
                dotFile.printf("\"%s\" [label=\"%d\"] [color=orangered] [style=filled] %s\n",
                               ptr(root),
                               root.value.numVal(),
                               visitedShape);
            } else {
                dotFile.printf("\"%s\" [label=\"%d\"] [color=grey] [style=filled] %s\n",
                               ptr(root),
                               root.value.numVal(),
                               visitedShape);
            }

            DisplayVisited(dotFile, root.left);
            DisplayVisited(dotFile, root.right);
        }
    }

    /*
        Convert a reg-black tree to a dot file
     */
    public static void RedBlackTree2Dot(RedBlackTree.RBTreeNode root,
                                        String filePath,
                                        String graphName,
                                        boolean displayVisited,
                                        String comment,
                                        long nodeKey) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s {\n", graphName);

            Queue<RedBlackTree.RBTreeNode> pQueue = Queue.CreateQueue();

            if (root != null) {
                Queue.QueueEnqueue(pQueue, root);
                while (!Queue.QueueIsEmpty(pQueue)) {
                    RedBlackTree.RBTreeNode curNode = Queue.QueueDequeue(pQueue);
                    if (curNode.left == null && curNode.right == null) {
                        continue;
                    }
                    // edges
                    if (curNode.left != null) {
                        dotFile.printf("\"%s\" -> {\"%s\"} [label=\"L\"]\n",
                                       ptr(curNode),
                                       ptr(curNode.left));
                        Queue.QueueEnqueue(pQueue, curNode.left);
                    } else {
                        hiddenNodeId++;
                        dotFile.printf("\"%s\" -> {\"%s\"}  [label=\"L\"] [style=invis]\n",
                                       ptr(curNode),
                                       ptr(hiddenNodeId));
                        dotFile.printf("\"%s\" [style=invis]\n", ptr(hiddenNodeId));
                    }

                    if (curNode.right != null) {
                        dotFile.printf("\"%s\" -> {\"%s\"}  [label=\"R\"]\n",
                                       ptr(curNode),
                                       ptr(curNode.right));
                        Queue.QueueEnqueue(pQueue, curNode.right);
                    } else {
                        hiddenNodeId++;
                        dotFile.printf("\"%s\" -> {\"%s\"}  [label=\"R\"] [style=invis]\n",
                                       ptr(curNode),
                                       ptr(hiddenNodeId));
                        dotFile.printf("\"%s\" [style=invis]\n", ptr(hiddenNodeId));
                    }
                }
            }
            Queue.ReleaseQueue(pQueue);
            // nodes
            DisplayVisited(dotFile, root);
            dotFile.printf("\nlabel=\"\n\n%s: node %d\"\n", comment, nodeKey);
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: silently skip
        }
    }
}
