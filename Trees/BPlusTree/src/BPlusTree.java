/*
    Java port of BPlusTree.h / BPlusTree.c

    Notes on the port:
      - BPlusTreeKeyTy and BPlusTreeValueTy are 'long' (as in C).
      - In C, pChildren[] is (in effect) a union: an internal node stores child pointers,
        while a leaf node stores values (data pointers) cast to (struct BPlusTreeNode *).
        In Java, pChildren is an Object[] holding either BPlusTreeNode references or Long values;
        AsNode() / AsValue() play the role of the C casts (a null slot reads as value 0, like NULL).
      - Indexes and counters (md, nk, i, ...) are 'int' since Java arrays are indexed by int.
 */
public class BPlusTree {

    /*
        For non-root BPlusTree nodes, the range of the number of keys

            [MIN_NUM_OF_KEYS, MAX_NUM_OF_KEYS]
     */
    static int MIN_NUM_OF_KEYS(int md) {
        return md - 1;
    }

    static int MAX_NUM_OF_KEYS(int md) {
        return 2 * md - 1;
    }

    // md-way tree, except the root
    static int MIN_NUM_OF_CHILDREN(int md) {
        return md;
    }

    static int MAX_NUM_OF_CHILDREN(int md) {
        return 2 * md;
    }

    public static final long UNUSED_SLOT_KEY_VALUE = -1;

    // C: //#define   ENABLE_OUT_OF_ORDER_TEST
    public static final boolean ENABLE_OUT_OF_ORDER_TEST = false;

    // C: #define ENABLE_TEST_OUTPUT
    public static final boolean ENABLE_TEST_OUTPUT = true;

    // C: #define USE_KEY_VALUE_GAP_FOR_TESTING
    public static final boolean USE_KEY_VALUE_GAP_FOR_TESTING = true;

    public static final long KEY_VALUE_GAP_FOR_TESTING = 9;

    // fake heap addresses for nodes (stand-in for C's malloc() results, used as IDs in dot files)
    private static long fakeHeapTop = 0x5555555596b0L;

    public static class BPlusTreeNode {
        // keys points to an array of (BPlusTreeKeyTy)
        public long[] keys;
        /*
            union {
                struct BPlusTreeNode **pChildren;
                BPlusTreeKeyTy *values;
            }

            (1) For internal nodes,
                'pChildren' holds BPlusTreeNode references.
                It acts as 'pChildren' in BPlusTree.

            (2) For leaf nodes,
                'pChildren' holds DataPointers (Long values).
         */
        public Object[] pChildren;

        /*
            md:  minimum degree.

                 at least md-way tree

            For non-root nodes, md is the minimum number of children of a BPlusTree node.
         */
        public int md;
        /*
            The number of keys stored in this node.

            md - 1 <= nk <= 2 * md - 1
         */
        public int nk;
        // whether this node is the leaf node
        public boolean isLeaf;
        // whether the node has been visited
        public boolean visited;
        //
        public BPlusTreeNode next;

        // C's node address (%p), faked
        public final long addr;

        BPlusTreeNode() {
            addr = fakeHeapTop;
            fakeHeapTop += 0x40;
        }
    }

    /*
        The root node of a BPlusTree is treated differently from other nodes.
     */
    public BPlusTreeNode root;
    /*
        For non-root nodes, minDegree is the minimum number of children of a BPlusTree node
     */
    public int minDegree;

    // (struct BPlusTreeNode *) pChildren[i]
    static BPlusTreeNode AsNode(Object slot) {
        return (BPlusTreeNode) slot;
    }

    // (BPlusTreeValueTy) pChildren[i]
    static long AsValue(Object slot) {
        return slot == null ? 0 : (Long) slot;
    }

    private static long imgCount = 0;

    ///////////////////////////// BPlusTreeNode ///////////////////////////////////////////////////////////////////////
    private static long GetValue(BPlusTreeNode pNode, int i) {
        if (pNode.isLeaf) {
            return AsValue(pNode.pChildren[i]);
        } else {
            BPlusTreeNode cur = AsNode(pNode.pChildren[i]);
            while (!cur.isLeaf) {
                cur = AsNode(cur.pChildren[cur.nk]);
            }
            return AsValue(cur.pChildren[cur.nk]);
        }
    }

