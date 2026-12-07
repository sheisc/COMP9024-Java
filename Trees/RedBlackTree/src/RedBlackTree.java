/*
    Red-Black Tree (Java port of RedBlackTree.h and RedBlackTree.c).

    In C, many functions take 'RBTreeNodePtr *pNodePtr' (a pointer to the link which points to a node),
    so that a rotation can update the parent's left/right field (or the root variable) in place.
    In Java, we model such a link with the interface NodePtr:

        C                          Java
        ----------------------     --------------------------------
        *pNodePtr                  pNodePtr.get()
        *pNodePtr = x;             pNodePtr.set(x);
        &pNode->left               leftOf(pNode)
        &pNode->right              rightOf(pNode)
        &root                      a RootPtr object holding the root

    'long *pCnt' is modelled as a one-element array 'long[] pCnt'.
 */
public class RedBlackTree {

    // Max length of an identifier (e.g., the name for a tree node)
    public static final int MAX_ID_LEN = 127;

    // Node value
    //   e.g, "9000", "Node A", "Node B"  (the name field is commented out in C as well)
    //   value of an integer, e.g., 2024
    public record NodeValue(long numVal) {}

    public enum NodeColor {
        RED,    // 0
        BLACK,  // 1
    }

    // used to generate fake (but unique) "addresses" for the nodes in the dot files, since Java has no %p
    private static long nextNodeId = 0;

    public static final class RBTreeNode {
        // left subtree
        public RBTreeNode left;
        // right subtree
        public RBTreeNode right;
        // red or black
        public NodeColor color;
        // The value of a binary tree node:
        public NodeValue value;

        // For testing and algorithm visualization
        // Speed up CheckRBTree()
        public int blackHeight;
        // whether this node has been visited
        public boolean visited;

        // Stand-in for the node's address (C prints it with "%p" in the dot files)
        public final long fakeAddr = 0x555555550000L + 0x20L * (++nextNodeId);
    }

    // A pointer to a link (RBTreeNodePtr * in C)
    public interface NodePtr {
        RBTreeNode get();
        void set(RBTreeNode node);
    }

    // &root in C
    public static final class RootPtr implements NodePtr {
        private RBTreeNode root;
        public RBTreeNode get() { return root; }
        public void set(RBTreeNode node) { root = node; }
    }

    // &pNode->left in C
    public static NodePtr leftOf(RBTreeNode pNode) {
        return new NodePtr() {
            public RBTreeNode get() { return pNode.left; }
            public void set(RBTreeNode node) { pNode.left = node; }
        };
    }

    // &pNode->right in C
    public static NodePtr rightOf(RBTreeNode pNode) {
        return new NodePtr() {
            public RBTreeNode get() { return pNode.right; }
            public void set(RBTreeNode node) { pNode.right = node; }
        };
    }

    @FunctionalInterface
    public interface NodeVisitor {
        void visit(RBTreeNode pNode);
    }

    //
    private enum DoubleBlackState {
        // no violation in deletion or fixed
        NO_DOUBLE_BACK,
        // violation in deletion generated
        DOUBLE_BLACK_GENERATED,
        // violation in deletion propagated from its left child
        DOUBLE_BLACK_FROM_LEFT,
        // violation in deletion propagated from its right child
        DOUBLE_BLACK_FROM_RIGHT,
    }

    private enum TraversalDirection {
        // the node being visited is a left node
        TURN_LEFT,
        // the node being visited is a right node
        TURN_RIGHT
    }

    // whether to generate intermediate images in inserting or deleting nodes
    // (#define ENABLE_GEN_INTERMEDIATE_IMAGES in C)
    private static final boolean ENABLE_GEN_INTERMEDIATE_IMAGES = true;

    // GEN_ONE_IMAGE(comment, nodeKey) in C
    private static void GEN_ONE_IMAGE(NodePtr pRoot, String graphName, String fileName, long[] pCnt,
                                      String comment, long nodeKey) {
        if (ENABLE_GEN_INTERMEDIATE_IMAGES && hasIntermediateImages != 0) {
            pCnt[0]++;
            RBTree2Dot.RBTreeGenOneImage(pRoot.get(), graphName, fileName, pCnt[0], comment, nodeKey);
        }
    }

    private static final int ILLEGAL_TREE_HEIGHT = -1;

    /*
        The cases in FixViolationsInInsertion():

        e.g., RedParentRedUncle_RXXX represents

                    Grandparent
                     /     \
                    /       \
            Red Parent     Red Uncle
                /
               /
            Red Child (inserted)
     */
    private enum RBTreeNodeState {
        // R + R
        RedParentRedUncle_RXXX, // red parent, red uncle, left red child
        RedParentRedUncle_XRXX, // red parent, red uncle, right red child
        RedUncleRedParent_XXRX, // red uncle, red parent, left red child
        RedUncleRedParent_XXXR, // red uncle, red parent, right red child
        // R + B
        RedParentBlackUncle_RXXX, // red parent, black uncle, left red child
        RedParentBlackUncle_XRXX, // red parent, black uncle, right red child
        BlackUncleRedParent_XXRX, // black uncle, red parent, left red child
        BlackUncleRedParent_XXXR, // black uncle, red parent, right red child
        // other: e.g., B + B
        OtherRBState,
    }

