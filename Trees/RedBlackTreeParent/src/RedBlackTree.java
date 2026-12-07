/*
    Red-Black Tree whose nodes have a parent field
    (Java port of RedBlackTree.h and RedBlackTree.c).
 */
public class RedBlackTree {

    public enum NodeColor {
        RED,
        BLACK,
    }

    // used to generate fake (but unique) "addresses" for the nodes in the dot files, since Java has no %p
    private static long nextNodeId = 0;

    public static final class RBTreeNode {
        public long k;
        public NodeColor color;
        public RBTreeNode left;
        public RBTreeNode right;
        public RBTreeNode parent;

        // Stand-in for the node's address (C prints it with "%p" in the dot files)
        public final long fakeAddr = 0x555555550000L + 0x30L * (++nextNodeId);
    }

    //////////////////////////////// RBTreeNode //////////////////////////////////////////////////////

    private static RBTreeNode CreateRBTreeNode(long k, NodeColor c) {
        RBTreeNode pNode = new RBTreeNode();
        pNode.k = k;
        pNode.color = c;
        pNode.parent = null;
        pNode.left = null;
        pNode.right = null;
        return pNode;
    }

    // In Java, the garbage collector reclaims the nodes (free() in C).
    private static void ReleaseRBTreeNode(RBTreeNode pNode) {
        if (pNode != null) {
            ReleaseRBTreeNode(pNode.left);
            ReleaseRBTreeNode(pNode.right);
            pNode.left = null;
            pNode.right = null;
            pNode.parent = null;
        }
    }

    private static boolean RBTreeNodeHasRedChild(RBTreeNode pNode) {
        return (pNode.left != null && pNode.left.color == NodeColor.RED)
            || (pNode.right != null && pNode.right.color == NodeColor.RED);
    }

    private static boolean RBTreeNodeIsOnLeft(RBTreeNode pNode) {
        assert pNode.parent != null;
        return pNode.parent.left == pNode;
    }

    // FIXME: if the node has a value, both the key-value pair should be swapped.
    private static void RBTreeNodeSwapKeys(RBTreeNode pNode1, RBTreeNode pNode2) {
        long tmp = pNode1.k;
        pNode1.k = pNode2.k;
        pNode2.k = tmp;
    }

    private static RBTreeNode RBTreeNodeGetSuccessor(RBTreeNode pNode) {
        RBTreeNode cur = pNode;
        while (cur.left != null) {
            cur = cur.left;
        }
        return cur;
    }

    private static RBTreeNode RBTreeNodeGetSibling(RBTreeNode pNode) {
        if (pNode.parent == null) {
            return null;
        }

        if (RBTreeNodeIsOnLeft(pNode)) {
            return pNode.parent.right;
        } else {
            return pNode.parent.left;
        }
    }

    private static RBTreeNode RBTreeNodeGetUncle(RBTreeNode pNode) {
        if (pNode.parent == null || pNode.parent.parent == null) {
            return null;
        }

        if (RBTreeNodeIsOnLeft(pNode.parent)) {
            return pNode.parent.parent.right;
        } else {
            return pNode.parent.parent.left;
        }
    }

    //////////////////////////////// RBTree  /////////////////////////////////////////////////////////

    // struct RBTree in C
    private RBTreeNode root;

    public static RBTreeNode RBTreeGetRoot(RedBlackTree pRBTree) {
        return pRBTree.root;
    }

    public static RedBlackTree CreateRBTree() {
        RedBlackTree pRBTree = new RedBlackTree();
        pRBTree.root = null;
        return pRBTree;
    }

    public static void ReleaseRBTree(RedBlackTree pRBTree) {
        if (pRBTree.root != null) {
            ReleaseRBTreeNode(pRBTree.root);
        }
        pRBTree.root = null;
    }

    private static long leftRotationCount = 0;

    private static long rightRotationCount = 0;

    public static long GetLeftRotationCount() {
        return leftRotationCount;
    }

    public static long GetRightRotationCount() {
        return rightRotationCount;
    }

