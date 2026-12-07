import java.io.FileNotFoundException;
import java.io.PrintWriter;

/*
    Java port of SplayTree2Dot.c: convert a splay tree into a dot file and a png image.

    C prints node addresses with "%p" (e.g., "0x5555555592a0").
    Java has no addresses, so each node carries a fake unique address (SplayTreeNode.fakeAddr),
    printed in the same "0x..." format.
 */
public class SplayTree2Dot {

    /////////////////////////////// SplayTree2Dot ///////////////////////////////////////////

    private static long hiddenNodeId;

    // "%p" in C
    private static String ptr(long addr) {
        return String.format("0x%x", addr);
    }

    private static String ptr(SplayTree.SplayTreeNode pNode) {
        return ptr(pNode.fakeAddr);
    }

    private static void PrintSplayTreeInDot(PrintWriter dotFile, SplayTree.SplayTreeNode root) {

        if (root != null) {
            // node
            dotFile.printf("\"%s\"  [label=\"%d\"] \n",
                           ptr(root),
                           root.k);

            if (root.left == null && root.right == null) {
                return;
            }
            // left edge
            if (root.left != null) {
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"L\"]\n", ptr(root), ptr(root.left));
            } else {
                hiddenNodeId++;
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"L\"] [style=invis]\n", ptr(root), ptr(hiddenNodeId));
                dotFile.printf("\"%s\" [style=invis]\n", ptr(hiddenNodeId));
            }
            // right edge
            if (root.right != null) {
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"R\"]\n", ptr(root), ptr(root.right));
            } else {
                hiddenNodeId++;
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"R\"] [style=invis]\n", ptr(root), ptr(hiddenNodeId));
                dotFile.printf("\"%s\" [style=invis]\n", ptr(hiddenNodeId));
            }

            PrintSplayTreeInDot(dotFile, root.left);
            PrintSplayTreeInDot(dotFile, root.right);
        }
    }

    /*
        Convert a reg-black tree to a dot file
     */
    public static void SplayTree2Dot(SplayTree.SplayTreeNode root, String filePath, String graphName,
                                     boolean displayVisited, String comment) {
        hiddenNodeId = 0;
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            dotFile.printf("digraph %s {\n", graphName);
            PrintSplayTreeInDot(dotFile, root);
            dotFile.printf("\nlabel=\"\n\n%s\"\n", comment);
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: silently skip
        }
    }

    public static void SplayTreeGenOneImage(SplayTree.SplayTreeNode root, String graphName, String fileName,
                                            long seqNo, String comment) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        SplayTree2Dot(root, dotFileName, graphName, true, comment);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        Main.system(command);
    }
}
