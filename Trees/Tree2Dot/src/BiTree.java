import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of BiTree.h / BiTree.c
 */
public class BiTree {

    // Max length of an identifier (e.g., the name for a tree node)
    public static final int MAX_ID_LEN = 127;

    public static class NodeValue {
        // e.g, "9000", "Node A", "Node B"
        public String name = "";
        // value of an integer, e.g., 2024
        public long numVal;
    }

    /*
        During the depth-first traversal of a binary tree,
        there are three times we arrive at a binary tree node:

        (1) from its parent
        (2) from its left child
        (3) from its right child

        We can use the following node states to represent different stages
        when we walk through a binary tree node in a non-recursive algorithm.


                     |
                     |  NS_FROM_UP
                     |
                     v
              ----------------
              |              |
              | BiTree Node  |
              ----------------
                    ^  ^
                   /    \
                  /      \
                 /        \
        NS_FROM_LEFT        NS_FROM_RIGHT

        It is a simple finite-state machine, with the following state transition:

         NS_FROM_UP  --->  NS_FROM_LEFT  ---> NS_FROM_RIGHT

        For more information about the finite-state machine (Finite Automata, including DFA/NFA),
        please refer to COMP9102 (Programming Languages and Compilers).

        For a non-recursive pre-order traversal,
          we need to visit the top node on the stack when it is at state NS_FROM_UP.
        For a non-recursive in-order traversal,
          we need to visit the top node on the stack when it is at state NS_FROM_LEFT.
        For a non-recursive post-order traversal,
          we need to visit the top node on the stack when it is at state NS_FROM_RIGHT.
     */
    public enum NodeState {
        NS_FROM_UP,      // 0
        NS_FROM_LEFT,    // 1
        NS_FROM_RIGHT,   // 2
    }

    public static class BiTreeNode {
        /*
         The value of a binary tree node:

         1. an integer for representing the node's value (e.g., 300),

         2. a string for representing its node name
         */
        public NodeValue value = new NodeValue();
        // left subtree
        public BiTreeNode leftChild;
        // right subtree
        public BiTreeNode rightChild;
        // the current state when this node is pushed on the data stack (in non-recursive DFS traversals)
        public NodeState state;
        // whether this node has been visited
        public boolean visited;
    }

    // C: typedef void (* NodeVisitor)(BiTreeNodePtr pNode);
    @FunctionalInterface
    public interface NodeVisitor {
        void visit(BiTreeNode pNode);
    }

    /*
      Create a binary tree node
     */
    public static BiTreeNode CreateBinaryTreeNode(long numVal, String nodeName, BiTreeNode left, BiTreeNode right) {
        BiTreeNode pNode = new BiTreeNode();
        pNode.value.numVal = numVal;
        // If nodeName is not specified, we use the string representation of numVal as its node name.
        if (nodeName == null) {
            pNode.value.name = String.format("%d", numVal);
        } else {
            pNode.value.name = nodeName;
        }
        pNode.leftChild = left;
        pNode.rightChild = right;
        pNode.state = NodeState.NS_FROM_UP;
        pNode.visited = false;
        return pNode;
    }

    public static BiTreeNode CreateBinaryTree() {
        /*********************************

               100
              /   \
            98    101
           /  \
         97    99

         *********************************/
        // To be simple, let's manually create the binary tree.
        BiTreeNode leftLeft = CreateBinaryTreeNode(97, null, null, null);
        BiTreeNode leftRight = CreateBinaryTreeNode(99, null, null, null);
        BiTreeNode left = CreateBinaryTreeNode(98, null, leftLeft, leftRight);
        BiTreeNode right = CreateBinaryTreeNode(101, null, null, null);
        BiTreeNode root = CreateBinaryTreeNode(100, null, left, right);
        /*
        // The alternative (#else) version in C, with node names:
        BiTreeNode leftLeft = CreateBinaryTreeNode(97, "Node A", null, null);
        BiTreeNode leftRight = CreateBinaryTreeNode(99, "Node C", null, null);
        BiTreeNode left = CreateBinaryTreeNode(98, "Node B", leftLeft, leftRight);
        BiTreeNode right = CreateBinaryTreeNode(101, "Node E", null, null);
        BiTreeNode root = CreateBinaryTreeNode(100, "Node D", left, right);
        */
        return root;
    }

    // In C, free() is called on every node; in Java, the garbage collector reclaims them.
    public static void ReleaseBinaryTree(BiTreeNode root) {
        if (root != null) {
            ReleaseBinaryTree(root.leftChild);
            ReleaseBinaryTree(root.rightChild);
            root.leftChild = null;
            root.rightChild = null;
        }
    }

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

    public static void GenOneImage(BiTreeNode root, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        BiTree2Dot(root, dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    private static void DisplayVisited(PrintWriter dotFile, BiTreeNode root) {
        if (root != null) {
            if (root.visited) {
                dotFile.printf("\"%s\" [color=red]\n", root.value.name);
            }
            DisplayVisited(dotFile, root.leftChild);
            DisplayVisited(dotFile, root.rightChild);
        }
    }

    /*
        Dot Files

        We assume each node has a distinct key value.


              100
             /   \
           98    101
          /  \
        97    99


        digraph OurBiTree {
        "100" -> {"98"} [label="L"]
        "100" -> {"101"} [label="R"]
        "98" -> {"97"} [label="L"]
        "98" -> {"99"} [label="R"]
        "97" [color=red]
        }

        Force the left to right order of nodes.

        https://stackoverflow.com/questions/29864726/force-the-left-to-right-order-of-nodes-in-graphviz
     */
    public static void BiTree2Dot(BiTreeNode root,
                                  String filePath,
                                  String graphName,
                                  boolean displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            String edgeConnectorStr = "->";
            dotFile.printf("digraph %s {\n", graphName);

            Queue pQueue = Queue.CreateQueue();
            if (root != null) {
                Queue.QueueEnqueue(pQueue, root);
                while (!Queue.QueueIsEmpty(pQueue)) {
                    BiTreeNode curNode = Queue.QueueDequeue(pQueue);
                    if (curNode.leftChild != null) {
                        dotFile.printf("\"%s\" %s {\"%s\"} [label=\"L\"]\n",
                                curNode.value.name,
                                edgeConnectorStr,
                                curNode.leftChild.value.name);
                        Queue.QueueEnqueue(pQueue, curNode.leftChild);
                    }
                    if (curNode.rightChild != null) {
                        dotFile.printf("\"%s\" %s {\"%s\"} [label=\"R\"]\n",
                                curNode.value.name,
                                edgeConnectorStr,
                                curNode.rightChild.value.name);
                        Queue.QueueEnqueue(pQueue, curNode.rightChild);
                    }
                }
            }
            Queue.ReleaseQueue(pQueue);
            /*
            "0" [color=red]
             */
            if (displayVisited) {
                DisplayVisited(dotFile, root);
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like C's fopen() failing: nothing is written
        }
    }
}
