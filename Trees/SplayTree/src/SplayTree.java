/*
    Splay Tree (Java port of SplayTree.h and SplayTree.c).

    In C, many functions take 'SplayTreeNodePtr *pNodePtr' (a pointer to the link which points to a node),
    so that a rotation can update the parent's left/right field (or the root variable) in place.
    In Java, we model such a link with the interface NodePtr:

        C                          Java
        ----------------------     --------------------------------
        *pNodePtr                  pNodePtr.get()
        *pNodePtr = x;             pNodePtr.set(x);
        &root->left                leftOf(root)
        &root->right               rightOf(root)
        &root                      a RootPtr object holding the root
 */
public class SplayTree {

    // used to generate fake (but unique) "addresses" for the nodes in the dot files, since Java has no %p
    private static long nextNodeId = 0;

    public static final class SplayTreeNode {
        public long k;
        public SplayTreeNode left;
        public SplayTreeNode right;
        // for speeding up calculation of tree height during testing
        public long height;

        // Stand-in for the node's address (C prints it with "%p" in the dot files)
        public final long fakeAddr = 0x555555550000L + 0x20L * (++nextNodeId);
    }

    // A pointer to a link (SplayTreeNodePtr * in C)
    public interface NodePtr {
        SplayTreeNode get();
        void set(SplayTreeNode node);
    }

    // &root in C
    public static final class RootPtr implements NodePtr {
        private SplayTreeNode root;
        public SplayTreeNode get() { return root; }
        public void set(SplayTreeNode node) { root = node; }
    }

    // &pNode->left in C
    public static NodePtr leftOf(SplayTreeNode pNode) {
        return new NodePtr() {
            public SplayTreeNode get() { return pNode.left; }
            public void set(SplayTreeNode node) { pNode.left = node; }
        };
    }

    // &pNode->right in C
    public static NodePtr rightOf(SplayTreeNode pNode) {
        return new NodePtr() {
            public SplayTreeNode get() { return pNode.right; }
            public void set(SplayTreeNode node) { pNode.right = node; }
        };
    }

    private static final long ILLEGAL_TREE_HEIGHT = -1;

    /////////////////////////////// SplayTree ///////////////////////////////////////////
    private enum SPLAY_TREE_OPERATION {
        SPLAY_TREE_SEARCH,
        SPLAY_TREE_INSERT,
        SPLAY_TREE_DELETE,
    }

    private static SplayTreeNode CreateSplayTreeNode(long k) {
        SplayTreeNode pNode = new SplayTreeNode();
        pNode.k = k;
        pNode.left = null;
        pNode.right = null;
        pNode.height = ILLEGAL_TREE_HEIGHT;
        return pNode;
    }

    // In Java, the garbage collector reclaims the node (free() in C).
    private static void FreeOneNode(SplayTreeNode pNode) {
        pNode.left = null;
        pNode.right = null;
    }

    public static SplayTreeNode CreateSplayTree() {
        return null;
    }

    public static void ReleaseSplayTree(SplayTreeNode pNode) {
        if (pNode != null) {
            ReleaseSplayTree(pNode.left);
            ReleaseSplayTree(pNode.right);
            FreeOneNode(pNode);
        }
    }

