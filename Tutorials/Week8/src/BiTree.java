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

    static BiTreeNode CreateBinaryTree() {
        /*********************************

               100
              /   \
            98    101
           /  \
         97    99

         *********************************/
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

    // In C, the heap memory is freed here; in Java, the garbage collector does it.
    static void ReleaseBinaryTree(BiTreeNode root) {
        if (root != null) {
            ReleaseBinaryTree(root.leftChild);
            ReleaseBinaryTree(root.rightChild);
            root.leftChild = null;
            root.rightChild = null;
        }
    }

    static void ResetNodeState(BiTreeNode root) {
        if (root != null) {
            ResetNodeState(root.leftChild);
            ResetNodeState(root.rightChild);
            root.visited = 0;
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

    // 'static long cnt' inside PreOrderTraversal2() in C
    static long preOrderCnt = 0;

    static void PreOrderTraversal2(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            Stack<BiTreeNode> pStack = Stack.CreateStack();
            root.state = NodeState.NS_FROM_UP;

            GenOneImage(root, "PreOrderTraversal2", "images/PreOrderTraversal2", preOrderCnt);

            Stack.StackPush(pStack, root);
            while (!Stack.StackIsEmpty(pStack)) {
                BiTreeNode curNode = Stack.StackPeek(pStack);
                switch (curNode.state) {
                case NS_FROM_UP:
                    visit.visit(curNode);
                    preOrderCnt++;
                    GenOneImage(root, "PreOrderTraversal2", "images/PreOrderTraversal2", preOrderCnt);
                    // When curNode becomes the top node again, it means we have visited its left sub-tree.
                    curNode.state = NodeState.NS_FROM_LEFT;
                    // Push its left child (if existing)
                    if (curNode.leftChild != null) {
                        curNode.leftChild.state = NodeState.NS_FROM_UP;
                        Stack.StackPush(pStack, curNode.leftChild);
                    }
                    break;
                case NS_FROM_LEFT:
                    // When curNode becomes the top node again, it means we have visited its right sub-tree.
                    curNode.state = NodeState.NS_FROM_RIGHT;
                    if (curNode.rightChild != null) {
                        curNode.rightChild.state = NodeState.NS_FROM_UP;
                        Stack.StackPush(pStack, curNode.rightChild);
                    }
                    break;
                case NS_FROM_RIGHT:
                    // We can pop the node now
                    Stack.StackPop(pStack);
                    break;
                default:
                    break;
                }
            }
            Stack.ReleaseStack(pStack);
        }
    }

// #if 0
/*
    //
    //  Please complete the code in Q1-Q5.
    //
    //  Non-recursive in-order traversal.
    //
    static void InOrderTraversal2(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            Stack<BiTreeNode> pStack = Stack.CreateStack();
            root.state = NodeState.NS_FROM_UP;

            Stack.StackPush(pStack, root);
            while (!Stack.StackIsEmpty(pStack)) {
                BiTreeNode curNode = Stack.StackPeek(pStack);

                switch (curNode.state) {
                case NS_FROM_UP:
                    ______Q1______;
                    if (curNode.leftChild != null) {
                        ______Q2______;
                        Stack.StackPush(pStack, curNode.leftChild);
                    }
                    break;
                case NS_FROM_LEFT:
                    ______Q3______;
                    ______Q4______;
                    if (curNode.rightChild != null) {
                        curNode.rightChild.state = NodeState.NS_FROM_UP;
                        Stack.StackPush(pStack, curNode.rightChild);
                    }
                    break;
                case NS_FROM_RIGHT:
                    ______Q5______;
                    break;
                default:
                    break;
                }
            }
            Stack.ReleaseStack(pStack);
        }
    }
*/
// #endif

    // 'static long cnt' inside PostOrderTraversal2() in C
    static long postOrderCnt = 0;

    static void PostOrderTraversal2(BiTreeNode root, NodeVisitor visit) {
        if (root != null) {
            Stack<BiTreeNode> pStack = Stack.CreateStack();
            root.state = NodeState.NS_FROM_UP;

            GenOneImage(root, "PostOrderTraversal2", "images/PostOrderTraversal2", postOrderCnt);

            Stack.StackPush(pStack, root);
            while (!Stack.StackIsEmpty(pStack)) {
                BiTreeNode curNode = Stack.StackPeek(pStack);
                switch (curNode.state) {
                case NS_FROM_UP:
                    // When curNode becomes the top node again, it means we have visited its left sub-tree.
                    curNode.state = NodeState.NS_FROM_LEFT;
                    // Push its left child (if existing)
                    if (curNode.leftChild != null) {
                        curNode.leftChild.state = NodeState.NS_FROM_UP;
                        Stack.StackPush(pStack, curNode.leftChild);
                    }
                    break;
                case NS_FROM_LEFT:
                    // when curNode becomes the top node again, it means we have visited its right sub-tree.
                    curNode.state = NodeState.NS_FROM_RIGHT;
                    // Push its right child (if existing)
                    if (curNode.rightChild != null) {
                        curNode.rightChild.state = NodeState.NS_FROM_UP;
                        Stack.StackPush(pStack, curNode.rightChild);
                    }
                    break;
                case NS_FROM_RIGHT:
                    visit.visit(curNode);
                    postOrderCnt++;
                    GenOneImage(root, "PostOrderTraversal2", "images/PostOrderTraversal2", postOrderCnt);
                    // We can pop the node now
                    Stack.StackPop(pStack);
                    break;
                default:
                    break;
                }
            }
            Stack.ReleaseStack(pStack);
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
            // like fopen() returning NULL in C: do nothing
        }
    }
}