    /*
        A leaf node contains an extra slot to store a key-value pair from one of its ancestor nodes.
        Update the extra slot with (pNode.keys[i], val).
     */
    private static void UpdateExtraSlotInLeaf(BPlusTreeNode pNode, int i, long val) {
        if (!pNode.isLeaf) {
            BPlusTreeNode cur = AsNode(pNode.pChildren[i]);
            while (!cur.isLeaf) {
                cur = AsNode(cur.pChildren[cur.nk]);
            }
            cur.keys[cur.nk] = pNode.keys[i];
            cur.pChildren[cur.nk] = val;
        }
    }

    private static BPlusTreeNode CreateBPlusTreeNode(int minDegree, boolean isLeaf) {
        BPlusTreeNode pNode = new BPlusTreeNode();

        pNode.md = minDegree;
        pNode.nk = 0;

        // FIXME: B+ Tree
        // one more key
        pNode.keys = new long[MAX_NUM_OF_KEYS(minDegree) + 1];

        pNode.pChildren = new Object[MAX_NUM_OF_CHILDREN(minDegree)];

        pNode.isLeaf = isLeaf;
        pNode.visited = false;

        return pNode;
    }

    // C frees pChildren[], keys[] and the node; Java's garbage collector does it.
    private static void FreeOneNode(BPlusTreeNode pNode) {
        pNode.pChildren = null;
        pNode.keys = null;
    }

    private static void ReleaseBPlusTreeNode(BPlusTreeNode pNode) {
        if (pNode != null) {
            for (int i = 0; i <= pNode.nk; i++) {
                if (!pNode.isLeaf) {
                    ReleaseBPlusTreeNode(AsNode(pNode.pChildren[i]));
                }
            }
            FreeOneNode(pNode);
        }
    }

    /*
    // Linear search (disabled with "#if 0" in C)
    //
    //   This function returns 0 if k is not found.
    //   It returns 1 if k exists.
    private static boolean BPlusTreeNodeFindKeyInCurNode(BPlusTreeNode pNode, long k, int[] pIndex) {
        int i = 0;
        while (i < pNode.nk && pNode.keys[i] < k) {
            i++;
        }
        pIndex[0] = i;
        if (i >= pNode.nk || pNode.keys[i] > k) { // not found
            return false;
        } else {
            return true;
        }
    }
    */

    /*
        Binary search.

        The array elements pNode.keys[0 .. pNode.nk - 1] are in ascending order.

        This function returns true when @k is found,
        pIndex[0] is the index of the found element.
        If there are more than one @k in pNode.keys[], it returns the leftmost one.

        Otherwise it returns false, with pIndex[0] being either pNode.nk or the index of
        the first element in pNode.keys[] which is larger than @k.

        (C's "long *pIndex" output parameter is emulated by a one-element array.)
     */
    private static boolean BPlusTreeNodeFindKeyInCurNode(BPlusTreeNode pNode, long k, int[] pIndex) {
        //[left, right)
        int left = 0;
        int right = pNode.nk;
        while (left < right) {
            int mid = left + (right - left) / 2;
            if (pNode.keys[mid] < k) {
                left = mid + 1;
            } else {
                right = mid;
            }
        }
        pIndex[0] = right;
        return right < pNode.nk && pNode.keys[right] == k;
    }

    private static void PrintKV(long k, long v) {
        if (ENABLE_TEST_OUTPUT) {
            System.out.printf("%9d  %9d \n", k, v);
        }
        if (USE_KEY_VALUE_GAP_FOR_TESTING) {
            assert v == k + KEY_VALUE_GAP_FOR_TESTING;
        }
    }

    private static boolean BPlusTreeNodeIsFull(BPlusTreeNode pNode) {
        assert pNode != null;
        return pNode.nk == 2 * pNode.md - 1;
    }

    private static void BPlusTreeNodeTraverse(BPlusTreeNode pNode) {
        if (pNode != null) {
            int i;
            for (i = 0; i < pNode.nk; i++) {
                if (!pNode.isLeaf) {
                    BPlusTreeNodeTraverse(AsNode(pNode.pChildren[i]));
                }
                long k = pNode.keys[i];
                long v = GetValue(pNode, i);
                PrintKV(k, v);
            }
            // right-most child
            if (!pNode.isLeaf) {
                BPlusTreeNodeTraverse(AsNode(pNode.pChildren[i]));
            }
        }
    }

