import java.io.IOException;
import java.io.PrintWriter;

/**
 * Java port of Huffman.c/Huffman.h
 *
 * In C, the Huffman tree nodes live in one array of structs (pHuffmanInfo->nodes), and
 * InsertionSort() moves nodes by copying the structs (pNode[j + 1] = pNode[j]), while the
 * leftChild/rightChild pointers keep pointing to array slots.
 * To preserve exactly this behaviour, the Java version stores fixed BiTreeNode slots in an array,
 * the children are slot indices (-1 for NULL), and a struct assignment is emulated by copyFrom().
 *
 * In the generated *.dot files, C prints node addresses with "%p".
 * Java has no pointers, so a fake address is printed instead: FAKE_NODES_ADDR + slot * SIZEOF_NODE.
 */
public final class Huffman {

    // ASCII table
    private static final int SIZE_OF_ALPHABET = 256;

    //
    private static final long INTERNAL_NODE_CHARVAL = (SIZE_OF_ALPHABET + 1);

    //
    private static final long ILLEGAL_HUFFMAN_CODE = -1;

    // when the text is "aaaa", only one kind of character
    private static final char SPECIAL_CASE_ENCODED_CHAR = '0';

    // the NULL "pointer" (slot index)
    private static final int NULL = -1;

    // fake address of nodes[0] and sizeof(struct BiTreeNode) on a 64-bit system, used for "%p"
    private static final long FAKE_NODES_ADDR = 0x5555555592a0L;
    private static final long SIZEOF_NODE = 40;

    static final class NodeValue {
        // e.g, "9000", "Node A", "Node B"
        //String name;
        // value of an integer, e.g., 2024
        long frequency;
        //
        long charValue;
    }

    static final class BiTreeNode {
        /*
         The value of a binary tree node:

         1. an integer for representing the node's value (e.g., 300),

         2. a C string for representing its node name
         */
        final NodeValue value = new NodeValue();
        // left subtree (slot index in HuffmanInfo.nodes, NULL if none)
        int leftChild;
        // right subtree (slot index in HuffmanInfo.nodes, NULL if none)
        int rightChild;
        // whether this node has been visited
        boolean visited;
        // Whether it is a root node
        boolean isRoot;

        // emulates the C struct assignment "*this = *other"
        void copyFrom(BiTreeNode other) {
            value.frequency = other.value.frequency;
            value.charValue = other.value.charValue;
            leftChild = other.leftChild;
            rightChild = other.rightChild;
            visited = other.visited;
            isRoot = other.isRoot;
        }
    }

    /*
        Huffman tree is a full binary tree, with (numOfLeaves + numOfInternalNodes) nodes

        nodes is an array of binary tree nodes.
     */
    private BiTreeNode[] nodes;
    // the number of leaves
    private long numOfLeaves;
    // the number of internal nodes
    private long numOfInternalNodes;
    // current number of nodes, for visualizing the algorithm
    private long n;
    /*
        For a charater with the value charVal,

        convertTable[charVal] is its string representation in Huffman encoding.
        ("" means no code, like an empty C string)
     */
    private final String[] convertTable = new String[SIZE_OF_ALPHABET];

    private static long imgCount = 0;

    private Huffman() {
    }

    // C's assert() (always checked here, unlike Java's 'assert' which is disabled by default)
    private static void check(boolean cond) {
        if (!cond) {
            throw new AssertionError();
        }
    }

    private static void initBinaryTreeNode(BiTreeNode[] nodes,
                                           int slot,
                                           long charValue,
                                           long frequency,
                                           String nodeName,
                                           int left,
                                           int right) {
        BiTreeNode pNode = nodes[slot];
        //
        pNode.copyFrom(new BiTreeNode());      // memset(pNode, 0, sizeof(*pNode));

        pNode.value.charValue = charValue;
        pNode.value.frequency = frequency;
        pNode.leftChild = left;
        pNode.rightChild = right;
        // for visualizing the algorithm
        pNode.visited = false;
        pNode.isRoot = true;
        if (left != NULL) {
            nodes[left].isRoot = false;
        }

        if (right != NULL) {
            nodes[right].isRoot = false;
        }
    }