    private static long hasIntermediateImages = 0;

    public static void SetIntermediateImages(long enableState) {
        hasIntermediateImages = enableState;
    }

    private static void SetTreeNodeColor(RBTreeNode pNode, NodeColor color) {
        pNode.color = color;
    }

    public static boolean hasRedLeft(RBTreeNode pNode) {
        return pNode.left != null && pNode.left.color == NodeColor.RED;
    }

    public static boolean hasBlackLeft(RBTreeNode pNode) {
        return (pNode.left == null) || (pNode.left.color == NodeColor.BLACK);
    }

    public static boolean hasRedRight(RBTreeNode pNode) {
        return pNode.right != null && pNode.right.color == NodeColor.RED;
    }

    public static boolean hasBlackRight(RBTreeNode pNode) {
        return (pNode.right == null) || (pNode.right.color == NodeColor.BLACK);
    }

    private static RBTreeNodeState GetRBTreeNodeState(RBTreeNode pNode) {
        assert pNode != null;

        if (hasRedLeft(pNode) && hasRedRight(pNode)) {
            if (hasRedLeft(pNode.left)) {
                return RBTreeNodeState.RedParentRedUncle_RXXX;
            } else if (hasRedRight(pNode.left)) {
                return RBTreeNodeState.RedParentRedUncle_XRXX;
            } else if (hasRedLeft(pNode.right)) {
                return RBTreeNodeState.RedUncleRedParent_XXRX;
            } else if (hasRedRight(pNode.right)) {
                return RBTreeNodeState.RedUncleRedParent_XXXR;
            }
        } else if (hasRedLeft(pNode) && hasBlackRight(pNode)) {
            if (hasRedLeft(pNode.left)) {
                return RBTreeNodeState.RedParentBlackUncle_RXXX;
            } else if (hasRedRight(pNode.left)) {
                return RBTreeNodeState.RedParentBlackUncle_XRXX;
            }
        } else if (hasBlackLeft(pNode) && hasRedRight(pNode)) {
            if (hasRedLeft(pNode.right)) {
                return RBTreeNodeState.BlackUncleRedParent_XXRX;
            } else if (hasRedRight(pNode.right)) {
                return RBTreeNodeState.BlackUncleRedParent_XXXR;
            }
        }
        return RBTreeNodeState.OtherRBState;
    }

    /////////////////////////////////// Red-Black Tree ///////////////////////////////////////////

    public static void RBTreeResetBlackHeight(RBTreeNode pNode) {
        if (pNode != null) {
            pNode.blackHeight = ILLEGAL_TREE_HEIGHT;
            RBTreeResetBlackHeight(pNode.left);
            RBTreeResetBlackHeight(pNode.right);
        }
    }

    public static long RBTreeBlackHeight(RBTreeNode pNode) {
        if (pNode != null) {
            if (pNode.blackHeight != ILLEGAL_TREE_HEIGHT) {
                return pNode.blackHeight;
            }
            long leftLen = RBTreeBlackHeight(pNode.left);
            long rightLen = RBTreeBlackHeight(pNode.right);
            assert leftLen == rightLen;
            if (pNode.color == NodeColor.BLACK) {
                pNode.blackHeight = (int) (1 + leftLen);
                return 1 + leftLen;
            } else {
                pNode.blackHeight = (int) leftLen;
                return leftLen;
            }
        } else {
            return 0;
        }
    }

    // Ignore node color
    public static long RBTreeGetRealHeight(RBTreeNode pNode) {
        if (pNode != null) {
            long leftLen = RBTreeGetRealHeight(pNode.left);
            long rightLen = RBTreeGetRealHeight(pNode.right);
            return leftLen > rightLen ? (leftLen + 1) : (rightLen + 1);
        } else {
            return 0;
        }
    }

    private static RBTreeNode CreateRBTreeNode(long numVal, String nodeName, RBTreeNode left, RBTreeNode right) {
        RBTreeNode pNode = new RBTreeNode();
        pNode.value = new NodeValue(numVal);
        pNode.left = left;
        pNode.right = right;
        pNode.visited = false;
        pNode.blackHeight = ILLEGAL_TREE_HEIGHT;
        SetTreeNodeColor(pNode, NodeColor.RED);
        return pNode;
    }

    public static RBTreeNode CreateRBTree() {
        return null;
    }