    // C's "BPlusTreeValueTy *pVal" output parameter is emulated by a one-element array (or null)
    private static BPlusTreeNode BPlusTreeNodeSearch(BPlusTreeNode pNode, long k, long[] pVal) {
        if (pNode == null) {
            return null;
        } else {
            int[] i = {0};
            if (BPlusTreeNodeFindKeyInCurNode(pNode, k, i)) {
                if (pVal != null) {
                    pVal[0] = GetValue(pNode, i[0]);
                }
                return pNode;
            } else {
                // not found:  recursively search the child
                if (!pNode.isLeaf) {
                    return BPlusTreeNodeSearch(AsNode(pNode.pChildren[i[0]]), k, pVal);
                } else {
                    return null;
                }
            }
        }
    }

    /////////////////////////////////////// Insert() //////////////////////////////////////////////////

    /*
        Split the keys in a full child node pChild into three parts.
        (1) the first (md - 1) keys are kept in the child
        (2) the middle key is moved to its parent
        (3) create a right sibling for saving the last (md - 1) keys.
     */
    private static void BPlusTreeNodeSplitFullChild(BPlusTree pBPlusTree, BPlusTreeNode pParent, int i, BPlusTreeNode pChild) {
        int md = pChild.md;
        assert pChild.nk == (2 * md - 1);
        BPlusTreeNode pSibling = CreateBPlusTreeNode(md, pChild.isLeaf);
        // set the number of keys in pSibling to be (md - 1)
        pSibling.nk = md - 1;

        // Copy md slots from pChild to pSibling.
        for (int j = 0; j <= pSibling.nk; j++) {
            pSibling.keys[j] = pChild.keys[j + md];
            pSibling.pChildren[j] = pChild.pChildren[j + md];
        }

        // create space for pSibling in pParent.pChildren[]
        for (int j = pParent.nk; j >= i + 1; j--) {
            pParent.pChildren[j + 1] = pParent.pChildren[j];
        }
        // insert pSibling at index (i+1)
        pParent.pChildren[i + 1] = pSibling;

        // create space for pChild.keys[md - 1] in pParent.keys[]
        for (int j = pParent.nk - 1; j >= i; j--) {
            pParent.keys[j + 1] = pParent.keys[j];
        }
        // insert pChild.keys[md-1] at index i
        pParent.keys[i] = pChild.keys[md - 1];

        // one more key in the parent node
        pParent.nk += 1;
        // only (md - 1) left in the child node
        pChild.nk = md - 1;

        // If it is leaf, update the linked list of leaf nodes.
        if (pChild.isLeaf) {
            pSibling.next = pChild.next;
            pChild.next = pSibling;
        }
        if (ENABLE_TEST_OUTPUT) {
            BPlusTree2Dot.BPlusTreeGenOneImage(pBPlusTree, "BPlusTree", "images/BPlusTree", imgCount);
            imgCount++;
        }
    }

    static void BPlusTreeNodeInsertNonFull(BPlusTree pBPlusTree, BPlusTreeNode pNode, long k, long v) {
        assert pNode != null;

        int[] pi = {0};
        if (BPlusTreeNodeFindKeyInCurNode(pNode, k, pi)) {
            return;
        }
        int i = pi[0];
        assert i >= pNode.nk || pNode.keys[i] > k;
        if (pNode.isLeaf) {
            // create space when needed
            for (int j = pNode.nk; j >= i; j--) {
                pNode.keys[j + 1] = pNode.keys[j];
                pNode.pChildren[j + 1] = pNode.pChildren[j];
            }
            pNode.keys[i] = k;
            pNode.pChildren[i] = v;
            pNode.nk++;
        } else {
            if (BPlusTreeNodeIsFull(AsNode(pNode.pChildren[i]))) {
                BPlusTreeNodeSplitFullChild(pBPlusTree, pNode, i, AsNode(pNode.pChildren[i]));
                /*
                    After split, pNode.keys[i] has been changed.
                 */
                if (pNode.keys[i] == k) {
                    return;
                }
                // See which child to follow.
                if (pNode.keys[i] < k) {
                    i++;
                }
            }
            BPlusTreeNodeInsertNonFull(pBPlusTree, AsNode(pNode.pChildren[i]), k, v);
        }
    }

