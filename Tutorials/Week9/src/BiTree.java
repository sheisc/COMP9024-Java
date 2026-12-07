import java.io.FileNotFoundException;
import java.io.PrintStream;

/*
    Java port of BiTree.c / BiTree.h

    BiTreeNodePtr (struct BiTreeNode *) in C is simply a reference to a BiTreeNode object in Java.
 */
public class BiTree {
    // Max length of an identifier (e.g., the name for a tree node)
    static final int MAX_ID_LEN = 127;

    // token value
    static class NodeValue {
        // e.g, "9000", "Node A", "Node B"
        String name = "";
        // value of an integer, e.g., 2024
        long numVal;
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
    enum NodeState {
        NS_FROM_UP,      // 0
        NS_FROM_LEFT,    // 1
        NS_FROM_RIGHT,   // 2
    }

    static class BiTreeNode {
        /*
         The value of a binary tree node:

         1. an integer for representing the node's value (e.g., 300),

         2. a string for representing its node name
         */
        NodeValue value = new NodeValue();
        // left subtree
        BiTreeNode leftChild;
        // right subtree
        BiTreeNode rightChild;
        // the current state when this node is pushed on the data stack (in non-recursive traversals)
        NodeState state;
        // whether this node has been visited
        int visited;
    }

    // typedef void (* NodeVisitor)(BiTreeNodePtr pNode);
    @FunctionalInterface
    interface NodeVisitor {
        void visit(BiTreeNode pNode);
    }

    /*
        Create a binary tree node.
     */
    static BiTreeNode CreateBinaryTreeNode(long numVal, String nodeName, BiTreeNode left, BiTreeNode right) {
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
        pNode.visited = 0;
        return pNode;
    }

// #if 0
/*
    static BiTreeNode CreateBinaryTree() {
        //*********************************
        //
        //       100
        //      /   \
        //    98    101
        //   /  \
        // 97    99
        //
        //*********************************
        // #if 1
        // To be simple, let's manually create the binary tree.
        BiTreeNode leftLeft = CreateBinaryTreeNode(97, null, null, null);
        BiTreeNode leftRight = CreateBinaryTreeNode(99, null, null, null);
        BiTreeNode left = CreateBinaryTreeNode(98, null, leftLeft, leftRight);
        BiTreeNode right = CreateBinaryTreeNode(101, null, null, null);
        BiTreeNode root = CreateBinaryTreeNode(100, null, left, right);
        // #else
        // // To be simple, let's manually create the binary tree.
        // BiTreeNode leftLeft = CreateBinaryTreeNode(97, "Node A", null, null);
        // BiTreeNode leftRight = CreateBinaryTreeNode(99, "Node C", null, null);
        // BiTreeNode left = CreateBinaryTreeNode(98, "Node B", leftLeft, leftRight);
        // BiTreeNode right = CreateBinaryTreeNode(101, "Node E", null, null);
        // BiTreeNode root = CreateBinaryTreeNode(100, "Node D", left, right);
        // #endif
        return root;
    }
*/
// #endif

    // In C, the heap memory is freed here; in Java, the garbage collector does it.
    static void ReleaseBinaryTree(BiTreeNode root) {
        if (root != null) {
            ReleaseBinaryTree(root.leftChild);
            ReleaseBinaryTree(root.rightChild);
            root.leftChild = null;
            root.rightChild = null;
        }
    }

    static void PreOrderTraversal(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            visit.visit(root);
            PreOrderTraversal(root.leftChild, visit);
            PreOrderTraversal(root.rightChild, visit);
        }
    }