    /*
        -----------------------------------------------------------------------
          Before rotation                After left rotation
        -----------------------------------------------------------------------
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
    private static void RBTreeLeftRotate(RedBlackTree pRBTree, RBTreeNode pNode) {
        RBTreeNode pNodeA = pNode;
        RBTreeNode pNodeC = pNodeA.right;
        RBTreeNode pNodeB = pNodeC.left;
        // pRBTree.root
        if (pNodeA == pRBTree.root) {
            pRBTree.root = pNodeC;
        }
        // pNodeC
        pNodeC.parent = pNodeA.parent;
        pNodeC.left = pNodeA;
        if (pNodeA.parent != null) {
            if (RBTreeNodeIsOnLeft(pNodeA)) {
                pNodeA.parent.left = pNodeC;
            } else {
                pNodeA.parent.right = pNodeC;
            }
        }
        // pNodeA
        pNodeA.parent = pNodeC;
        pNodeA.right = pNodeB;
        // pNodeB, if it is not null
        if (pNodeB != null) {
            pNodeB.parent = pNodeA;
        }
        leftRotationCount++;
    }

    /*
        ------------------------------------------------------------------------
          Before rotation                           After right rotation
        ------------------------------------------------------------------------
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
    private static void RBTreeRightRotate(RedBlackTree pRBTree, RBTreeNode pNode) {
        RBTreeNode pNodeC = pNode;
        RBTreeNode pNodeA = pNodeC.left;
        RBTreeNode pNodeB = pNodeA.right;
        // pRBTree.root
        if (pNodeC == pRBTree.root) {
            pRBTree.root = pNodeA;
        }
        // pNodeA
        pNodeA.parent = pNodeC.parent;
        if (pNodeC.parent != null) {
            if (RBTreeNodeIsOnLeft(pNodeC)) {
                pNodeC.parent.left = pNodeA;
            } else {
                pNodeC.parent.right = pNodeA;
            }
        }
        pNodeA.right = pNodeC;
        // pNodeC
        pNodeC.parent = pNodeA;
        pNodeC.left = pNodeB;
        // pNodeB
        if (pNodeB != null) {
            pNodeB.parent = pNodeC;
        }
        rightRotationCount++;
    }

    /*
        pNode is either the newly-inserted red node or a grandparent converted from black to red
        in fixing its grandchild's red-uncle red-red violation.
     */
    private static void RBTreeFixRedRed(RedBlackTree pRBTree, RBTreeNode pNode) {
        if (pNode == pRBTree.root) {
            pNode.color = NodeColor.BLACK;
            return;
        }

        RBTreeNode parent = pNode.parent;

        if (parent.color == NodeColor.RED) {
            RBTreeNode grandParent = pNode.parent.parent;
            RBTreeNode uncle = RBTreeNodeGetUncle(pNode);
            if (uncle != null && uncle.color == NodeColor.RED) { // red uncle
                parent.color = NodeColor.BLACK;
                uncle.color = NodeColor.BLACK;
                grandParent.color = NodeColor.RED;
                RBTreeFixRedRed(pRBTree, grandParent);
            } else { // black uncle (null is treated as black)
                if (RBTreeNodeIsOnLeft(parent)) {
                    if (RBTreeNodeIsOnLeft(pNode)) {
                        /*
                            Left-Left
                            ------------------------------------------------------------------------
                              Before fixing                 After fixing (one rotation + recoloring)
                            ------------------------------------------------------------------------
                                 grandParent (black)                         parent(black)
                                   /                                         /    \
                                parent (red)                       pNode (red)  grandParent(red)
                                /
                             pNode (red)
                            ------------------------------------------------------------------------
                         */
                        RBTreeRightRotate(pRBTree, grandParent);
                        parent.color = NodeColor.BLACK;
                        grandParent.color = NodeColor.RED;
                    } else {
                        /*
                            Left-Right
                            ------------------------------------------------------------------------
                              Before fixing                  After fixing (two rotations + recoloring)
                            ------------------------------------------------------------------------
                                 grandParent (black)                       pNode (black)
                                   /                                         /    \
                                parent (red)                       parent(red)    grandParent(red)
                                   \
                                   pNode (red)
                            ------------------------------------------------------------------------
                         */
                        RBTreeLeftRotate(pRBTree, parent);
                        RBTreeRightRotate(pRBTree, grandParent);
                        pNode.color = NodeColor.BLACK;
                        grandParent.color = NodeColor.RED;
                    }
                } else {
                    if (RBTreeNodeIsOnLeft(pNode)) {
                        /*
                            Right-Left
                            ------------------------------------------------------------------------
                              Before fixing                  After fixing (two rotations + recoloring)
                            ------------------------------------------------------------------------
                                 grandParent (black)                        pNode (black)
                                       \                                         /    \
                                     parent (red)                   grandParent(red)   parent(red)
                                      /
                                   pNode (red)
                            ------------------------------------------------------------------------
                         */
                        RBTreeRightRotate(pRBTree, parent);
                        RBTreeLeftRotate(pRBTree, grandParent);
                        pNode.color = NodeColor.BLACK;
                        grandParent.color = NodeColor.RED;
                    } else {
                        /*
                            Right-Right
                            ------------------------------------------------------------------------
                              Before fixing                 After fixing (one rotation + recoloring)
                            ------------------------------------------------------------------------
                                 grandParent (black)                         parent(black)
                                       \                                         /    \
                                      parent (red)                 grandParent(red)   pNode (red)
                                         \
                                        pNode (red)
                            ------------------------------------------------------------------------
                         */
                        RBTreeLeftRotate(pRBTree, grandParent);
                        parent.color = NodeColor.BLACK;
                        grandParent.color = NodeColor.RED;
                    }
                }
            }
        }
    }