    ////////////////////// delete() ///////////////////////////////////////////////////////////////////////

    /*
        Delete pNode.keys[i] in a leaf node.

        (1) If it has a parent node, to make sure there are more than (md - 1) keys left,

            BPlusTreeNodeFill() is called when necessary while traversing a B+ tree from the root to the leaf.

        (2) If it is the root node,
            no constraint on the number of keys in the root node.

     */
    static void BPlusTreeNodeDeleteFromLeafNode(BPlusTreeNode pNode, int i) {
        assert pNode.isLeaf;
        // FIXME: B+ Tree
        for (int j = i + 1; j <= pNode.nk; j++) {
            pNode.keys[j - 1] = pNode.keys[j];
            pNode.pChildren[j - 1] = pNode.pChildren[j];
        }
        pNode.nk--;
    }

    /*
        Delete pNode.keys[i] when pNode is not a leaf.

        (1) Replace pNode.keys[i] with its predecessor in traversal if pNode.pChildren[i] has at least md keys.

        (2) Replace pNode.keys[i] with its successor in traversal if pNode.pChildren[i+1] has at least md keys.

        (3) If both (1) and (2) fail, merge pNode.pChildren[i] and pNode.pChildren[i + 1].
            Then recursively delete the key from pNode.pChildren[i].
     */
    static void BPlusTreeNodeDeleteFromNonLeafNode(BPlusTreeNode pNode, int i) {
        assert !pNode.isLeaf;

        long k = pNode.keys[i];
        int md = pNode.md;

        if (AsNode(pNode.pChildren[i]).nk >= md) {
            BPlusTreeNode predNode = BPlusTreeNodeGetPredecessor(pNode, i);
            long predKey = predNode.keys[predNode.nk - 1];
            pNode.keys[i] = predKey;
            UpdateExtraSlotInLeaf(pNode, i, AsValue(predNode.pChildren[predNode.nk - 1]));
            BPlusTreeNodeDelete(AsNode(pNode.pChildren[i]), predKey);
        } else if (AsNode(pNode.pChildren[i + 1]).nk >= md) {
            BPlusTreeNode succNode = BPlusTreeNodeGetSuccessor(pNode, i);
            long succKey = succNode.keys[0];
            pNode.keys[i] = succKey;
            UpdateExtraSlotInLeaf(pNode, i, AsValue(succNode.pChildren[0]));
            BPlusTreeNodeDelete(AsNode(pNode.pChildren[i + 1]), succKey);
        } else {
            // Merge pNode.pChildren[i], pNode.keys[i], and pNode.pChildren[i+1]
            BPlusTreeNodeMerge(pNode, i);
            // the key k is now in pNode.pChildren[i]
            BPlusTreeNodeDelete(AsNode(pNode.pChildren[i]), k);
        }
    }

    private static void BPlusTreeNodeDelete(BPlusTreeNode pNode, long k) {
        int[] pi = {0};
        if (BPlusTreeNodeFindKeyInCurNode(pNode, k, pi)) {
            int i = pi[0];
            // k is at pNode.keys[i]
            if (pNode.isLeaf) {
                BPlusTreeNodeDeleteFromLeafNode(pNode, i);
            } else {
                BPlusTreeNodeDeleteFromNonLeafNode(pNode, i);
            }
        } else {
            int i = pi[0];
            // k is not in the current node pNode.keys[]
            if (pNode.isLeaf) {
                return;
            }
            //
            int md = pNode.md;
            boolean last = (i == pNode.nk);
            //
            if (AsNode(pNode.pChildren[i]).nk < md) {
                BPlusTreeNodeFill(pNode, i);
            }
            // After BPlusTreeNodeFill(), pNode.nk (the number of keys in pNode) might change.
            // When merging two children, one key node in the parent node is also pulled down.
            if (last && i > pNode.nk) {
                BPlusTreeNodeDelete(AsNode(pNode.pChildren[i - 1]), k);
            } else {
                BPlusTreeNodeDelete(AsNode(pNode.pChildren[i]), k);
            }
        }
    }