    static void InOrderTraversal(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            InOrderTraversal(root.leftChild, visit);
            visit.visit(root);
            InOrderTraversal(root.rightChild, visit);
        }
    }

    static void PostOrderTraversal(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            PostOrderTraversal(root.leftChild, visit);
            PostOrderTraversal(root.rightChild, visit);
            visit.visit(root);
        }
    }

    static void GenOneImage(BiTreeNode root, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        BiTree2Dot(root, dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        Sys.system(command);
    }

    static void DisplayVisited(PrintStream dotFile, BiTreeNode root) {
        if (root != null) {
            if (root.visited != 0) {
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
    static void BiTree2Dot(BiTreeNode root,
                           String filePath,
                           String graphName,
                           boolean displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintStream dotFile = new PrintStream(filePath)) {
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
            // like fopen() returning NULL in C: do nothing
        }
    }

    /////////////////////////////////// Binary Search Tree ///////////////////////////////////////////

    /*
        Java has no pointers to variables, so "BiTreeNodePtr *" (the address of a variable/field
        holding a BiTreeNodePtr, e.g., &root or &pNode->leftChild) is emulated by NodePtrRef,
        which can read (*pNodePtr) and write (*pNodePtr = ...) that variable/field.
     */
    interface NodePtrRef {
        BiTreeNode get();               // *pNodePtr
        void set(BiTreeNode pNode);     // *pNodePtr = pNode
    }

    // A local variable of type BiTreeNodePtr whose address can be taken (e.g., 'root' in main())
    static class NodePtrVar implements NodePtrRef {
        BiTreeNode ptr;

        public BiTreeNode get() { return ptr; }

        public void set(BiTreeNode pNode) { ptr = pNode; }
    }

    // &(pNode->leftChild)
    static NodePtrRef LeftChildRef(BiTreeNode pNode) {
        return new NodePtrRef() {
            public BiTreeNode get() { return pNode.leftChild; }

            public void set(BiTreeNode p) { pNode.leftChild = p; }
        };
    }

    // &(pNode->rightChild)
    static NodePtrRef RightChildRef(BiTreeNode pNode) {
        return new NodePtrRef() {
            public BiTreeNode get() { return pNode.rightChild; }

            public void set(BiTreeNode p) { pNode.rightChild = p; }
        };
    }

    static void BiTreeInsert(NodePtrRef pNodePtr, long numVal, String nodeName) {
        BiTreeNode pNode = pNodePtr.get();
        if (pNode == null) {
            BiTreeNode tmp = CreateBinaryTreeNode(numVal, nodeName, null, null);
            pNodePtr.set(tmp);
        } else {
            if (numVal < pNode.value.numVal) {
                BiTreeInsert(LeftChildRef(pNode), numVal, nodeName);
            } else if (numVal > pNode.value.numVal) {
                BiTreeInsert(RightChildRef(pNode), numVal, nodeName);
            } else {
                // If numVal is already in the binary search tree, do nothing.
            }
        }
    }

// #if 0
/*
    static BiTreeNode BiTreeSearch(BiTreeNode root, long numVal) {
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
// #endif

    static BiTreeNode BiTreeMinValueNode(BiTreeNode root) {
        BiTreeNode cur = root;
        // Get the left-most node
        while ((cur != null) && (cur.leftChild != null)) {
            cur = cur.leftChild;
        }
        return cur;
    }

    // 'static long cnt' inside BiTreeDelete() in C
    static long deleteCnt = 0;

    // The parameter pRoot is only used for generating the image of the binary search tree.
    // In this recursive function, *pNodePtr might point to a sub-tree in the BST.
    static void BiTreeDelete(NodePtrRef pRoot, NodePtrRef pNodePtr, long numVal) {
        BiTreeNode pNode = pNodePtr.get();
        if (pNode != null) {
            if (numVal < pNode.value.numVal) {
                BiTreeDelete(pRoot, LeftChildRef(pNode), numVal);
            } else if (numVal > pNode.value.numVal) {
                BiTreeDelete(pRoot, RightChildRef(pNode), numVal);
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
                    // free(pNode) in C
                    pNodePtr.set(tmp);

                    deleteCnt++;
                    GenOneImage(pRoot.get(), "BiTreeDelete", "images/BiTreeDelete", deleteCnt);
                } else if (pNode.rightChild == null) { // case 10
                    BiTreeNode tmp = pNode.leftChild;
                    System.out.printf("deleting %d\n", pNode.value.numVal);
                    // free(pNode) in C
                    pNodePtr.set(tmp);

                    deleteCnt++;
                    GenOneImage(pRoot.get(), "BiTreeDelete", "images/BiTreeDelete", deleteCnt);
                } else {
                    // case 11:  with two children
                    // Get pNode's in-order successor, which is left-most node in its right sub-tree.
                    BiTreeNode pSuccessor = BiTreeMinValueNode(pNode.rightChild);

                    // (Swapping is done for clearer debugging output)
                    // Swap the values of the node pointed to by pNode and its in-order successor
                    // (in C, NodeValue is a struct copied by value; here we swap the references)
                    NodeValue val = pNode.value;
                    // Copy the successor's value (this copy is necessary)
                    pNode.value = pSuccessor.value;
                    pSuccessor.value = val;

                    // Display the inconsistent state
                    deleteCnt++;
                    GenOneImage(pRoot.get(), "BiTreeDelete", "images/BiTreeDelete", deleteCnt);
                    // Now, numVal is in right sub-tree. Let us recursively delete it.
                    // Temporarily, the whole binary search tree is at an inconsistent state.
                    // It will become consistent when the deletion is really done.
                    BiTreeDelete(pRoot, RightChildRef(pNode), pSuccessor.value.numVal);
                }
            }
        }
    }
}