    private static void UpdateHeight(SplayTreeNode pNode) {
        if (pNode != null) {
            long max = 0;
            if (pNode.left != null && pNode.left.height > max) {
                max = pNode.left.height;
            }
            if (pNode.right != null && pNode.right.height > max) {
                max = pNode.right.height;
            }
            pNode.height = max + 1;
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
    public static void SplayTreeRightRotate(NodePtr pNodePtr) {
        SplayTreeNode pNodeC = pNodePtr.get();
        SplayTreeNode pNodeA = pNodeC.left;
        SplayTreeNode pNodeB = pNodeA.right;

        pNodeA.right = pNodeC;
        pNodeC.left = pNodeB;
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
    public static void SplayTreeLeftRotate(NodePtr pNodePtr) {
        SplayTreeNode pNodeA = pNodePtr.get();
        SplayTreeNode pNodeC = pNodeA.right;
        SplayTreeNode pNodeB = pNodeC.left;

        pNodeC.left = pNodeA;
        pNodeA.right = pNodeB;
        UpdateHeight(pNodeA);
        UpdateHeight(pNodeC);
        // Let *pNodePtr point to NodeC
        pNodePtr.set(pNodeC);
    }

    /*
        Splay() acts like a standard BST search(),
        but performs insertions, deletions, and rotations during stack unwinding in recursion.
     */
    private static void Splay(NodePtr pNodePtr, long k, SPLAY_TREE_OPERATION operation) {
        if (pNodePtr.get() == null) {
            if (operation == SPLAY_TREE_OPERATION.SPLAY_TREE_INSERT) {
                pNodePtr.set(CreateSplayTreeNode(k));
            }
            return;
        }
        SplayTreeNode root = pNodePtr.get();
        //
        if (root.k == k) {
            // Found one
            if (operation == SPLAY_TREE_OPERATION.SPLAY_TREE_DELETE) {
                if (root.left == null) { // case 00 and case 01
                    pNodePtr.set(root.right);
                } else { // case 10 and case 11
                    /*
                        k is larger than any key in the subtree pointed to by root.left.
                        So after Splay(leftOf(root), k), the updated subtree root.left
                        will have no right child tree.
                        Then we can delete the node and merge its two subtrees.
                    */
                    Splay(leftOf(root), k, SPLAY_TREE_OPERATION.SPLAY_TREE_DELETE);
                    root.left.right = root.right;
                    pNodePtr.set(root.left);
                }
                FreeOneNode(root);
            }
        } else if ((root.k) > k) {
            if (root.left == null) {
                if (operation == SPLAY_TREE_OPERATION.SPLAY_TREE_INSERT) {
                    root.left = CreateSplayTreeNode(k);
                } else {
                    return;
                }
            }
            Splay(leftOf(root), k, operation);
            // when action == SPLAY_TREE_DELETE, root.left might be null after Splay()
            if (root.left != null) {
                SplayTreeRightRotate(pNodePtr);
            }
        } else {
            if (root.right == null) {
                if (operation == SPLAY_TREE_OPERATION.SPLAY_TREE_INSERT) {
                    root.right = CreateSplayTreeNode(k);
                } else {
                    return;
                }
            }
            Splay(rightOf(root), k, operation);
            // when action == SPLAY_TREE_DELETE, root.right might be null after Splay()
            if (root.right != null) {
                SplayTreeLeftRotate(pNodePtr);
            }
        }
    }

    public static void SplayTreeInsert(NodePtr pNodePtr, long k) {
        Splay(pNodePtr, k, SPLAY_TREE_OPERATION.SPLAY_TREE_INSERT);
    }

    public static boolean SplayTreeSearch(NodePtr pNodePtr, long k) {
        Splay(pNodePtr, k, SPLAY_TREE_OPERATION.SPLAY_TREE_SEARCH);
        SplayTreeNode root = pNodePtr.get();
        if (root != null && (root.k == k)) {
            return true;
        } else {
            return false;
        }
    }

    public static void SplayTreeDelete(NodePtr pNodePtr, long k) {
        Splay(pNodePtr, k, SPLAY_TREE_OPERATION.SPLAY_TREE_DELETE);
    }

    public static void SplayTreePrintInOrder(SplayTreeNode root) {
        if (root != null) {
            SplayTreePrintInOrder(root.left);
            System.out.printf("%d ", root.k);
            SplayTreePrintInOrder(root.right);
        }
    }

    public static long SplayTreeGetHeight(SplayTreeNode root) {
        if (root == null) {
            return 0;
        } else {
            if (root.height != ILLEGAL_TREE_HEIGHT) {
                return root.height;
            }
            long leftDepth = SplayTreeGetHeight(root.left);
            long rightDepth = SplayTreeGetHeight(root.right);
            long max = leftDepth > rightDepth ? leftDepth : rightDepth;
            root.height = max + 1;
            return max + 1;
        }
    }
}