    /*
        Return the predecessor of pNode.keys[i] in a BPlusTree
     */
    private static BPlusTreeNode BPlusTreeNodeGetPredecessor(BPlusTreeNode pNode, int i) {
        BPlusTreeNode curNode = AsNode(pNode.pChildren[i]);
        while (!curNode.isLeaf) {
            // move to the right-most child
            curNode = AsNode(curNode.pChildren[curNode.nk]);
        }
        return curNode;
    }

    /*
        Return the successor of pNode.keys[i] in a BPlusTree
     */
    private static BPlusTreeNode BPlusTreeNodeGetSuccessor(BPlusTreeNode pNode, int i) {
        BPlusTreeNode curNode = AsNode(pNode.pChildren[i + 1]);
        while (!curNode.isLeaf) {
            // move to the left-most child
            curNode = AsNode(curNode.pChildren[0]);
        }
        return curNode;
    }

    /*
        Borrow one key from pNode.children[index - 1] to pNode.children[index].

        pNode:
                            keys[index - 1]              keys[index]
            pChildren[index-1]             pChildren[index]
              (pSibling)                     (pChild)
     */
    private static void BPlusTreeNodeBorrowFromPrevious(BPlusTreeNode pNode, int index) {
        BPlusTreeNode pChild = AsNode(pNode.pChildren[index]);
        BPlusTreeNode pSibling = AsNode(pNode.pChildren[index - 1]);
        assert pChild.isLeaf == pSibling.isLeaf;

        // Shift all elements one position to the right
        for (int i = pChild.nk; i >= 0; i--) {
            pChild.keys[i + 1] = pChild.keys[i];
            pChild.pChildren[i + 1] = pChild.pChildren[i];
        }
        // insert pNode.keys[index - 1] in pChild.keys[0]
        pChild.keys[0] = pNode.keys[index - 1];
        // insert pSibling.pChildren[pSibling.nk] in pChild.pChildren[0]
        pChild.pChildren[0] = pSibling.pChildren[pSibling.nk];

        // move pSibling.keys[pSibling.nk - 1] to pNode.keys[index - 1]
        pNode.keys[index - 1] = pSibling.keys[pSibling.nk - 1];
        //

        pChild.nk += 1;
        pSibling.nk -= 1;
    }

    /*
        Borrow one key from pNode.children[index + 1] to pNode.children[index].

        pNode:
                            keys[index]              keys[index + 1]
            pChildren[index]             pChildren[index + 1]
              (pChild)                     (pSibling)
     */
    private static void BPlusTreeNodeBorrowFromNext(BPlusTreeNode pNode, int index) {
        BPlusTreeNode pChild = AsNode(pNode.pChildren[index]);
        BPlusTreeNode pSibling = AsNode(pNode.pChildren[index + 1]);
        // they are both internal or both leaf nodes
        assert pChild.isLeaf == pSibling.isLeaf;

        // insert pNode.keys[index] the end of pChild.keys[]
        pChild.keys[pChild.nk] = pNode.keys[index];

        // move pSibling.keys[0] to pNode.keys[index]
        pNode.keys[index] = pSibling.keys[0];

        /*
            If pChild is leaf,
                save its ancestor's key and value.

            If it is internal, only pSibling.pChildren[0] needs to be saved,
                but the copy of  pSibling.keys[0] is redundant.
         */
        pChild.keys[pChild.nk + 1] = pSibling.keys[0];
        pChild.pChildren[pChild.nk + 1] = pSibling.pChildren[0];

        // remove slot 0 in its sibling
        for (int i = 1; i <= pSibling.nk; i++) {
            pSibling.pChildren[i - 1] = pSibling.pChildren[i];
            pSibling.keys[i - 1] = pSibling.keys[i];
        }

        pChild.nk += 1;
        pSibling.nk -= 1;
    }

