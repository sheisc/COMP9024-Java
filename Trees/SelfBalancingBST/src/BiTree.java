import java.io.FileNotFoundException;
import java.io.PrintWriter;

/*
    AVL tree (self-balancing binary search tree), Java port of BiTree.h and BiTree.c.

    In C, many functions take 'BiTreeNodePtr *pNodePtr' (a pointer to the link which points to a node),
    so that a rotation can update the parent's leftChild/rightChild field (or the root variable) in place.
    In Java, we model such a link with the interface NodePtr:

        C                          Java
        ----------------------     --------------------------------
        *pNodePtr                  pNodePtr.get()
        *pNodePtr = x;             pNodePtr.set(x);
        &pNode->leftChild          leftOf(pNode)
        &pNode->rightChild         rightOf(pNode)
        &root                      a RootPtr object holding the root

    'long *pCnt' is modelled as a one-element array 'long[] pCnt'.
 */
public class BiTree {

    // Max length of an identifier (e.g., the name for a tree node)
    public static final int MAX_ID_LEN = 127;

    // token value
    //   name:   e.g, "9000", "Node A", "Node B"
    //   numVal: value of an integer, e.g., 2024
    public record NodeValue(String name, long numVal) {}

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

    public static final class BiTreeNode {
        /*
         The value of a binary tree node:

         1. an integer for representing the node's value (e.g., 300),

         2. a string for representing its node name
         */
        public NodeValue value;
        // left subtree
        public BiTreeNode leftChild;
        // right subtree
        public BiTreeNode rightChild;
        // the current state when this node is pushed on the data stack (in non-recursive traversals)
        public NodeState state;
        // whether this node has been visited
        public boolean visited;
        //
        public int height;
    }

    // A pointer to a link (BiTreeNodePtr * in C)
    public interface NodePtr {
        BiTreeNode get();
        void set(BiTreeNode node);
    }

    // &root in C
    public static final class RootPtr implements NodePtr {
        private BiTreeNode root;
        public BiTreeNode get() { return root; }
        public void set(BiTreeNode node) { root = node; }
    }

    // &pNode->leftChild in C
    public static NodePtr leftOf(BiTreeNode pNode) {
        return new NodePtr() {
            public BiTreeNode get() { return pNode.leftChild; }
            public void set(BiTreeNode node) { pNode.leftChild = node; }
        };
    }

    // &pNode->rightChild in C
    public static NodePtr rightOf(BiTreeNode pNode) {
        return new NodePtr() {
            public BiTreeNode get() { return pNode.rightChild; }
            public void set(BiTreeNode node) { pNode.rightChild = node; }
        };
    }

    @FunctionalInterface
    public interface NodeVisitor {
        void visit(BiTreeNode pNode);
    }

    /*
        Create a binary tree node.
     */
    public static BiTreeNode CreateBinaryTreeNode(long numVal, String nodeName, BiTreeNode left, BiTreeNode right) {
        BiTreeNode pNode = new BiTreeNode();
        // If nodeName is not specified, we use the string representation of numVal as its node name.
        if (nodeName == null) {
            pNode.value = new NodeValue(String.valueOf(numVal), numVal);
        } else {
            pNode.value = new NodeValue(nodeName, numVal);
        }
        pNode.leftChild = left;
        pNode.rightChild = right;
        pNode.state = NodeState.NS_FROM_UP;
        pNode.visited = false;
        pNode.height = 1;
        return pNode;
    }

    /*  (#if 0 in C)
    public static BiTreeNode CreateBinaryTree() {
        //  *********************************
        //
        //         100
        //        /   \
        //      98    101
        //     /  \
        //   97    99
        //
        //  *********************************

        // To be simple, let's manually create the binary tree.
        BiTreeNode leftLeft = CreateBinaryTreeNode(97, null, null, null);
        BiTreeNode leftRight = CreateBinaryTreeNode(99, null, null, null);
        BiTreeNode left = CreateBinaryTreeNode(98, null, leftLeft, leftRight);
        BiTreeNode right = CreateBinaryTreeNode(101, null, null, null);
        BiTreeNode root = CreateBinaryTreeNode(100, null, left, right);
        return root;
    }
    */