    /*
        pNode points to a node marked as double black indicating where the imbalance occurs.
        It can either be the node to be deleted or its ancestor when the imbalance propagated
        from bottom to up.
     */
    private static void RBTreeFixDoubleBlack(RedBlackTree pRBTree, RBTreeNode pNode) {
        if (pNode == pRBTree.root) {
            return;
        }

        RBTreeNode sibling = RBTreeNodeGetSibling(pNode);
        RBTreeNode parent = pNode.parent;

        assert sibling != null;
        assert pNode.color == NodeColor.BLACK;
        if (sibling.color == NodeColor.RED) {
            /*
                Since pNode is black and sibling is red, we have the following constraints.

                1 sibling must have two black nephews (not NULL)
                2 parent is BLACK
             */
            assert parent.color == NodeColor.BLACK;
            assert sibling.left != null && sibling.left.color == NodeColor.BLACK;
            assert sibling.right != null && sibling.right.color == NodeColor.BLACK;
            if (RBTreeNodeIsOnLeft(sibling)) {
                /*
                    ------------------------------------------------------------------------
                      Before fixing                 After fixing (one rotation + recoloring)
                    ------------------------------------------------------------------------
                           parent (B)                              sibling (B)
                            /    \                                 /    \
                     sibling (R)  pNode (B)                           parent (R)
                           \                                             /    \
                        nephew (B)                                 nephew (B)   pNode (B)
                    ------------------------------------------------------------------------
                 */
                RBTreeRightRotate(pRBTree, parent);
            } else {
                /*
                    ------------------------------------------------------------------------
                      Before fixing                 After fixing (one rotation + recoloring)
                    ------------------------------------------------------------------------
                          parent (B)                                  sibling (B)
                           /    \                                     /
                     pNode (B)    sibling (R)                   parent (R)
                                 /                                 /  \
                              nephew (B)                   pNode (B)   nephew (B)
                    ------------------------------------------------------------------------
                 */
                RBTreeLeftRotate(pRBTree, parent);
            }
            parent.color = NodeColor.RED;
            sibling.color = NodeColor.BLACK;
            /*
                After left/right rotation,
                the red-sibling problem has been converted to the black-sibling and red-parent problem.
             */
            RBTreeFixDoubleBlack(pRBTree, pNode);
        } else {
            if (RBTreeNodeHasRedChild(sibling)) {
                // the imbalance of black height can be fixed locally
                RBTreeNode nephew = null;
                if (sibling.left != null && sibling.left.color == NodeColor.RED) {
                    nephew = sibling.left;
                    // one red nephew is on the sibling's left (one or two red nephews)
                    if (RBTreeNodeIsOnLeft(sibling)) {
                        /*
                            ------------------------------------------------------------------------
                              Before fixing                 After fixing (one rotation + recoloring)
                            ------------------------------------------------------------------------
                                       parent                            sibling
                                    /         \                        /         \
                              sibling (B)     pNode (B)          nephew (B)       parent (B)
                                  /                                                 \
                              nephew (R)                                          pNode(B)
                            ------------------------------------------------------------------------
                         */
                        RBTreeRightRotate(pRBTree, parent);
                        nephew.color = NodeColor.BLACK;
                        sibling.color = parent.color;
                        parent.color = NodeColor.BLACK;
                    } else {
                        /*
                            ------------------------------------------------------------------------
                              Before fixing                 After fixing (two rotation + recoloring)
                            ------------------------------------------------------------------------
                                       parent                            nephew
                                    /         \                        /         \
                              pNode (B)     sibling (B)           parent (B)     sibling (B)
                                            /                       /
                                         nephew (R)             pNode(B)
                            ------------------------------------------------------------------------
                         */
                        RBTreeRightRotate(pRBTree, sibling);
                        RBTreeLeftRotate(pRBTree, parent);
                        nephew.color = parent.color;
                        parent.color = NodeColor.BLACK;
                    }
                } else {
                    nephew = sibling.right;
                    // the only red nephew is on the sibling's right
                    if (RBTreeNodeIsOnLeft(sibling)) {
                        /*
                            ------------------------------------------------------------------------
                              Before fixing                 After fixing (two rotations + recoloring)
                            ------------------------------------------------------------------------
                                       parent                            nephew
                                    /         \                        /         \
                              sibling (B)    pNode (B)           sibling (B)     parent (B)
                                    \                                               \
                                    nephew (R)                                     pNode (B)
                            ------------------------------------------------------------------------
                         */
                        RBTreeLeftRotate(pRBTree, sibling);
                        RBTreeRightRotate(pRBTree, parent);
                        nephew.color = parent.color;
                        parent.color = NodeColor.BLACK;
                    } else {
                        /*
                            ------------------------------------------------------------------------
                              Before fixing                 After fixing (one rotation + recoloring)
                            ------------------------------------------------------------------------
                                       parent                            sibling
                                    /         \                        /         \
                              pNode (B)     sibling (B)           parent (B)     nephew (B)
                                                \                    /
                                              nephew (R)          pNode(B)
                            ------------------------------------------------------------------------
                         */
                        RBTreeLeftRotate(pRBTree, parent);
                        nephew.color = NodeColor.BLACK;
                        sibling.color = parent.color;
                        parent.color = NodeColor.BLACK;
                    }
                }
            } else { // no red nephew
                sibling.color = NodeColor.RED;
                if (parent.color == NodeColor.BLACK) {
                    RBTreeFixDoubleBlack(pRBTree, parent);
                } else {
                    // compensate the loss of black height in its children
                    parent.color = NodeColor.BLACK;
                }
            }
        }
    }