    /*
        Merge pNode.pChildren[index], pNode.keys[i], and  pNode.pChildren[index + 1]
        into pNode.pChildren[index].

        pNode:
                            keys[index]              keys[index + 1]
            pChildren[index]             pChildren[index + 1]
              (pChild)                     (pSibling)
     */
    private static void BPlusTreeNodeMerge(BPlusTreeNode pNode, int index) {
        BPlusTreeNode pChild = AsNode(pNode.pChildren[index]);
        BPlusTreeNode pSibling = AsNode(pNode.pChildren[index + 1]);
        int md = pChild.md;
        assert pChild.isLeaf == pSibling.isLeaf;
        assert pChild.nk == md - 1;

        // Insert pNode.keys[index] at the end of pChild.keys[]
        pChild.keys[md - 1] = pNode.keys[index];
        // Add pSibling.keys[] at the end of pChild.keys[]
        for (int i = 0; i <= pSibling.nk; i++) {
            pChild.keys[i + md] = pSibling.keys[i];
            pChild.pChildren[i + md] = pSibling.pChildren[i];
        }

        // delete pNode.keys[index]
        for (int i = index + 1; i <= pNode.nk; i++) {
            pNode.keys[i - 1] = pNode.keys[i];
        }
        // delete pNode.pChildren[index + 1]
        for (int i = index + 2; i <= pNode.nk; i++) {
            pNode.pChildren[i - 1] = pNode.pChildren[i];
        }
        // all the keys from pSibling + one key from pNode
        pChild.nk += pSibling.nk + 1;
        pNode.nk -= 1;
        // update the linked list of leaf nodes
        if (pSibling.isLeaf) {
            pChild.next = pSibling.next;
        }
        // Only free one node
        FreeOneNode(pSibling);
    }

    /*
        One key in the subtree pNode.pChildren[i] will be deleted.
        But pNode.pChildren[i] has only (m - 1) keys.
        Try one of the follow three ways to add more keys in pNode.pChildren[i].

        (1) Borrow from its prvious sibling pNode.pChildren[i - 1] when i > 0
        (2) Borrow from its next sibling pNode.pChildren[i + 1] when i < pNode.nk
        (3) If both (1) and (2) fail,
            merge pNode.pChildren[i] and pNode.pChildren[i + 1] when i < pNode.nk
            or
            merge pNode.pChildren[i - 1] and pNode.pChildren[i] when i == pNode.nk
     */
    private static void BPlusTreeNodeFill(BPlusTreeNode pNode, int i) {
        int md = pNode.md;
        if (i > 0 && (AsNode(pNode.pChildren[i - 1]).nk) >= md) {
            // pNode.pChildren[i - 1] has more than md - 1 keys
            BPlusTreeNodeBorrowFromPrevious(pNode, i);
        } else if (i < pNode.nk && (AsNode(pNode.pChildren[i + 1]).nk) >= md) {
            // pNode.pChildren[i + 1] has more than md - 1 keys
            BPlusTreeNodeBorrowFromNext(pNode, i);
        } else {
            if (i < pNode.nk) {
                // merge pNode.pChildren[i] and pNode.pChildren[i + 1]
                BPlusTreeNodeMerge(pNode, i);
            } else {
                // merge pNode.pChildren[i-1] and pNode.pChildren[i]
                BPlusTreeNodeMerge(pNode, i - 1);
            }
        }
    }

    ///////////////////////////////////// BPlusTree /////////////////////////////////////////////////////////////

    public static BPlusTree CreateBPlusTree(int minDegree) {
        assert minDegree > 0;
        BPlusTree pBPlusTree = new BPlusTree();

        pBPlusTree.minDegree = minDegree;
        pBPlusTree.root = null;

        return pBPlusTree;
    }

    public static void ReleaseBPlusTree(BPlusTree pBPlusTree) {
        if (pBPlusTree != null) {
            ReleaseBPlusTreeNode(pBPlusTree.root);
            pBPlusTree.root = null;
        }
    }