    // returns the slot index of the root
    private static int getHuffmanTree(Huffman pHuffmanInfo) {
        if (pHuffmanInfo != null) {
            long n = pHuffmanInfo.numOfInternalNodes + pHuffmanInfo.numOfLeaves;
            return (int) (n - 1);
        } else {
            return NULL;
        }
    }

    /*
        There are n elements in pNode[0 .. n-1],
        the first nSorted elements pNode[0 .. nSorted-1] are sorted.

        pNode is emulated by (nodes, base): pNode[i] is nodes[base + i].
     */

    private static void insertionSort(BiTreeNode[] nodes, int base, long numOfSorted, long n) {
        for (long i = numOfSorted; i < n; i++) {
            BiTreeNode node = new BiTreeNode();
            node.copyFrom(nodes[(int) (base + i)]);

            long j = i - 1;

            while (j >= 0 && nodes[(int) (base + j)].value.frequency > node.value.frequency) {
                nodes[(int) (base + j + 1)].copyFrom(nodes[(int) (base + j)]);
                j = j - 1;
            }

            nodes[(int) (base + j + 1)].copyFrom(node);
        }
    }

    /*
        When the text is "aaaa",
        the root node of a Huffman tree is not a node with the INTERNAL_NODE_CHARVAL
     */

    private static int buildHuffmanTree(Huffman pHuffmanInfo) {
        long nodeCount = pHuffmanInfo.numOfLeaves;
        BiTreeNode[] nodes = pHuffmanInfo.nodes;
        // pNode == &nodes[pNode]
        int pNode = 0;

        insertionSort(nodes, pNode, 1, nodeCount);
        while (nodeCount > 1) {
            genOneImage(pHuffmanInfo, "Huffman", "images/Huffman", imgCount, "");
            imgCount++;

            long sum = nodes[pNode].value.frequency + nodes[pNode + 1].value.frequency;
            // pNode[nodeCount] is used as an internal node
            initBinaryTreeNode(nodes, (int) (pNode + nodeCount), INTERNAL_NODE_CHARVAL, sum, null, pNode, pNode + 1);
            // skip the first two nodes
            pNode += 2;
            // Two leaf nodes removed, but one internal node added
            nodeCount--;
            //
            pHuffmanInfo.n++;

            genOneImage(pHuffmanInfo, "Huffman", "images/Huffman", imgCount, "");
            imgCount++;

            // The first (nodeCount-1) elements are sorted
            insertionSort(nodes, pNode, nodeCount - 1, nodeCount);
        }

        genOneImage(pHuffmanInfo, "Huffman", "images/Huffman", imgCount, "");
        imgCount++;

        return pNode;
    }

    private static boolean isLeafNode(BiTreeNode[] nodes, int root) {
        if (root != NULL) {
            return nodes[root].leftChild == NULL && nodes[root].rightChild == NULL;
        } else {
            return false;
        }
    }


    private static void generateConvertTable(BiTreeNode[] nodes, int root, int depth, char[] trace, String[] convertTable) {
        if (root != NULL) {
            BiTreeNode r = nodes[root];
            if (r.leftChild == NULL && r.rightChild == NULL) {
                // leaf node
                trace[depth] = 0;
                int charVal = (int) r.value.charValue;
                convertTable[charVal] = new String(trace, 0, depth);
                //System.out.printf("'%c': %s\n", (char) charVal, convertTable[charVal]);
            } else {
                trace[depth] = '0';
                generateConvertTable(nodes, r.leftChild, depth + 1, trace, convertTable);

                trace[depth] = '1';
                generateConvertTable(nodes, r.rightChild, depth + 1, trace, convertTable);
            }
        }
    }

