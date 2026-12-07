/*
    2-3-4 Tree:  a special case of a B-tree (Java port of BTree.h and BTree.c).

    It is only used to visualize a red-black tree as its equivalent 2-3-4 tree.
 */
public class BTree {

    // 2-3-4 Tree:  a special case of a B-tree
    public static final int NUM_OF_KEYS = 3;
    public static final int NUM_OF_CHILDREN = 4;

    public static final int BTREE_NODE_NAME_LEN = 1024;

    public static final class BTreeNode {
        // one slot more than NUM_OF_KEYS
        public final long[] keys = new long[NUM_OF_KEYS + 1];
        public final BTreeNode[] children = new BTreeNode[NUM_OF_CHILDREN];
        // the number of keys stored in this node
        public long nk;
        // whether this node is the leaf node
        public boolean leaf;
        //
        public boolean visited;
    }

    public static BTreeNode CreateBTree() {
        BTreeNode pNode = new BTreeNode();
        // keys are 0, children are null, nk is 0, leaf and visited are false (Java default values)
        return pNode;
    }

    // In Java, the garbage collector reclaims the nodes (free() in C).
    public static void ReleaseBTree(BTreeNode root) {
        if (root != null) {
            long nk = root.nk;
            for (int i = 0; i <= nk; i++) {
                ReleaseBTree(root.children[i]);
                root.children[i] = null;
            }
        }
    }

    private static void SetKeyAtIndex(BTreeNode pNode, long key, int i) {
        assert i >= 0 && i < NUM_OF_KEYS;
        pNode.keys[i] = key;
    }

    private static void SetChildAtIndex(BTreeNode pNode, BTreeNode child, int i) {
        assert i >= 0 && i < NUM_OF_CHILDREN;
        pNode.children[i] = child;
    }

    private static void SetNumberOfKeys(BTreeNode pNode, long nk) {
        pNode.nk = nk;
    }

    private static void SetLeafStatus(BTreeNode pNode, boolean leaf) {
        pNode.leaf = leaf;
    }

    public static long GetNumberOfChildren(BTreeNode root) {
        if (root != null) {
            long nc = root.nk + 1;
            // if (nc > NUM_OF_CHILDREN) {
            //     nc = NUM_OF_CHILDREN;
            // }
            return nc;
        } else {
            return 0;
        }
    }

    /*
        e.g., "10_20_30" for a node with three keys 10, 20 and 30.
     */
    public static String GetBTreeNodeName(BTreeNode root) {
        long nk = root.nk;
        StringBuilder buf = new StringBuilder();
        for (int i = 0; i < nk; i++) {
            if (i != nk - 1) {
                buf.append(root.keys[i]).append('_');
            } else {
                buf.append(root.keys[i]);
            }
        }
        return buf.toString();
    }

    public static BTreeNode RBTreeTo234Tree(RedBlackTree.RBTreeNode root) {
        if (root != null) {
            assert root.color == RedBlackTree.NodeColor.BLACK;
            BTreeNode pNode = CreateBTree();
            if (RedBlackTree.hasRedLeft(root) && RedBlackTree.hasRedRight(root)) {
                /*
                           root (Black)
                           /   \                         (red1,  root,  red2)
                          /     \                        /     |       |    \
                        red1    red2        ---->       /      |       |     \
                       / \      / \                    /       |       |      \
                      /   \    /   \                  r1L     r1R      r2L    r2R
                    r1L   r1R r2L   r2R
                 */
                BTreeNode red1Left = RBTreeTo234Tree(root.left.left);
                BTreeNode red1Right = RBTreeTo234Tree(root.left.right);
                BTreeNode red2Left = RBTreeTo234Tree(root.right.left);
                BTreeNode red2Right = RBTreeTo234Tree(root.right.right);
                //
                SetKeyAtIndex(pNode, root.left.value.numVal(), 0);
                SetKeyAtIndex(pNode, root.value.numVal(), 1);
                SetKeyAtIndex(pNode, root.right.value.numVal(), 2);

                SetNumberOfKeys(pNode, 3);

                SetChildAtIndex(pNode, red1Left, 0);
                SetChildAtIndex(pNode, red1Right, 1);
                SetChildAtIndex(pNode, red2Left, 2);
                SetChildAtIndex(pNode, red2Right, 3);

                SetLeafStatus(pNode, !(red1Left != null || red1Right != null || red2Left != null || red2Right != null));

            } else if (RedBlackTree.hasRedLeft(root)) {
                /*
                           root (Black)
                           /   \                           (red1, root)
                          /     \                          /     |     \
                        red1    black2       ---->        /      |      \
                        / \                              /       |       \
                       /   \                           r1L      r1R      black2
                     r1L   r1R
                 */
                BTreeNode red1Left = RBTreeTo234Tree(root.left.left);
                BTreeNode red1Right = RBTreeTo234Tree(root.left.right);
                BTreeNode black2 = RBTreeTo234Tree(root.right);

                SetKeyAtIndex(pNode, root.left.value.numVal(), 0);
                SetKeyAtIndex(pNode, root.value.numVal(), 1);

                SetNumberOfKeys(pNode, 2);

                SetChildAtIndex(pNode, red1Left, 0);
                SetChildAtIndex(pNode, red1Right, 1);
                SetChildAtIndex(pNode, black2, 2);

                SetLeafStatus(pNode, !(red1Left != null || red1Right != null || black2 != null));


            } else if (RedBlackTree.hasRedRight(root)) {
                /*
                           root (Black)
                           /   \                             (root, red2)
                          /     \                            /     |     \
                       black1    red2         ---->         /      |      \
                                 / \                       /       |       \
                                /   \                    black1    r2L      r2R
                              r2L   r2R
                 */
                BTreeNode black1 = RBTreeTo234Tree(root.left);
                BTreeNode red2Left = RBTreeTo234Tree(root.right.left);
                BTreeNode red2Right = RBTreeTo234Tree(root.right.right);

                SetKeyAtIndex(pNode, root.value.numVal(), 0);
                SetKeyAtIndex(pNode, root.right.value.numVal(), 1);

                SetNumberOfKeys(pNode, 2);

                SetChildAtIndex(pNode, black1, 0);
                SetChildAtIndex(pNode, red2Left, 1);
                SetChildAtIndex(pNode, red2Right, 2);

                SetLeafStatus(pNode, !(black1 != null || red2Left != null || red2Right != null));

            } else {
                /*
                           root (Black)                    (root)
                           /   \             ---->         /    \
                          /     \                         /      \
                       black1    black2                 black1    black2
                 */
                BTreeNode black1 = RBTreeTo234Tree(root.left);
                BTreeNode black2 = RBTreeTo234Tree(root.right);

                SetKeyAtIndex(pNode, root.value.numVal(), 0);

                SetNumberOfKeys(pNode, 1);

                SetChildAtIndex(pNode, black1, 0);
                SetChildAtIndex(pNode, black2, 1);

                SetLeafStatus(pNode, !(black1 != null || black2 != null));
            }
            return pNode;

        } else {
            return null;
        }
    }
}