    /*
        A new key k is always inserted at the leaf node in a BPlusTree.
     */
    public static void BPlusTreeInsert(BPlusTree pBPlusTree, long k, long v) {
        if (pBPlusTree.root == null) {
            pBPlusTree.root = CreateBPlusTreeNode(pBPlusTree.minDegree, true);
            pBPlusTree.root.keys[0] = k;
            pBPlusTree.root.pChildren[0] = v;
            //
            pBPlusTree.root.keys[1] = UNUSED_SLOT_KEY_VALUE;
            pBPlusTree.root.pChildren[1] = UNUSED_SLOT_KEY_VALUE;
            pBPlusTree.root.nk++;
        } else {

            if (BPlusTreeNodeIsFull(pBPlusTree.root)) {
                BPlusTreeNode newRoot = CreateBPlusTreeNode(pBPlusTree.minDegree, false);
                newRoot.pChildren[0] = pBPlusTree.root;

                pBPlusTree.root = newRoot;

                if (ENABLE_TEST_OUTPUT) {
                    BPlusTree2Dot.BPlusTreeGenOneImage(pBPlusTree, "BPlusTree", "images/BPlusTree", imgCount);
                    imgCount++;
                }

                BPlusTreeNodeSplitFullChild(pBPlusTree, newRoot, 0, AsNode(newRoot.pChildren[0]));
                int i = 0;
                if (newRoot.keys[0] == k) {
                    return;
                }
                // After split, see which child to follow
                if (newRoot.keys[0] < k) {
                    i++;
                }

                BPlusTreeNodeInsertNonFull(pBPlusTree, AsNode(newRoot.pChildren[i]), k, v);
                // pBPlusTree.root = newRoot;
            } else {
                BPlusTreeNodeInsertNonFull(pBPlusTree, pBPlusTree.root, k, v);
            }
        }
        if (ENABLE_TEST_OUTPUT) {
            BPlusTree2Dot.BPlusTreeGenOneImage(pBPlusTree, "BPlusTree", "images/BPlusTree", imgCount);
            imgCount++;
        }
    }

    public static void BPlusTreeTraverse(BPlusTree pBPlusTree) {
        if (pBPlusTree != null) {
            BPlusTreeNodeTraverse(pBPlusTree.root);
            if (ENABLE_TEST_OUTPUT) {
                System.out.printf("\n");
            }
        }
    }

    public static BPlusTreeNode BPlusTreeSearch(BPlusTree pBPlusTree, long k, long[] pVal) {
        if (pBPlusTree.root != null) {
            return BPlusTreeNodeSearch(pBPlusTree.root, k, pVal);
        } else {
            return null;
        }
    }

    public static void BPlusTreeDelete(BPlusTree pBPlusTree, long k) {
        if (pBPlusTree.root == null) {
            return;
        }
        BPlusTreeNodeDelete(pBPlusTree.root, k);

        if (pBPlusTree.root.nk == 0) {
            if (ENABLE_TEST_OUTPUT) {
                BPlusTree2Dot.BPlusTreeGenOneImage(pBPlusTree, "BPlusTree", "images/BPlusTree", imgCount);
                imgCount++;
            }
            BPlusTreeNode tmp = pBPlusTree.root;
            if (pBPlusTree.root.isLeaf) {
                pBPlusTree.root = null;
            } else {
                pBPlusTree.root = AsNode(pBPlusTree.root.pChildren[0]);
            }
            // Only free one node
            FreeOneNode(tmp);
        }
        if (ENABLE_TEST_OUTPUT) {
            BPlusTree2Dot.BPlusTreeGenOneImage(pBPlusTree, "BPlusTree", "images/BPlusTree", imgCount);
            imgCount++;
        }
    }

    /*
        Visit the linked list of leaf nodes.
        Output the key-value pairs where the keys are in [startKey, endKey]
     */
    public static void BPlusTreeRangeQuery(BPlusTree pBPlusTree, long startKey, long endKey) {
        BPlusTreeNode curNode = pBPlusTree.root;
        if (curNode == null) {
            return;
        }
        // find the leaf node which contains a key larger than or equal to startKey.
        while (!curNode.isLeaf) {
            int i = 0;
            while (i < curNode.nk && curNode.keys[i] < startKey) {
                i++;
            }
            curNode = AsNode(curNode.pChildren[i]);
        }

        // C: "goto func_exit;"  ->  a labeled break
        func_exit:
        while (curNode != null) {
            assert curNode.isLeaf;
            // the last leaf node does not have the extra slot
            int lastIndex = (curNode.next != null) ? curNode.nk : (curNode.nk - 1);
            for (int i = 0; i <= lastIndex; i++) {
                long k = curNode.keys[i];
                if (k > endKey) {
                    break func_exit;
                }
                if (k >= startKey && k <= endKey) {
                    long v = GetValue(curNode, i);
                    PrintKV(k, v);
                }
            }
            curNode = curNode.next;
        }

        if (ENABLE_TEST_OUTPUT) {
            System.out.printf("\n");
        }
    }
}
