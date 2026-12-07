import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of BPlusTree2Dot.h / BPlusTree2Dot.c
 */
public class BPlusTree2Dot {

    // Like C's system(): execute the command in a child process via "sh -c"
    public static int system(String command) {
        System.out.flush();
        try {
            Process p = new ProcessBuilder("sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    public static void BPlusTreeGenOneImage(BPlusTree pBPlusTree, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        BPlusTree2Dot(pBPlusTree, dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    // C's "%p": Java has no addresses, so we print the node's fake address
    private static String ptr(BPlusTree.BPlusTreeNode pNode) {
        return String.format("0x%x", pNode.addr);
    }

    private static String GetBPlusTreeNodeName(BPlusTree.BPlusTreeNode pNode) {
        StringBuilder buf = new StringBuilder();
        long lastIndex = (pNode.isLeaf) ? (pNode.nk) : (pNode.nk - 1);
        for (int i = 0; i <= lastIndex; i++) {
            if (pNode.keys[i] == BPlusTree.UNUSED_SLOT_KEY_VALUE) {
                continue;
            }
            if (i != lastIndex) {
                buf.append(String.format("%d_", pNode.keys[i]));
            } else {
                buf.append(String.format("%d", pNode.keys[i]));
            }
        }
        return buf.toString();
    }

    private static void PrintLeafNode(PrintWriter dotFile, BPlusTree.BPlusTreeNode pNode) {
        dotFile.printf("\"%s\" [shape=box] [label=< ", ptr(pNode));

        dotFile.printf("<table border=\"0\" cellborder=\"1\" cellspacing=\"0\" cellpadding=\"0\"> \n");

        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\"> key </td> \n");
        for (int i = 0; i <= pNode.nk; i++) {
            if (i == pNode.nk) {
                if (pNode.next != null) {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"green\"> %d </td> \n", pNode.keys[i]);
                } else {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"orange\"> %d </td> \n", pNode.keys[i]);
                }
            } else {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\"> %d </td> \n", pNode.keys[i]);
            }
        }
        dotFile.printf("</tr> \n");

        dotFile.printf("<tr> \n");
        dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"white\"> value </td> \n");
        for (int i = 0; i <= pNode.nk; i++) {
            long v = BPlusTree.AsValue(pNode.pChildren[i]);
            if (i == pNode.nk) {
                if (pNode.next != null) {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"green\"> %d </td> \n", v);
                } else {
                    dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"orange\"> %d </td> \n", v);
                }
            } else {
                dotFile.printf("<td width=\"30\" height=\"30\" bgcolor=\"gray\"> %d </td> \n", v);
            }
        }
        dotFile.printf("</tr> \n");
        dotFile.printf("</table> \n");
        dotFile.printf(">]\n");
    }

    private static void PrintBPlusTreeNodeInDot(PrintWriter dotFile, BPlusTree.BPlusTreeNode pNode, boolean displayVisited) {
        if (pNode != null) {

            // edges
            for (int i = 0; i <= pNode.nk; i++) {
                if (!pNode.isLeaf && pNode.pChildren[i] != null) {
                    BPlusTree.BPlusTreeNode child = BPlusTree.AsNode(pNode.pChildren[i]);
                    dotFile.printf("\"%s\" -> {\"%s\"} \n", ptr(pNode), ptr(child));
                    PrintBPlusTreeNodeInDot(dotFile, child, displayVisited);
                }
            }
            /*
            // linked list of leaf nodes  (disabled with "#if 0" in C)
            if (pNode.isLeaf && pNode.next != null) {
                dotFile.printf("\"%s\" -> {\"%s\"} \n", ptr(pNode), ptr(pNode.next));
            }
            */
            // node
            if (pNode.isLeaf) {
                PrintLeafNode(dotFile, pNode);
            } else {
                String nodeName = GetBPlusTreeNodeName(pNode);
                dotFile.printf("\"%s\" [label=\"%s\"]\n", ptr(pNode), nodeName);
            }
        }
    }

    /*
       Convert a BPlusTree to a dot file
     */
    public static void BPlusTree2Dot(BPlusTree pBPlusTree, String filePath, String graphName, boolean displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath)) {

            dotFile.printf("digraph %s {\n", graphName);

            PrintBPlusTreeNodeInDot(dotFile, pBPlusTree.root, displayVisited);

            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C's fopen() failing: nothing is written
        }
    }
}