    /*
        pNode is the node to be deleted.
     */
    private static void RBTreeDeleteNode(RedBlackTree pRBTree, RBTreeNode pNode) {
        RBTreeNode pReplacement = null;
        RBTreeNode parent = pNode.parent;

        if (pNode.left == null && pNode.right == null) {  // pNode has no child
            if (pNode == pRBTree.root) {
                pRBTree.root = null;
            } else {
                if (pNode.color == NodeColor.BLACK) { // Need to fix doubl black when deleting a black node
                    RBTreeFixDoubleBlack(pRBTree, pNode);
                }
                // deattach from its parent
                if (RBTreeNodeIsOnLeft(pNode)) {
                    parent.left = null;
                } else {
                    parent.right = null;
                }
            }
            // free(pNode) in C
        } else if (pNode.left != null && pNode.right != null) { // pNode has two children
            /*
                pReplacment is pNode's in-order successor, the left-most node in pNode's right subtree.
                So, pReplacement has no more than one child.
                After swapping, a two-child problem is converted into one-child or zero-child problem.
             */
            pReplacement = RBTreeNodeGetSuccessor(pNode.right);
            RBTreeNodeSwapKeys(pReplacement, pNode);
            assert !(pReplacement.left != null && pReplacement.right != null);
            RBTreeDeleteNode(pRBTree, pReplacement);
        } else { // pNode has only one child.
            /*
                According to the red-black tree's properties, it means that

                1 pNode's color must be black.
                2 Its child's color must be RED when pNode has only one child.
                3 There are only two nodes in the subtree pointed to by pNode.
             */
            pReplacement = pNode.left != null ? pNode.left : pNode.right;
            assert pNode.color == NodeColor.BLACK;
            assert pReplacement.color == NodeColor.RED;

            if (pNode == pRBTree.root) {
                // After deletion, there will be only one node.
                pNode.k = pReplacement.k;
                pNode.left = null;
                pNode.right = null;
                // free(pReplacement) in C
            } else {
                /*
                    pNode is not root.
                    So its parent is not null.
                    Replace pNode with pReplacement
                 */
                if (RBTreeNodeIsOnLeft(pNode)) {
                    parent.left = pReplacement;
                } else {
                    parent.right = pReplacement;
                }
                // free(pNode) in C
                pReplacement.parent = parent;
                pReplacement.color = NodeColor.BLACK;
            }
        }
    }