    /*
        Assume pEncodeStr is legal.

        pEncodedStr (char **) is emulated by a one-element int array holding the current position.
     */
    private static long decodeOneChar(Huffman pHuffmanInfo, int root, String encodedStr, int[] pEncodedStr) {
        check(root != NULL);
        BiTreeNode[] nodes = pHuffmanInfo.nodes;
        // Special case: "aaaa"
        if (pHuffmanInfo.numOfLeaves == 1) {
            if (charAt(encodedStr, pEncodedStr[0]) == SPECIAL_CASE_ENCODED_CHAR) {
                pEncodedStr[0]++;
                return nodes[root].value.charValue & 0xFF;
            } else {
                return ILLEGAL_HUFFMAN_CODE;
            }
        }
        int curNode = root;
        char ch;
        while (!isLeafNode(nodes, curNode) && ((ch = charAt(encodedStr, pEncodedStr[0])) != 0)) {
            if (ch == '0') {
                curNode = nodes[curNode].leftChild;
            } else {
                check(ch == '1');
                curNode = nodes[curNode].rightChild;
            }
            // points to the next encoded char
            pEncodedStr[0]++;
        }
        if (isLeafNode(nodes, curNode)) {
            return nodes[curNode].value.charValue & 0xFF;
        } else {
            return ILLEGAL_HUFFMAN_CODE;
        }
    }

    // like reading a C string: '\0' at the end
    private static char charAt(String s, int i) {
        return i < s.length() ? s.charAt(i) : '\0';
    }

    public static String huffmanDecode(Huffman pHuffmanInfo, String encodedStr) {
        int[] pEncodedStr = {0};
        long n = encodedStr.length();
        check(n > 0);
        StringBuilder decodedStr = new StringBuilder();

        int root = getHuffmanTree(pHuffmanInfo);
        while (charAt(encodedStr, pEncodedStr[0]) != 0) {
            long ch = decodeOneChar(pHuffmanInfo, root, encodedStr, pEncodedStr);
            if (ch != ILLEGAL_HUFFMAN_CODE) {
                decodedStr.append((char) ch);
            } else {
                break;
            }
        }
        return decodedStr.toString();
    }


    public static String huffmanEncode(Huffman pHuffmanInfo, String text) {
        long n = text.length();
        check(n > 0);

        StringBuilder encodedStr = new StringBuilder();

        for (int i = 0; i < text.length(); i++) {
            int val = text.charAt(i) & 0xFF;
            encodedStr.append(pHuffmanInfo.convertTable[val]);
        }
        return encodedStr.toString();
    }

    private static void printConvertTable(Huffman pHuffmanInfo) {
        for (int charValue = 0; charValue < SIZE_OF_ALPHABET; charValue++) {
            if (!pHuffmanInfo.convertTable[charValue].isEmpty()) {
                System.out.printf("'%c': %s\n", (char) charValue, pHuffmanInfo.convertTable[charValue]);
            }
        }
    }

    public static Huffman createHuffmanInfoFromText(String text) {
        long n = text.length();
        check(n > 0);

        long numOfLeaves = 0;
        long[] frequencies = new long[SIZE_OF_ALPHABET];

        for (int i = 0; i < n; i++) {
            int val = text.charAt(i) & 0xFF;
            if (frequencies[val] == 0) {
                numOfLeaves++;
            }
            frequencies[val]++;
        }

        long numOfInternalNodes = numOfLeaves - 1;

        Huffman pHuffmanInfo = new Huffman();
        java.util.Arrays.fill(pHuffmanInfo.convertTable, "");

        BiTreeNode[] nodes = new BiTreeNode[(int) (numOfLeaves + numOfInternalNodes)];
        for (int i = 0; i < nodes.length; i++) {
            nodes[i] = new BiTreeNode();
            nodes[i].leftChild = NULL;
            nodes[i].rightChild = NULL;
        }

        pHuffmanInfo.nodes = nodes;
        pHuffmanInfo.numOfLeaves = numOfLeaves;
        pHuffmanInfo.n = numOfLeaves;
        pHuffmanInfo.numOfInternalNodes = numOfInternalNodes;

        // Init the leaf nodes
        int k = 0;
        for (int charValue = 0; charValue < SIZE_OF_ALPHABET; charValue++) {
            if (frequencies[charValue] > 0) {
                initBinaryTreeNode(nodes, k, charValue, frequencies[charValue], null, NULL, NULL);
                k++;
            }
        }

        buildHuffmanTree(pHuffmanInfo);
        int root = getHuffmanTree(pHuffmanInfo);

        char[] trace = new char[SIZE_OF_ALPHABET];

        generateConvertTable(nodes, root, 0, trace, pHuffmanInfo.convertTable);
        // When the text is like "aaaa", only one kind of character in the text
        if (pHuffmanInfo.numOfLeaves == 1) {
            pHuffmanInfo.convertTable[text.charAt(0) & 0xFF] = String.valueOf(SPECIAL_CASE_ENCODED_CHAR);
        }
        printConvertTable(pHuffmanInfo);

        return pHuffmanInfo;
    }