    // In Java, the garbage collector reclaims the nodes (free() in C).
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

    public static void GenOneImage(BiTreeNode root, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        BiTree2Dot(root, dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        Main.system(command);
    }

    private static void DisplayVisited(PrintWriter dotFile, BiTreeNode root) {
        if (root != null) {
            if (root.visited) {
                dotFile.printf("\"%s_H=%d_B=%d\" [color=red]\n",
                               root.value.name(),
                               root.height,
                               BiTreeBalanceFactor(root));
            } else {
                dotFile.printf("\"%s_H=%d_B=%d\"\n",
                               root.value.name(),
                               root.height,
                               BiTreeBalanceFactor(root));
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

            Queue<BiTreeNode> pQueue = Queue.CreateQueue();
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
                        dotFile.printf("\"%s_H=%d_B=%d\" %s {\"%s_H=%d_B=%d\"} [label=\"L\"]\n",
                                       curNode.value.name(),
                                       curNode.height,
                                       BiTreeBalanceFactor(curNode),
                                       edgeConnectorStr,
                                       curNode.leftChild.value.name(),
                                       curNode.leftChild.height,
                                       BiTreeBalanceFactor(curNode.leftChild));
                        Queue.QueueEnqueue(pQueue, curNode.leftChild);
                    } else {
                        dotFile.printf("\"%s_H=%d_B=%d\" %s {\"%s%d\"} [label=\"L\"] [style=invis]\n",
                                       curNode.value.name(),
                                       curNode.height,
                                       BiTreeBalanceFactor(curNode),
                                       edgeConnectorStr,
                                       hiddenNodePrefix,
                                       hiddenNodeCnt);
                        dotFile.printf("\"%s%d\" [style=invis]\n", hiddenNodePrefix, hiddenNodeCnt);
                        hiddenNodeCnt++;
                    }

                    if (curNode.rightChild != null) {
                        dotFile.printf("\"%s_H=%d_B=%d\" %s {\"%s_H=%d_B=%d\"} [label=\"R\"]\n",
                                       curNode.value.name(),
                                       curNode.height,
                                       BiTreeBalanceFactor(curNode),
                                       edgeConnectorStr,
                                       curNode.rightChild.value.name(),
                                       curNode.rightChild.height,
                                       BiTreeBalanceFactor(curNode.rightChild));
                        Queue.QueueEnqueue(pQueue, curNode.rightChild);
                    } else {
                        dotFile.printf("\"%s_H=%d_B=%d\" %s {\"%s%d\"} [label=\"R\"] [style=invis]\n",
                                       curNode.value.name(),
                                       curNode.height,
                                       BiTreeBalanceFactor(curNode),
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
            // like fopen() returning NULL in C: silently skip
        }
    }

    /////////////////////////////////// Binary Search Tree ///////////////////////////////////////////

    public static int GetMax(int h1, int h2) {
        return (h1 > h2) ? h1 : h2;
    }

    public static int BiTreeHeight(BiTreeNode root) {
        if (root != null) {
            return root.height;
        } else {
            return 0;
        }
    }

    private static void UpdateHeight(BiTreeNode root) {
        if (root != null) {
            int max = GetMax(BiTreeHeight(root.leftChild), BiTreeHeight(root.rightChild));
            root.height = max + 1;
        }
    }

    public static int BiTreeBalanceFactor(BiTreeNode root) {
        if (root != null) {
            return BiTreeHeight(root.leftChild) - BiTreeHeight(root.rightChild);
        } else {
            return 0;
        }
    }

    /*
    ------------------------------------------------------------------------
      Before rotation                           After right rotation
    ------------------------------------------------------------------------
          *pNodePtr                                *pNodePtr
              .                                        .
              .                                        .
              .                                        .
              V                                        V
            NodeC                                    NodeA
           /                                         /    \
        NodeA                                     Node0   NodeC
        /   \                                             /
     Node0   NodeB (or NULL)                            NodeB (or NULL)
    ------------------------------------------------------------------------
     */
    public static void BiTreeRightRotate(NodePtr pNodePtr) {
        BiTreeNode pNodeC = pNodePtr.get();
        BiTreeNode pNodeA = pNodeC.leftChild;
        BiTreeNode pNodeB = pNodeA.rightChild;

        pNodeA.rightChild = pNodeC;
        pNodeC.leftChild = pNodeB;
        // NodeC's height should be updated before NodeA's height
        UpdateHeight(pNodeC);
        UpdateHeight(pNodeA);
        // Let *pNodePtr point to NodeA
        pNodePtr.set(pNodeA);
    }

    /*
    -----------------------------------------------------------------------
      Before rotation                After left rotation
    -----------------------------------------------------------------------
          *pNodePtr                     *pNodePtr
              .                             .
              .                             .
              .                             .
              V                             V
            NodeA                         NodeC
                \                         /   \
               NodeC                  NodeA   Node0
               /   \                      \
           NodeB   Node0                  NodeB
         (or NULL)                        (or NULL)
    -----------------------------------------------------------------------
     */
    public static void BiTreeLeftRotate(NodePtr pNodePtr) {
        BiTreeNode pNodeA = pNodePtr.get();
        BiTreeNode pNodeC = pNodeA.rightChild;
        BiTreeNode pNodeB = pNodeC.leftChild;

        pNodeC.leftChild = pNodeA;
        pNodeA.rightChild = pNodeB;
        // NodeA's height should be updated before NodeC's height
        UpdateHeight(pNodeA);
        UpdateHeight(pNodeC);
        // Let *pNodePtr point to NodeC
        pNodePtr.set(pNodeC);
    }

    /*
        Rotate the subtree pointed to by *pNodePtr when necessary.

        pRoot and pCnt are used in generating images for visualizing the algorithms.

        We define:

        The balance factor of a tree node:

            BalanceFactor(pNode) = Height(pNode.leftChild) - Height(pNode.rightChild)

        The height of a empty tree (pNode == null) is 0.
        BTW, some people define the height of the node (pointed to by pNode) to be -1 when pNode is null.

        A tree node is left-heavy when its balance factor is larger than 0  (bf > 0).
        A tree node is right-heavy when its balance factor is smaller than 0 (bf < 0).
     */
    private static void BiTreeSelfBalance(NodePtr pRoot, NodePtr pNodePtr, long[] pCnt, String graphName, String fileName) {
        BiTreeNode pNode = pNodePtr.get();
        assert pNode != null;

        // calculate its balance factor
        int bFactor = BiTreeBalanceFactor(pNode);

        if (bFactor > 1 && BiTreeBalanceFactor(pNode.leftChild) >= 0) {
            /*
                Left-Left Case:  the unbalanced node is left-heavy, and its left child is left-heavy or in-balance

                                 Suppose NodeC has a right child, NodeD.
                                 When NodeD is deleted from the AVL Tree, NodeC becomes unbalanced.
                                 But NodeC's left child (NodeA) can be in-balance when NodeB exists.

                            *pNodePtr
                                .
                                .
                                .
                                V
                              NodeC  (unbalanced node)
                               /
                            NodeA
                            /   \
                        Node0   NodeB (or NULL)
             */
            System.out.printf("Left-Left Case: Right Rotate\n");
            BiTreeRightRotate(pNodePtr);
        }
        else if (bFactor < -1 && BiTreeBalanceFactor(pNode.rightChild) <= 0) {
            /*
                Right-Right Case: the unbalanced node is right-heavy, and its right child is right-heavy or in-balance

                        *pNodePtr
                            .
                            .
                            .
                            V
                          NodeA  (unbalanced node)
                             \
                            NodeC
                            /   \
                        NodeB   Node0
                      (or NULL)
             */
            System.out.printf("Right-Right Case: Left Rotate\n");
            BiTreeLeftRotate(pNodePtr);
        }
        else if (bFactor > 1 && BiTreeBalanceFactor(pNode.leftChild) < 0) {
            /*
                Left-Right Case:  the unbalanced node is left-heavy, and its left child is right-heavy

                            *pNodePtr
                                .
                                .
                                .
                                V
                              NodeC   (unbalanced)
                               /
                            NodeA
                               \
                              NodeB

             */
            System.out.printf("Left-Right Case: Left Rotate + Right Rotate\n");
            BiTreeLeftRotate(leftOf(pNode));
            pCnt[0]++;
            GenOneImage(pRoot.get(), graphName, fileName, pCnt[0]);
            BiTreeRightRotate(pNodePtr);
        }
        else if (bFactor < -1 && BiTreeBalanceFactor(pNode.rightChild) > 0) {
            /*
                Right-Left Case:  the unbalanced node is right-heavy, and its right child is left-heavy

                            *pNodePtr
                                .
                                .
                                .
                                V
                              NodeA  (unbalanced)
                                 \
                                NodeC
                                /
                            NodeB
             */
            System.out.printf("Right-Left Case: Right Rotate + Left Rotate\n");
            BiTreeRightRotate(rightOf(pNode));
            pCnt[0]++;
            GenOneImage(pRoot.get(), graphName, fileName, pCnt[0]);
            BiTreeLeftRotate(pNodePtr);
        }
    }

    public static void BiTreeInsert(NodePtr pRoot, NodePtr pNodePtr, long numVal, String nodeName, long[] pCnt) {
        BiTreeNode pNode = pNodePtr.get();
        assert pCnt != null;
        String graphName = "BiTreeBiTreeInsert";
        String fileName = "images/BiTreeBiTreeInsert";
        if (pNode == null) {
            BiTreeNode tmp = CreateBinaryTreeNode(numVal, nodeName, null, null);
            pNodePtr.set(tmp);
            System.out.printf("inserting %d\n", numVal);
            return;
        } else {
            // on stack
            pNode.visited = true;
            if (numVal < pNode.value.numVal()) {
                BiTreeInsert(pRoot, leftOf(pNode), numVal, nodeName, pCnt);
            } else if (numVal > pNode.value.numVal()) {
                BiTreeInsert(pRoot, rightOf(pNode), numVal, nodeName, pCnt);
            } else {
                // If numVal is already in the binary search tree, do nothing.
                // off stack
                pNode.visited = false;
                return;
            }

            // recalculate and store its height
            pNode.height = 1 + GetMax(BiTreeHeight(pNode.leftChild), BiTreeHeight(pNode.rightChild));

            pCnt[0]++;
            GenOneImage(pRoot.get(), graphName, fileName, pCnt[0]);

            BiTreeSelfBalance(pRoot, pNodePtr, pCnt, graphName, fileName);
            // off stack
            pNode.visited = false;

            /*  (#if 0 in C)

            pNode.height = 1 + GetMax(BiTreeHeight(pNode.leftChild), BiTreeHeight(pNode.rightChild));

            pCnt[0]++;
            GenOneImage(pRoot.get(), graphName, fileName, pCnt[0]);

            int bFactor = BiTreeBalanceFactor(pNode);

            if (bFactor > 1 && numVal < pNode.leftChild.value.numVal()) {
                System.out.printf("Left Left Case: Right Rotate\n");
                BiTreeRightRotate(pNodePtr);
            }
            else if (bFactor < -1 && numVal > pNode.rightChild.value.numVal()) {
                System.out.printf("Right Right Case: Left Rotate\n");
                BiTreeLeftRotate(pNodePtr);
            }
            else if (bFactor > 1 && numVal > pNode.leftChild.value.numVal()) {
                System.out.printf("Left Right Case: Left Rotate + Right Rotate\n");
                BiTreeLeftRotate(leftOf(pNode));
                BiTreeRightRotate(pNodePtr);

            }
            else if (bFactor < -1 && numVal < pNode.rightChild.value.numVal()) {
                System.out.printf("Right Left Case: Right Rotate + Left Rotate\n");
                BiTreeRightRotate(rightOf(pNode));
                BiTreeLeftRotate(pNodePtr);
            }
            */
        }
    }

    /*  (#if 0 in C)
    public static BiTreeNode BiTreeSearch(BiTreeNode root, long numVal) {
        if (______Q1______) {
            return ______Q2______;
        } else if (numVal == root.value.numVal()) {
            return ______Q3______;
        } else if (numVal < root.value.numVal()) {
            return ______Q4______;
        } else { // numVal > root.value.numVal()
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

    // The parameter pRoot is only used for generating the image of the binary search tree.
    // In this recursive function, pNodePtr.get() might point to a sub-tree in the BST.
    public static void BiTreeDelete(NodePtr pRoot, NodePtr pNodePtr, long numVal, long[] pCnt) {
        assert pCnt != null;
        String graphName = "BiTreeDelete";
        String fileName = "images/BiTreeDelete";
        BiTreeNode pNode = pNodePtr.get();
        if (pNode != null) {
            // It is on stack
            pNode.visited = true;
            if (numVal < pNode.value.numVal()) {
                BiTreeDelete(pRoot, leftOf(pNode), numVal, pCnt);
            } else if (numVal > pNode.value.numVal()) {
                BiTreeDelete(pRoot, rightOf(pNode), numVal, pCnt);
            } else {
                /************************************************************************
                    If the node (to be deleted) has:

                        0 child:

                            leftChild == null && rightChild == null    // case 00

                        1 child:

                            leftChild == null && rightChild != null    // case 01

                            or
                            leftChild != null && rightChild == null    // case 10

                        2 children:

                            leftChild != null && rightChild != null    // case 11

                 **************************************************************************/

                if (pNode.leftChild == null) {   // case 00 and case 01
                    BiTreeNode tmp = pNode.rightChild;
                    System.out.printf("deleting %d\n", pNode.value.numVal());
                    pNodePtr.set(tmp);
                } else if (pNode.rightChild == null) { // case 10
                    BiTreeNode tmp = pNode.leftChild;
                    System.out.printf("deleting %d\n", pNode.value.numVal());
                    pNodePtr.set(tmp);
                } else {
                    // case 11:  with two children
                    // Get pNode's in-order successor, which is left-most node in its right sub-tree.
                    BiTreeNode pSuccessor = BiTreeMinValueNode(pNode.rightChild);

                    // (Swapping is done for clearer debugging output)
                    // Swap the values of the node pointed to by pNode and its in-order successor
                    NodeValue val = pNode.value;
                    // Copy the successor's value (this copy is necessary)
                    pNode.value = pSuccessor.value;
                    pSuccessor.value = val;

                    // Display the inconsistent state
                    pCnt[0]++;
                    GenOneImage(pRoot.get(), graphName, fileName, pCnt[0]);

                    // Now, numVal is in right sub-tree. Let us recursively delete it.
                    // Temporarily, the whole binary search tree is at an inconsistent state.
                    // It will become consistent when the deletion is really done.
                    BiTreeDelete(pRoot, rightOf(pNode), pSuccessor.value.numVal(), pCnt);
                }
            }
            //
            pNode = pNodePtr.get();
            // If it is null, just return.
            if (pNode == null) {
                return;
            }

            // recalculate and store its height
            pNode.height = 1 + GetMax(BiTreeHeight(pNode.leftChild), BiTreeHeight(pNode.rightChild));
            pCnt[0]++;
            GenOneImage(pRoot.get(), graphName, fileName, pCnt[0]);

            BiTreeSelfBalance(pRoot, pNodePtr, pCnt, graphName, fileName);
            // It is not on stack
            pNode.visited = false;
        }
    }
}
