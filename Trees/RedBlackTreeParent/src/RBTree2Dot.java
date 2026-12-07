import java.io.FileNotFoundException;
import java.io.PrintWriter;

/*
    Java port of RBTree2Dot.h and RBTree2Dot.c: convert a red-black tree into a dot file and a png image.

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

    private static void PrintRBTreeInDot(PrintWriter dotFile, RedBlackTree.RBTreeNode root) {

        if (root != null) {
            if (root.color == RedBlackTree.NodeColor.RED) {
                dotFile.printf("\"%s\" [color=orangered] [style=filled] [label=\"%d_H=%d\"] \n",
                               ptr(root),
                               root.k,
                               RedBlackTree.RBTreeBlackHeight(root));
            } else {
                dotFile.printf("\"%s\" [color=grey] [style=filled] [label=\"%d_H=%d\"] \n",
                               ptr(root),
                               root.k,
                               RedBlackTree.RBTreeBlackHeight(root));
            }
            if (root.left == null && root.right == null) {
                return;
            }
            if (root.left != null) {
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"L\"]\n", ptr(root), ptr(root.left));
            } else {
                hiddenNodeId++;
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"L\"] [style=invis]\n", ptr(root), ptr(hiddenNodeId));
                dotFile.printf("\"%s\" [style=invis]\n", ptr(hiddenNodeId));
            }
            if (root.right != null) {
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"R\"]\n", ptr(root), ptr(root.right));
            } else {
                hiddenNodeId++;
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"R\"] [style=invis]\n", ptr(root), ptr(hiddenNodeId));
                dotFile.printf("\"%s\" [style=invis]\n", ptr(hiddenNodeId));
            }

            PrintRBTreeInDot(dotFile, root.left);
            PrintRBTreeInDot(dotFile, root.right);
        }
    }

    /*
        Convert a reg-black tree to a dot file
     */
    public static void RedBlackTree2Dot(RedBlackTree pRBTree, String filePath, String graphName, boolean displayVisited) {
        RedBlackTree.RBTreeNode root = RedBlackTree.RBTreeGetRoot(pRBTree);
        hiddenNodeId = 0;
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s {\n", graphName);
            PrintRBTreeInDot(dotFile, root);
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: silently skip
        }
    }

    public static void RBTreeGenOneImage(RedBlackTree pRBTree, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        RedBlackTree2Dot(pRBTree, dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        Main.system(command);
    }
}