    private static void RBTreeInorderTraverse(RedBlackTree pRBTree, RBTreeNode pNode) {
        if (pNode != null) {
            RBTreeInorderTraverse(pRBTree, pNode.left);
            System.out.printf("%d ", pNode.k);
            RBTreeInorderTraverse(pRBTree, pNode.right);
        }
    }

    /*
        If k is found
            return the node which contains k (e.g., see RBTreeDelete()).
        else
            return the last node while traversing (e.g., see RBTreeInsert()).
     */
    public static RBTreeNode RBTreeSearch(RedBlackTree pRBTree, long k) {
        RBTreeNode cur = pRBTree.root;
        while (cur != null) {
            if (k < cur.k) {
                if (cur.left != null) {
                    cur = cur.left;
                } else {
                    break;
                }
            } else if (k == cur.k) {
                break;
            } else {
                if (cur.right != null) {
                    cur = cur.right;
                } else {
                    break;
                }
            }
        }
        return cur;
    }

    public static void RBTreeInsert(RedBlackTree pRBTree, long k) {
        if (pRBTree.root == null) {
            pRBTree.root = CreateRBTreeNode(k, NodeColor.BLACK);
        } else {
            RBTreeNode pNode = RBTreeSearch(pRBTree, k);
            if (pNode.k == k) {
                return;
            }
            // create newNode and insert it into pNode
            RBTreeNode newNode = CreateRBTreeNode(k, NodeColor.RED);
            newNode.parent = pNode;
            if (k < pNode.k) {
                pNode.left = newNode;
            } else {
                pNode.right = newNode;
            }
            // Fix violations
            RBTreeFixRedRed(pRBTree, newNode);
        }
    }

    public static void RBTreeDelete(RedBlackTree pRBTree, long k) {
        if (pRBTree.root == null) {
            return;
        }

        RBTreeNode pNode = RBTreeSearch(pRBTree, k);

        if (pNode.k != k) {
            return;
        }
        RBTreeDeleteNode(pRBTree, pNode);
    }

    public static void RBTreePrintInOrder(RedBlackTree pRBTree) {
        RBTreeInorderTraverse(pRBTree, pRBTree.root);
        System.out.printf("\n");
    }

    ///////////////////////////////////////////// IsRBTree() //////////////////////////////////

    public static long RBTreeBlackHeight(RBTreeNode pNode) {
        if (pNode != null) {
            long leftLen = RBTreeBlackHeight(pNode.left);
            long rightLen = RBTreeBlackHeight(pNode.right);
            assert leftLen == rightLen;
            if (pNode.color == NodeColor.BLACK) {
                return 1 + leftLen;
            } else {
                return leftLen;
            }
        } else {
            return 0;
        }
    }

    private static boolean CheckRBTree(RBTreeNode pNode) {
        if (pNode != null) {
            // Property 2: a node is either BLACK or RED
            if (pNode.color != NodeColor.BLACK && pNode.color != NodeColor.RED) {
                return false;
            }

            if (pNode.color == NodeColor.RED) {
                // Property 3: a red node shouldn't have any red child.
                if (RBTreeNodeHasRedChild(pNode)) {
                    return false;
                }
            }

            // Property 4: The left and right subtrees have the same black height.
            if (RBTreeBlackHeight(pNode.left) != RBTreeBlackHeight(pNode.right)) {
                return false;
            }

            // Property 5: All null nodes are black.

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

        This function can be improved by using a table black_height[].
     */
    public static boolean IsRBTree(RedBlackTree pRBTree) {
        RBTreeNode root = pRBTree.root;
        if (root != null) {
            // Property 1: the root is black.
            if (root.color != NodeColor.BLACK) {
                return false;
            }
            // Check other properties
            return CheckRBTree(root);
        } else {
            return true;
        }
    }
}
