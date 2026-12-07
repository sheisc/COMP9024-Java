import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of BiTree.h / BiTree.c
 */
public class BiTree {

    // Max length of an identifier (e.g., the name for a tree node)
    public static final int MAX_ID_LEN = 127;

    // node value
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
        // the current state when this node is pushed on the data stack (in non-recursive traversals)
        public NodeState state;
        // whether this node has been visited
        public boolean visited;
    }

    /*
        C uses a pointer to a pointer (BiTreeNodePtr *, e.g. &root or &pNode->leftChild)
        so that a callee can modify the caller's pointer variable.
        Java has no '&', so a BiTreeNodePtrRef stands in for "BiTreeNodePtr *":
            *pNodePtr          ->  pNodePtr.get()
            *pNodePtr = tmp    ->  pNodePtr.set(tmp)
            &root              ->  a BiTreeNodePtrRef holding the root (see Main.java)
            &pNode->leftChild  ->  BiTreeNodePtrRef.leftChildOf(pNode)
     */
    public interface BiTreeNodePtrRef {
        BiTreeNode get();

        void set(BiTreeNode p);

        // &pNode->leftChild
        static BiTreeNodePtrRef leftChildOf(BiTreeNode pNode) {
            return new BiTreeNodePtrRef() {
                public BiTreeNode get() { return pNode.leftChild; }
                public void set(BiTreeNode p) { pNode.leftChild = p; }
            };
        }

        // &pNode->rightChild
        static BiTreeNodePtrRef rightChildOf(BiTreeNode pNode) {
            return new BiTreeNodePtrRef() {
                public BiTreeNode get() { return pNode.rightChild; }
                public void set(BiTreeNode p) { pNode.rightChild = p; }
            };
        }
    }

    // A pointer variable (e.g., 'root' in main()) whose address can be taken
    public static class BiTreeNodePtrVar implements BiTreeNodePtrRef {
        private BiTreeNode ptr;

        public BiTreeNodePtrVar(BiTreeNode p) { ptr = p; }

        public BiTreeNode get() { return ptr; }

        public void set(BiTreeNode p) { ptr = p; }
    }

    // C: typedef void (* NodeVisitor)(BiTreeNodePtr pNode);
    @FunctionalInterface
    public interface NodeVisitor {
        void visit(BiTreeNode pNode);
    }

    /*
        Create a binary tree node.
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

    /*
    // The C version keeps CreateBinaryTree() inside "#if 0" (unused in this project):
    public static BiTreeNode CreateBinaryTree() {
        //       100
        //      /   \
        //    98    101
        //   /  \
        // 97    99
        BiTreeNode leftLeft = CreateBinaryTreeNode(97, null, null, null);
        BiTreeNode leftRight = CreateBinaryTreeNode(99, null, null, null);
        BiTreeNode left = CreateBinaryTreeNode(98, null, leftLeft, leftRight);
        BiTreeNode right = CreateBinaryTreeNode(101, null, null, null);
        BiTreeNode root = CreateBinaryTreeNode(100, null, left, right);
        return root;
    }
    */

    // In C, free() is called on every node; in Java, the garbage collector reclaims them.
    public static void ReleaseBinaryTree(BiTreeNode root) {
        if (root != null) {
            ReleaseBinaryTree(root.leftChild);
            ReleaseBinaryTree(root.rightChild);
            root.leftChild = null;
            root.rightChild = null;
        }
    }

    public static void PreOrderTraversal(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            visit.visit(root);
            PreOrderTraversal(root.leftChild, visit);
            PreOrderTraversal(root.rightChild, visit);
        }
    }

    public static void InOrderTraversal(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            InOrderTraversal(root.leftChild, visit);
            visit.visit(root);
            InOrderTraversal(root.rightChild, visit);
        }
    }

    public static void PostOrderTraversal(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            PostOrderTraversal(root.leftChild, visit);
            PostOrderTraversal(root.rightChild, visit);
            visit.visit(root);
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

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    private static void DisplayVisited(PrintWriter dotFile, BiTreeNode root) {
        if (root != null) {
            if (root.visited) {
                dotFile.printf("\"%s\" [color=red]\n", root.value.name);
            } else {
                dotFile.printf("\"%s\"\n", root.value.name);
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


        digraph OutBiTree {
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
            long hiddenNodeCnt = 0;
            String hiddenNodePrefix = "HD";
            if (root != null) {
                Queue.QueueEnqueue(pQueue, root);
                while (!Queue.QueueIsEmpty(pQueue)) {
                    BiTreeNode curNode = Queue.QueueDequeue(pQueue);
                    if (curNode.leftChild == null && curNode.rightChild == null) {
                        continue;
                    }

                    if (curNode.leftChild != null) {
                        dotFile.printf("\"%s\" %s {\"%s\"} [label=\"L\"]\n",
                                curNode.value.name,
                                edgeConnectorStr,
                                curNode.leftChild.value.name);
                        Queue.QueueEnqueue(pQueue, curNode.leftChild);
                    } else {
                        dotFile.printf("\"%s\" %s {\"%s%d\"} [label=\"L\"] [style=invis]\n",
                                curNode.value.name,
                                edgeConnectorStr,
                                hiddenNodePrefix,
                                hiddenNodeCnt);
                        dotFile.printf("\"%s%d\" [style=invis]\n", hiddenNodePrefix, hiddenNodeCnt);
                        hiddenNodeCnt++;
                    }
                    if (curNode.rightChild != null) {
                        dotFile.printf("\"%s\" %s {\"%s\"} [label=\"R\"]\n",
                                curNode.value.name,
                                edgeConnectorStr,
                                curNode.rightChild.value.name);
                        Queue.QueueEnqueue(pQueue, curNode.rightChild);
                    } else {
                        dotFile.printf("\"%s\" %s {\"%s%d\"} [label=\"R\"] [style=invis]\n",
                                curNode.value.name,
                                edgeConnectorStr,
                                hiddenNodePrefix,
                                hiddenNodeCnt);
                        dotFile.printf("\"%s%d\" [style=invis]\n", hiddenNodePrefix, hiddenNodeCnt);
                        hiddenNodeCnt++;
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

    /////////////////////////////////// Binary Search Tree ///////////////////////////////////////////

    // C: void BiTreeInsert(BiTreeNodePtr *pNodePtr, long numVal, char *nodeName)
    public static void BiTreeInsert(BiTreeNodePtrRef pNodePtr, long numVal, String nodeName) {
        BiTreeNode pNode = pNodePtr.get();
        if (pNode == null) {
            BiTreeNode tmp = CreateBinaryTreeNode(numVal, nodeName, null, null);
            pNodePtr.set(tmp);
        } else {
            if (numVal < pNode.value.numVal) {
                BiTreeInsert(BiTreeNodePtrRef.leftChildOf(pNode), numVal, nodeName);
            } else if (numVal > pNode.value.numVal) {
                BiTreeInsert(BiTreeNodePtrRef.rightChildOf(pNode), numVal, nodeName);
            } else {
                // If numVal is already in the binary search tree, do nothing.
            }
        }
    }

    public static BiTreeNode BiTreeInsert2(BiTreeNode pNode, long numVal, String nodeName) {
        if (pNode == null) {
            BiTreeNode tmp = CreateBinaryTreeNode(numVal, nodeName, null, null);
            return tmp;
        } else {
            if (numVal < pNode.value.numVal) {
                pNode.leftChild = BiTreeInsert2(pNode.leftChild, numVal, nodeName);
            } else if (numVal > pNode.value.numVal) {
                pNode.rightChild = BiTreeInsert2(pNode.rightChild, numVal, nodeName);
            } else {
                // If numVal is already in the binary search tree, do nothing.
            }
            return pNode;
        }
    }

    // As in C (#if 0), BiTreeSearch() is disabled until Q1-Q5 are completed.
    /*
    public static BiTreeNode BiTreeSearch(BiTreeNode root, long numVal) {
        if (______Q1______) {
            return ______Q2______;
        } else if (numVal == root.value.numVal) {
            return ______Q3______;
        } else if (numVal < root.value.numVal) {
            return ______Q4______;
        } else { // numVal > root.value.numVal
            return ______Q5______;
        }
    }
    */

    public static BiTreeNode BiTreeMinValueNode(BiTreeNode root) {
        BiTreeNode cur = root;
        // Get the left-most node
        while ((cur != null) && (cur.leftChild != null)) {
            cur = cur.leftChild;
        }
        return cur;
    }

    // C: static long cnt (a static local variable in BiTreeDelete())
    private static long deleteCnt = 0;

    // The parameter pRoot is only used for generating the image of the binary search tree.
    // In this recursive function, pNodePtr might point to a sub-tree in the BST.
    public static void BiTreeDelete(BiTreeNodePtrRef pRoot, BiTreeNodePtrRef pNodePtr, long numVal) {
        BiTreeNode pNode = pNodePtr.get();
        if (pNode != null) {
            if (numVal < pNode.value.numVal) {
                BiTreeDelete(pRoot, BiTreeNodePtrRef.leftChildOf(pNode), numVal);
            } else if (numVal > pNode.value.numVal) {
                BiTreeDelete(pRoot, BiTreeNodePtrRef.rightChildOf(pNode), numVal);
            } else {
                /************************************************************************
                    If the node (to be deleted) has:

                        0 child:

                            leftChild == NULL && rightChild == NULL    // case 00

                        1 child:

                            leftChild == NULL && rightChild != NULL    // case 01

                            or
                            leftChild != NULL && rightChild == NULL    // case 10

                        2 children:

                            leftChild != NULL && rightChild != NULL    // case 11

                 **************************************************************************/

                if (pNode.leftChild == null) {   // case 00 and case 01
                    BiTreeNode tmp = pNode.rightChild;
                    System.out.printf("deleting %d\n", pNode.value.numVal);
                    pNodePtr.set(tmp);

                    deleteCnt++;
                    GenOneImage(pRoot.get(), "BiTreeDelete", "images/BiTreeDelete", deleteCnt);
                } else if (pNode.rightChild == null) { // case 10
                    BiTreeNode tmp = pNode.leftChild;
                    System.out.printf("deleting %d\n", pNode.value.numVal);
                    pNodePtr.set(tmp);

                    deleteCnt++;
                    GenOneImage(pRoot.get(), "BiTreeDelete", "images/BiTreeDelete", deleteCnt);
                } else {
                    // case 11:  with two children
                    // Get pNode's in-order successor, which is left-most node in its right sub-tree.
                    BiTreeNode pSuccessor = BiTreeMinValueNode(pNode.rightChild);

                    // (Swapping is done for clearer debugging output)
                    // Swap the values of the node pointed to by pNode and its in-order successor
                    // (each node owns its NodeValue object, so swapping the references
                    //  has the same effect as swapping the C structs)
                    NodeValue val = pNode.value;
                    pNode.value = pSuccessor.value;
                    pSuccessor.value = val;

                    // Display the inconsistent state
                    deleteCnt++;
                    GenOneImage(pRoot.get(), "BiTreeDelete", "images/BiTreeDelete", deleteCnt);
                    // Now, numVal is in right sub-tree. Let us recursively delete it.
                    // Temporarily, the whole binary search tree is at an inconsistent state.
                    // It will become consistent when the deletion is really done.
                    BiTreeDelete(pRoot, BiTreeNodePtrRef.rightChildOf(pNode), pSuccessor.value.numVal);
                }
            }
        }
    }

    // In this recursive function, pNode might point to a sub-tree in the BST.
    public static BiTreeNode BiTreeDelete2(BiTreeNode pNode, long numVal) {
        if (pNode != null) {
            if (numVal < pNode.value.numVal) {
                pNode.leftChild = BiTreeDelete2(pNode.leftChild, numVal);
            } else if (numVal > pNode.value.numVal) {
                pNode.rightChild = BiTreeDelete2(pNode.rightChild, numVal);
            } else {
                /************************************************************************
                    If the node (to be deleted) has:

                        0 child:

                            leftChild == NULL && rightChild == NULL    // case 00

                        1 child:

                            leftChild == NULL && rightChild != NULL    // case 01

                            or
                            leftChild != NULL && rightChild == NULL    // case 10

                        2 children:

                            leftChild != NULL && rightChild != NULL    // case 11

                 **************************************************************************/

                if (pNode.leftChild == null) {   // case 00 and case 01
                    BiTreeNode tmp = pNode.rightChild;
                    System.out.printf("deleting %d\n", pNode.value.numVal);
                    return tmp;
                } else if (pNode.rightChild == null) { // case 10
                    BiTreeNode tmp = pNode.leftChild;
                    System.out.printf("deleting %d\n", pNode.value.numVal);
                    return tmp;
                } else {
                    // case 11:  with two children
                    // Get pNode's in-order successor, which is left-most node in its right sub-tree.
                    BiTreeNode pSuccessor = BiTreeMinValueNode(pNode.rightChild);

                    // (Swapping is done for clearer debugging output)
                    // Swap the values of the node pointed to by pNode and its in-order successor
                    NodeValue val = pNode.value;
                    pNode.value = pSuccessor.value;
                    pSuccessor.value = val;

                    // Now, numVal is in right sub-tree. Let us recursively delete it.
                    // Temporarily, the whole binary search tree is at an inconsistent state.
                    // It will become consistent when the deletion is really done.
                    pNode.rightChild = BiTreeDelete2(pNode.rightChild, pSuccessor.value.numVal);
                }
            }
            return pNode;
        } else {
            return null;
        }
    }
}