    public static void releaseHuffmanInfo(Huffman pHuffmanInfo) {
        if (pHuffmanInfo != null) {
            // released by the garbage collector
            pHuffmanInfo.nodes = null;
        }
    }

    ///////////////////  For visualizing the algorithm //////////////////////////////////////////////////


    public static void genOneImage(Huffman pHuffmanInfo, String graphName, String fileName, long seqNo, String comments) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        huffmanInfo2Dot(pHuffmanInfo, dotFileName, graphName, true, comments);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);

    }

    private static long hiddenNodeId;

    // fake "%p" of &nodes[slot]
    private static String addr(int slot) {
        return String.format("0x%x", FAKE_NODES_ADDR + slot * SIZEOF_NODE);
    }

    // "%p" of (void *) hiddenNodeId
    private static String hiddenAddr(long id) {
        return String.format("0x%x", id);
    }

    private static void printBinaryTreeInDot(PrintWriter dotFile, BiTreeNode[] nodes, int root) {

        if (root != NULL) {
            BiTreeNode r = nodes[root];
            // node
            if (r.value.charValue != INTERNAL_NODE_CHARVAL) {
                dotFile.printf("\"%s\"  [label=\"'%c'_%d\"] \n",
                               addr(root), (char) (r.value.charValue), r.value.frequency);
            } else {
                dotFile.printf("\"%s\"  [label=\"%d\"] \n",
                               addr(root), r.value.frequency);
            }

            if (r.leftChild == NULL && r.rightChild == NULL) {
                return;
            }
            // left edge
            if (r.leftChild != NULL) {
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"0\"]\n", addr(root), addr(r.leftChild));
            } else {
                hiddenNodeId++;
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"0\"] [style=invis]\n", addr(root), hiddenAddr(hiddenNodeId));
                dotFile.printf("\"%s\" [style=invis]\n", hiddenAddr(hiddenNodeId));
            }
            // right edge
            if (r.rightChild != NULL) {
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"1\"]\n", addr(root), addr(r.rightChild));
            } else {
                hiddenNodeId++;
                dotFile.printf("\"%s\" -> {\"%s\"} [label=\"1\"] [style=invis]\n", addr(root), hiddenAddr(hiddenNodeId));
                dotFile.printf("\"%s\" [style=invis]\n", hiddenAddr(hiddenNodeId));
            }

            printBinaryTreeInDot(dotFile, nodes, r.leftChild);
            printBinaryTreeInDot(dotFile, nodes, r.rightChild);
        }
    }

    public static void huffmanInfo2Dot(Huffman pHuffmanInfo,
                                       String filePath,
                                       String graphName,
                                       boolean displayVisited,
                                       String comments) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath, "UTF-8")) {
            //String edgeConnectorStr = "->";
            dotFile.printf("digraph %s {\n", graphName);

            for (int i = 0; i < pHuffmanInfo.n; i++) {
                if (pHuffmanInfo.nodes[i].isRoot) {
                    printBinaryTreeInDot(dotFile, pHuffmanInfo.nodes, i);
                }
            }

            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C's "if (dotFile)": silently skip when the file cannot be opened
        }
    }

    /**
     * Emulates C's system(): runs the command with /bin/sh -c and waits for it.
     */
    public static int system(String command) {
        System.out.flush();
        try {
            Process p = new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }
}