    // In Java, the garbage collector reclaims the nodes (free() in C).
    public static void ReleaseRBTree(RBTreeNode root) {
        if (root != null) {
            ReleaseRBTree(root.left);
            ReleaseRBTree(root.right);
            root.left = null;
            root.right = null;
        }
    }

    public static void InOrderTraversal(RBTreeNode root, NodeVisitor visit) {
        if (root != null) {
            InOrderTraversal(root.left, visit);
            visit.visit(root);
            InOrderTraversal(root.right, visit);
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
    private static void RBTreeRightRotate(NodePtr pNodePtr) {
        RBTreeNode pNodeC = pNodePtr.get();
        RBTreeNode pNodeA = pNodeC.left;
        RBTreeNode pNodeB = pNodeA.right;

        pNodeA.right = pNodeC;
        pNodeC.left = pNodeB;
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
    private static void RBTreeLeftRotate(NodePtr pNodePtr) {
        RBTreeNode pNodeA = pNodePtr.get();
        RBTreeNode pNodeC = pNodeA.right;
        RBTreeNode pNodeB = pNodeC.left;

        pNodeC.left = pNodeA;
        pNodeA.right = pNodeB;
        pNodePtr.set(pNodeC);
    }

    //////////////////////////////////////////  RBTreeInsert() //////////////////////////////////////////////

    /*
        The unbalance might be propagated upward.
     */
    private static void FixViolationsInInsertion(NodePtr pRoot, NodePtr pNodePtr,
                                                 long[] pCnt, String graphName, String fileName) {
        RBTreeNode pNode = pNodePtr.get();
        assert pNode != null;

        RBTreeNodeState state = GetRBTreeNodeState(pNode);
        if (state == RBTreeNodeState.OtherRBState) {
            return;
        }
        //GEN_ONE_IMAGE("Before FixViolationsInInsertion()", pNodePtr.get().value.numVal());
        switch (state) {
        case RedParentRedUncle_RXXX:
        case RedParentRedUncle_XRXX:
        case RedUncleRedParent_XXRX:
        case RedUncleRedParent_XXXR:
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "red uncle + black grandparent:\n"
                        + "after coloring, propagate it upwards to",
                          pNode.value.numVal());
            /*
                RedParentRedUncle_RXXX:
                (Other three cases omitted)

                -----------------------------------------------------------------------
                        Initial                        After recoloring
                -----------------------------------------------------------------------

                     (*pNodePtr)                         (*pNodePtr)
                         |                                   |
                         |                                   |
                         V                                   V
                        Node (B)                         Node (R)
                      /      \                            /      \
                     /        \                          /        \
                 Red Parent    Red Uncle         Red Parent (B)    Red Uncle (B)
                   /                                   /
                  /                                   /
                Red Child (inserted)            Red Child

                -----------------------------------------------------------------------
             */
            SetTreeNodeColor(pNode, NodeColor.RED);
            SetTreeNodeColor(pNode.left, NodeColor.BLACK);
            SetTreeNodeColor(pNode.right, NodeColor.BLACK);

            break;
        case RedParentBlackUncle_RXXX:
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black right uncle + black grandparent:\n"
                        + "right rotation and coloring, to fix the red-red violation at the RXXX grandchild of",
                          pNode.value.numVal());
            /*
                -----------------------------------------------------------------------
                      Initial                   After right rotation and recoloring
                -----------------------------------------------------------------------

                     (*pNodePtr)                         (*pNodePtr)
                         |                                   |
                         |                                   |
                         V                                   V
                       Node (B)                          Red Parent (B)
                      /      \                            /      \
                     /        \                          /        \
                Red Parent   Black Uncle         Red Child      Node (R)
                   /         (null)                                  \
                  /                                                   \
                Red Child                                        Black Uncle (null)
                (inserted)
                -----------------------------------------------------------------------
             */
            RBTreeRightRotate(pNodePtr);

            SetTreeNodeColor(pNodePtr.get(), NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get().right, NodeColor.RED);

            break;
        case RedParentBlackUncle_XRXX:
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black right uncle + black grandparent:\n"
                        + "LR rotations and coloring, to fix the red-red violation at the XRXX grandchild of",
                          pNode.value.numVal());
            /*

                ------------------------------------------------------------------------------------------------------
                      Initial                      After left rotation         After right rotation and recoloring
                ------------------------------------------------------------------------------------------------------

                     (*pNodePtr)                        (*pNodePtr)                      (*pNodePtr)
                         |                                  |                                |
                         |                                  |                                |
                         V                                  V                                V
                       Node (B)                           Node (B)                       Red Child (B)
                      /      \                           /      \                         /      \
                     /        \                         /        \                       /        \
                Red Parent   Black Uncle           Red Child   Black Uncle      Red Parent      Node (R)
                     \       (null)                   /         (null)                               \
                      \                              /                                                \
                      Red Child                 Red Parent                                     Black Uncle (null)
                      (inserted)
                ------------------------------------------------------------------------------------------------------
             */
            RBTreeLeftRotate(leftOf(pNode));
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "After left rotation", pNode.left.value.numVal());

            RBTreeRightRotate(pNodePtr);

            SetTreeNodeColor(pNodePtr.get(), NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get().right, NodeColor.RED);

            break;
        case BlackUncleRedParent_XXRX:
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black left uncle + black grandparent:\n"
                        + "RL rotations and coloring, to fix the red-red violation at the XXRX grandchild of",
                          pNode.value.numVal());
            /*
                ------------------------------------------------------------------------------------------------------
                      Initial                       After right rotation          After left rotation and recoloring
                ------------------------------------------------------------------------------------------------------

                     (*pNodePtr)                        (*pNodePtr)                      (*pNodePtr)
                         |                                  |                                |
                         |                                  |                                |
                         V                                  V                                V
                        Node (B)                           Node (B)                        Red Child (B)
                      /      \                           /      \                          /      \
                     /        \                         /        \                        /        \
                Black Uncle   Red Parent           Black Uncle   Red Child             Node (R)    Red Parent
                 (null)       /                      (null)        \                    /
                             /                                      \                  /
                         Red Child                                Red Parent      Black Uncle
                         (inserted)                                                  (null)
                ------------------------------------------------------------------------------------------------------
             */
            RBTreeRightRotate(rightOf(pNode));
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "After right rotation", pNode.right.value.numVal());

            RBTreeLeftRotate(pNodePtr);

            SetTreeNodeColor(pNodePtr.get(), NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get().left, NodeColor.RED);

            break;
        case BlackUncleRedParent_XXXR:
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black left uncle + black grandparent:\n"
                        + "left rotation and coloring, to fix the red-red violation at the XXXR grandchild of",
                          pNode.value.numVal());
            /*
                -----------------------------------------------------------------------
                      Initial                    After left rotation and recoloring
                -----------------------------------------------------------------------

                     (*pNodePtr)                         (*pNodePtr)
                         |                                   |
                         |                                   |
                         V                                   V
                       Node (B)                          Red Parent (B)
                      /      \                            /      \
                     /        \                          /        \
                Black Uncle   Red Parent           Node (R)      Red Child
                  (null)         \                      /
                                  \                    /
                               Red Child         Black Uncle (null)
                               (inserted)
                -----------------------------------------------------------------------
             */
            RBTreeLeftRotate(pNodePtr);

            SetTreeNodeColor(pNodePtr.get(), NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get().left, NodeColor.RED);

            break;
        default:
            break;
        }
        GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                      "After fixing the red-red violation at the grandchild of", pNode.value.numVal());
    }

    private static void RecursiveRBTreeInsert(NodePtr pRoot, NodePtr pNodePtr, long numVal, String nodeName, long[] pCnt) {
        RBTreeNode pNode = pNodePtr.get();
        assert pCnt != null;

        String graphName = "RBTree";
        String fileName = "images/RBTree1Insert";

        if (pNode == null) {
            RBTreeNode tmp = CreateRBTreeNode(numVal, nodeName, null, null);
            pNodePtr.set(tmp);
            // System.out.printf("inserting %d\n", numVal);
            return;
        } else {
            // on stack
            pNode.visited = true;
            if (numVal < pNode.value.numVal()) {
                RecursiveRBTreeInsert(pRoot, leftOf(pNode), numVal, nodeName, pCnt);
            } else if (numVal > pNode.value.numVal()) {
                RecursiveRBTreeInsert(pRoot, rightOf(pNode), numVal, nodeName, pCnt);
            } else {
                // If numVal is already in the binary search tree, do nothing.
                // off stack
                pNode.visited = false;
                return;
            }
            // The inserted node is RED node. We will update black heights in FixViolationsInInsertion().
            FixViolationsInInsertion(pRoot, pNodePtr, pCnt, graphName, fileName);
            // off stack
            pNode.visited = false;
        }
    }

    public static void RBTreeInsert(NodePtr pRoot, NodePtr pNodePtr, long numVal, String nodeName, long[] pCnt) {
        RecursiveRBTreeInsert(pRoot, pNodePtr, numVal, nodeName, pCnt);
        RBTreeNode pNode = pNodePtr.get();
        pNode.color = NodeColor.BLACK;
    }

    //////////////////////////////////////////  RBTreeDelete() //////////////////////////////////////////////

    private static RBTreeNode BiTreeMaxValueNode(RBTreeNode root) {
        RBTreeNode cur = root;
        // Get the right-most node
        while ((cur != null) && (cur.right != null)) {
            cur = cur.right;
        }
        return cur;
    }

    /*
        The unbalance can be fixed in this function.
     */
    private static boolean FixRedRightSiblingInDeletion(NodePtr pRoot, NodePtr pNodePtr,
                                                        String graphName, String fileName, long[] pCnt) {
        RBTreeNode pNode = pNodePtr.get();
        GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                      "red right sibling + black parent:\n"
                    + "left rotation and coloring, to convert it into a black-sibling-red-parent violation",
                      pNode.value.numVal());
        // sibling will become a black grandparent
        SetTreeNodeColor(pNode.right, NodeColor.BLACK);
        SetTreeNodeColor(pNode, NodeColor.RED);
        /*

            -----------------------------------------------------------------------
                      Initial                      After left rotation + coloring
            -----------------------------------------------------------------------

                      (*pNodePtr)                              (*pNodePtr)
                          |                                        |
                          |                                        |
                          V                                        V
                      Node (B)                                Sibling (B)
                      /      \                                 /        \
                     /        \                               /          \
            Deleted (B)     Sibling (R)                  Node (R)      Black2
                             /      \                    /     \
                            /        \                  /       \
                        Black1       Black2       Deleted (B)    Black1

            =======================================================================
            Black1 and Black2 may have 0, 1, or 2 red children.

            The red-black tree needs to be rebalanced later.
            -----------------------------------------------------------------------
         */
        RBTreeLeftRotate(pNodePtr);
        GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                      "After left rotation and coloring,\n"
                    + "a black-sibling-red-parent violation at the left child of",
                      pNode.value.numVal());

        return FixBlackRightSiblingInDeletion(pRoot, leftOf(pNodePtr.get()), graphName, fileName, pCnt);
    }

    /*
        The unbalance can be fixed in this function.
     */
    private static boolean FixRedLeftSiblingInDeletion(NodePtr pRoot, NodePtr pNodePtr,
                                                       String graphName, String fileName, long[] pCnt) {
        RBTreeNode pNode = pNodePtr.get();
        GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                      "red left sibling + black parent:\n"
                    + "right rotation and coloring, to convert it into a black-sibling-red-parent violation",
                      pNode.value.numVal());
        // sibling will become a black grandparent
        SetTreeNodeColor(pNode.left, NodeColor.BLACK);
        SetTreeNodeColor(pNode, NodeColor.RED);
        /*
            -----------------------------------------------------------------------
                         Initial               After right rotation and recoloring
            -----------------------------------------------------------------------

                         (*pNodePtr)                         (*pNodePtr)
                             |                                   |
                             |                                   |
                             V                                   V
                          Node (B)                           Sibling (B)
                          /      \                           /     \
                         /        \                         /       \
                 Sibling (R)     Deleted (B)             Black1    Node (R)
                    /      \                                       /   \
                   /        \                                     /     \
               Black1       Black2                            Black2     Deleted (B)

            =======================================================================
            Black1 and Black2 may have 0, 1, or 2 red children.

            The red-black tree needs to be rebalanced later.
        -----------------------------------------------------------------------
         */
        RBTreeRightRotate(pNodePtr);
        GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                      "After right rotation and coloring,\n"
                    + "a black-sibling-red-parent violation at the right child of",
                      pNode.value.numVal());
        return FixBlackLeftSiblingInDeletion(pRoot, rightOf(pNodePtr.get()), graphName, fileName, pCnt);
    }

    /*
        The unbalance might be propagated upward.
     */
    private static boolean FixBlackRightSiblingInDeletion(NodePtr pRoot, NodePtr pNodePtr,
                                                          String graphName, String fileName, long[] pCnt) {
        RBTreeNode pNode = pNodePtr.get();

        if (hasBlackLeft(pNode.right) && hasBlackRight(pNode.right)) {
            if (pNode.color == NodeColor.RED) {
                GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                              "black right sibling + two black nephews + red parent:\n"
                            + "coloring, to fix double black at the left child of ", pNode.value.numVal());
            } else {
                GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                              "black right sibling + two black nephews + black parent:\n"
                            + "after coloring, propagate the double black upwards from the left child of", pNode.value.numVal());
            }
            /*
                Case 1:  black right sibling + two black nephews

                -----------------------------------------------------------------------
                        Initial                         After recoloring
                -----------------------------------------------------------------------

                       (*pNodePtr)                       (*pNodePtr)
                           |                                 |
                           |                                 |
                           v                                 v
                          Node                             Node (B)
                        /      \                          /      \
                       /        \                        /        \
                Deleted (B)    Sibling (B)        Deleted (B)    Sibling (R)
                                /  \                              /  \
                               /    \                            /    \
                             null    null                      null    null
                -----------------------------------------------------------------------

                We propagate the 'double black' (i.e., Deleted (B)) upwards if 'Node' was BLACK before recoloring.
                But if 'Node' was RED, then the red-black tree is balanced after recoloring.
             */
            boolean fixed = false;
            if (pNode.color == NodeColor.RED) {
                fixed = true;
            }
            SetTreeNodeColor(pNode.right, NodeColor.RED);
            SetTreeNodeColor(pNode, NodeColor.BLACK);

            return fixed;
        } else if (hasRedRight(pNode.right)) {
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black right sibling + red right nephew:\n"
                        + "left rotation and coloring, to fix the double black at the left child of", pNode.value.numVal());
            NodeColor rootColor = pNode.color;
            /*
                Case 2: black right sibling + red right nephew (Red2)

                -----------------------------------------------------------------------
                         Initial                After left rotation and recoloring
                -----------------------------------------------------------------------

                       (*pNodePtr)                       (*pNodePtr)
                           |                                 |
                           |                                 |
                           v                                 v
                        Node (rootColor)                   Sibling (rootColor)
                        /      \                          /      \
                       /        \                        /        \
                Deleted (B)    Sibling (B)           Node (B)    Red2 (B)
                                   \                   /
                                    \                 /
                                    Red2           Deleted (B)
                -----------------------------------------------------------------------
             */
            RBTreeLeftRotate(pNodePtr);

            SetTreeNodeColor(pNode, NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get().right, NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get(), rootColor);

        } else if (hasRedLeft(pNode.right)) {
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black right sibling + red left nephew:\n"
                        + "RL rotations and coloring, to fix the double black at the left child of", pNode.value.numVal());
            NodeColor rootColor = pNode.color;
            /*
                Case 3: black right sibling + red left nephew (Red1), but no red right nephew (Red2)

                ---------------------------------------------------------------------------------------------------------------
                         Initial                     After right rotation              After left rotation and  recoloring
                ---------------------------------------------------------------------------------------------------------------

                       (*pNodePtr)                       (*pNodePtr)                          (*pNodePtr)
                           |                                 |                                    |
                           |                                 |                                    |
                           v                                 v                                    v
                        Node (rootColor)                   Node (rootColor)                     Red1 (rootColor)
                        /      \                          /      \                             /      \
                       /        \                        /        \                           /        \
                Deleted (B)    Sibling (B)         Deleted (B)    Red1                  Node (B)    Sibling (B)
                                /  \                                 \                      /
                               /    \                                 \                    /
                             Red1   null                             Sibling (B)      Deleted (B)
                ---------------------------------------------------------------------------------------------------------------
             */
            RBTreeRightRotate(rightOf(pNodePtr.get()));

            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "After right rotation", pNodePtr.get().right.value.numVal());

            RBTreeLeftRotate(pNodePtr);

            SetTreeNodeColor(pNode, NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get(), rootColor);

        }
        return true;
    }

    /*
        The unbalance might be propagated upward.
     */
    private static boolean FixBlackLeftSiblingInDeletion(NodePtr pRoot, NodePtr pNodePtr,
                                                         String graphName, String fileName, long[] pCnt) {
        RBTreeNode pNode = pNodePtr.get();
        NodeColor rootColor = pNode.color;
        if (hasBlackLeft(pNode.left) && hasBlackRight(pNode.left)) {
            if (pNode.color == NodeColor.RED) {
                GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                              "black left sibling + two black nephews + red parent:\n "
                            + "coloring, to fix the double black at the right child of", pNode.value.numVal());
            } else {
                GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                              "black left sibling + two black nephews + black parent:\n"
                            + "after coloring, propagate the double black upwards from the right child of", pNode.value.numVal());
            }
            /*
                Case 1:  black left sibling + two black nephews

                -----------------------------------------------------------------------
                          Initial                        After recoloring
                -----------------------------------------------------------------------

                       (*pNodePtr)                         (*pNodePtr)
                           |                                   |
                           |                                   |
                           v                                   v
                          Node                                Node (B)
                        /      \                            /      \
                       /        \                          /        \
                Sibling (B)    Deleted (B)          Sibling (R)    Deleted (B)
                    /  \                                /  \
                   /    \                              /    \
                 null    null                        null    null
                -----------------------------------------------------------------------

                We propagate the 'double black' (i.e., Deleted (B)) upwards if 'Node' was BLACK before recoloring.
                But if 'Node' was RED, then the red-black tree is balanced after recoloring.
             */
            boolean fixed = false;
            if (pNode.color == NodeColor.RED) {
                fixed = true;
            }
            SetTreeNodeColor(pNode.left, NodeColor.RED);
            SetTreeNodeColor(pNode, NodeColor.BLACK);
            return fixed;
        } else if (hasRedRight(pNode.left)) {
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black left sibling + red right nephew:\n"
                        + "LR rotations and coloring, to fix the double black at the right child of", pNode.value.numVal());
            /*
                Case 2: black left sibling + red right nephew (Red2)

                ---------------------------------------------------------------------------------------------------------------
                          Initial                       After left rotation              After right rotation and  recoloring
                ---------------------------------------------------------------------------------------------------------------

                       (*pNodePtr)                        (*pNodePtr)                      (*pNodePtr)
                           |                                  |                                |
                           |                                  |                                |
                           v                                  v                                v
                      Node (rootColor)                    Node (rootColor)                   Red2 (rootColor)
                        /      \                           /      \                         /      \
                       /        \                         /        \                       /        \
                Sibling (B)    Deleted (B)             Red2       Deleted (B)        Sibling (B)    Node (B)
                    /  \                               /                                               \
                   /    \                             /                                                 \
                        Red2                   Sibling (B)                                              Deleted (B)
                ---------------------------------------------------------------------------------------------------------------
             */
            RBTreeLeftRotate(leftOf(pNodePtr.get()));
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "After left rotation", pNodePtr.get().left.value.numVal());

            RBTreeRightRotate(pNodePtr);

            SetTreeNodeColor(pNode, NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get(), rootColor);

        } else if (hasRedLeft(pNode.left)) {
            GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt,
                          "black left sibling + red left nephew:\n"
                        + "right rotation and coloring, to fix the double black at the right child of", pNode.value.numVal());
            /*
                Case 3: black left sibling + red left nephew (Red1), but no red right nephew (Red2)

                -----------------------------------------------------------------------
                          Initial                 After right rotation and recoloring
                -----------------------------------------------------------------------

                       (*pNodePtr)                         (*pNodePtr)
                           |                                   |
                           |                                   |
                           v                                   v
                         Node (rootColor)                  Sibling (rootColor)
                        /      \                            /      \
                       /        \                          /        \
                Sibling (B)    Deleted (B)            Red1 (B)    Node (B)
                    /  \                                              \
                   /    \                                              \
                Red1    null                                          Deleted (B)
                -----------------------------------------------------------------------
             */
            RBTreeRightRotate(pNodePtr);

            SetTreeNodeColor(pNodePtr.get().left, NodeColor.BLACK);
            SetTreeNodeColor(pNode, NodeColor.BLACK);
            SetTreeNodeColor(pNodePtr.get(), rootColor);

        }
        return true;
    }

    // The parameter pRoot is only used for generating the image of the binary search tree.
    // In this recursive function, pNodePtr.get() might point to a sub-tree in the BST.
    private static DoubleBlackState RecursiveRBTreeDelete(NodePtr pRoot, NodePtr pNodePtr,
                                                          long numVal, long[] pCnt, TraversalDirection direction) {
        assert pCnt != null;
        String graphName = "RBTree";
        String fileName = "images/RBTree2Delete";
        RBTreeNode pNode = pNodePtr.get();

        DoubleBlackState dbState = DoubleBlackState.NO_DOUBLE_BACK;

        if (pNode != null) {
            // It is on stack
            pNode.visited = true;

            if (numVal < pNode.value.numVal()) {
                dbState = RecursiveRBTreeDelete(pRoot, leftOf(pNode), numVal, pCnt, TraversalDirection.TURN_LEFT);
            } else if (numVal > pNode.value.numVal()) {
                dbState = RecursiveRBTreeDelete(pRoot, rightOf(pNode), numVal, pCnt, TraversalDirection.TURN_RIGHT);
            } else {
                if (pNode.left == null && pNode.right == null) {   //// case 00: no child
                    if (pNode.color == NodeColor.BLACK) {
                        if (direction == TraversalDirection.TURN_LEFT) {
                            dbState = DoubleBlackState.DOUBLE_BLACK_FROM_LEFT;
                        } else {
                            dbState = DoubleBlackState.DOUBLE_BLACK_FROM_RIGHT;
                        }
                    }
                    pNodePtr.set(null);
                    GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "After deleting", numVal);
                    return dbState;
                } else if (pNode.left == null && pNode.right != null) { // case 01: only right
                    RBTreeNode tmp = pNode.right;
                    assert pNode.color == NodeColor.BLACK && pNode.right.color == NodeColor.RED;
                    pNode.right.color = NodeColor.BLACK;
                    pNodePtr.set(tmp);
                    pNode = tmp;
                } else if (pNode.left != null && pNode.right == null) { // case 10: only left
                    // case 10
                    RBTreeNode tmp = pNode.left;
                    assert pNode.color == NodeColor.BLACK && pNode.left.color == NodeColor.RED;
                    pNode.left.color = NodeColor.BLACK;
                    pNodePtr.set(tmp);
                    pNode = tmp;
                } else { // case 11:  with two children
                    // Get pNode's in-order pPredecessor, which is right-most node in its left sub-tree.
                    RBTreeNode pPredecessor = BiTreeMaxValueNode(pNode.left);

                    // (Swapping is done for clearer debugging output)
                    // Swap the values of the node pointed to by pNode and its in-order predecessor
                    NodeValue val = pNode.value;
                    // Copy the predecessor's value (this copy is necessary)
                    pNode.value = pPredecessor.value;
                    pPredecessor.value = val;

                    GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "After swapping, recursively delete", pPredecessor.value.numVal());

                    // Now, numVal is in left sub-tree. Let us recursively delete it.
                    // Temporarily, the whole binary search tree is at an inconsistent state.
                    // It will become consistent when the deletion is really done.
                    dbState = RecursiveRBTreeDelete(pRoot, leftOf(pNode), pPredecessor.value.numVal(), pCnt, TraversalDirection.TURN_LEFT);
                }
            }
            assert pNode != null;
            // The deleted node has been replaced with a non-null node.
            // If no double black or already fixed in lower tree nodes, return NO_DOUBLE_BACK
            if (dbState == DoubleBlackState.NO_DOUBLE_BACK) {
                pNode.visited = false;
                return DoubleBlackState.NO_DOUBLE_BACK;
            }
            // Try to fix the double black propagated from downwards
            boolean fixed = false;
            if (dbState == DoubleBlackState.DOUBLE_BLACK_FROM_LEFT) { // from its left child
                /*
                          (*pNodePtr)
                              |
                              |
                              v
                             Node
                            /      \
                           /        \
                    Deleted (B)    Sibling (R or B)
                 */
                if (hasRedRight(pNode)) {
                    fixed = FixRedRightSiblingInDeletion(pRoot, pNodePtr, graphName, fileName, pCnt);
                } else if (hasBlackRight(pNode) && pNode.right != null) {
                    fixed = FixBlackRightSiblingInDeletion(pRoot, pNodePtr, graphName, fileName, pCnt);
                }
            } else if (dbState == DoubleBlackState.DOUBLE_BLACK_FROM_RIGHT) { // from its right child
                /*
                              (*pNodePtr)
                                  |
                                  |
                                  v
                                 Node
                                /      \
                               /        \
                    Sibling (R or B)    Deleted (B)
                 */
                if (hasRedLeft(pNode)) {
                    fixed = FixRedLeftSiblingInDeletion(pRoot, pNodePtr, graphName, fileName, pCnt);
                } else if (hasBlackLeft(pNode) && pNode.left != null) {
                    fixed = FixBlackLeftSiblingInDeletion(pRoot, pNodePtr, graphName, fileName, pCnt);
                }
            }
            // If fixed, reset the state to be NO_DOUBLE_BACK
            if (fixed) {
                dbState = DoubleBlackState.NO_DOUBLE_BACK;
            }
            // For algorithm visualization
            if (dbState != DoubleBlackState.NO_DOUBLE_BACK) {
                // double black's view point
                GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "Propagate the double black upwards to", pNode.value.numVal());
            } else {
                GEN_ONE_IMAGE(pRoot, graphName, fileName, pCnt, "After fixing the double black at the child of ", pNode.value.numVal());
            }
            // The violation cannot be fixed, propagate it upwards.
            if (!fixed) {
                if (direction == TraversalDirection.TURN_LEFT) {
                    dbState = DoubleBlackState.DOUBLE_BLACK_FROM_LEFT;
                } else {
                    dbState = DoubleBlackState.DOUBLE_BLACK_FROM_RIGHT;
                }
            }
            // It is not on stack
            pNode.visited = false;
        }
        return dbState;
    }

    public static void RBTreeDelete(NodePtr pRoot, NodePtr pNodePtr, long numVal, long[] pCnt) {
        RecursiveRBTreeDelete(pRoot, pNodePtr, numVal, pCnt, TraversalDirection.TURN_LEFT);
        RBTreeNode pNode = pNodePtr.get();
        if (pNode != null) {
            pNode.color = NodeColor.BLACK;
        }
    }

    //////////////////////////////////////////  IsRBTree() //////////////////////////////////////////////

    private static boolean CheckRBTree(RBTreeNode pNode) {
        if (pNode != null) {
            // Property 2: a node is either BLACK or RED
            if (pNode.color != NodeColor.BLACK && pNode.color != NodeColor.RED) {
                return false;
            }

            if (pNode.color == NodeColor.RED) {
                // Property 3: a red node shouldn't have any red child.
                if (hasRedLeft(pNode) || hasRedRight(pNode)) {
                    return false;
                }
            }

            // Property 4: The left and right subtrees have the same black height.
            if (RBTreeBlackHeight(pNode.left) != RBTreeBlackHeight(pNode.right)) {
                return false;
            }

            // Property 5: All null nodes are black.  See hasBlackLeft() and hasBlackRight()

            // Recursively check left and right subtrees
            if (!CheckRBTree(pNode.left)) {
                return false;
            }

            if (!CheckRBTree(pNode.right)) {
                return false;
            }
        }
        return true;
    }

    /*
        This function returns true when root is a legal RB tree.
        Otherwise, it returns false.
     */
    public static boolean IsRBTree(RBTreeNode root) {
        if (root != null) {
            // Property 1: the root is black.
            if (root.color != NodeColor.BLACK) {
                return false;
            }
            RBTreeResetBlackHeight(root);
            // Check other properties
            return CheckRBTree(root);
        } else {
            return true;
        }
    }
}
