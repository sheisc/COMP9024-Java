import java.io.IOException;
import java.util.Random;

public class Main {

    // In C:  #define MAX_NUM_OF_RANDOM_KEYS      (1024 * 1024* 16)
    private static final long MAX_NUM_OF_RANDOM_KEYS = 1024 * 1024 * 16;

    // srandom(time(NULL)) and random() in C
    private static final Random random = new Random(System.currentTimeMillis() / 1000);

    /*
        system() in C: execute a command in a child process (fork() + exec() on Linux) via /bin/sh
     */
    public static int system(String command) {
        System.out.flush();
        try {
            Process p = new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException | InterruptedException e) {
            return -1;
        }
    }

    public static void PrintNodeInfo(RedBlackTree.RBTreeNode pNode) {
        System.out.printf("%d ", pNode.value.numVal());
        // For debugging
        System.out.flush();
        //pNode.visited = true;
    }

    private static void Swap(long[] indexes, int a, int b) {
        long tmp = indexes[a];
        indexes[a] = indexes[b];
        indexes[b] = tmp;
    }

    /*
        Randomly generate n integers in {0, 1, 2, ..., n-1} and store them in indexes one by one.
     */
    public static void GenRandomIndexes(long[] indexes, int n, boolean shuffle) {
        assert n > 0;
        // Generate a sorted list {0, 1, 2, ..., n-1}
        for (int i = 0; i < n; i++) {
            indexes[i] = i;
        }
        if (shuffle) {
            int x;
            int count = n;
            // randomly generate an integer x in {0, 1, 2, 3, count-1},
            while (count > 0) {
                // random() in C returns a non-negative long in [0, 2^31 - 1]
                x = random.nextInt(Integer.MAX_VALUE);
                x %= count;
                Swap(indexes, x, count - 1);
                count--;
            }
        }
    }

    // (long) log2((double) n) in C; n is a power of 2 here
    private static long log2(long n) {
        return 63 - Long.numberOfLeadingZeros(n);
    }

    private static void TestRBTree(long[] nums, int n, long[] pCnt, boolean checkRBTree, boolean hasOutput) {
        // Create an empty binary tree
        RedBlackTree.RootPtr root = new RedBlackTree.RootPtr();
        root.set(RedBlackTree.CreateRBTree());
        long errCnt = 0;
        assert pCnt != null;
        long btreeCnt = 0;

        RedBlackTree.SetIntermediateImages(hasOutput ? 1 : 0);

        // System.out.printf("*******************************  Testing RBTreeInsert() *******************************\n\n\n");
        for (int i = 0; i < n; i++) {
            if (hasOutput) {
                pCnt[0]++;
                RBTree2Dot.RBTreeGenOneImage(root.get(), "RBTree", "images/RBTree1Insert", pCnt[0], "Before RBTreeInsert()", nums[i]);
            }
            RedBlackTree.RBTreeInsert(root, root, nums[i], null, pCnt);
            if (checkRBTree) {
                if (!RedBlackTree.IsRBTree(root.get())) {
                    errCnt++;
                }
            }

            if (hasOutput) {
                RedBlackTree.InOrderTraversal(root.get(), Main::PrintNodeInfo);
                System.out.printf("\n");
                pCnt[0]++;
                RBTree2Dot.RBTreeGenOneImage(root.get(), "RBTree", "images/RBTree1Insert", pCnt[0], "After RBTreeInsert()", nums[i]);
                // convert the red-black tree to a 2-3-4 tree.
                BTree.BTreeNode pNode = BTree.RBTreeTo234Tree(root.get());
                btreeCnt++;
                BTree2Dot.BTreeGenOneImage(pNode, "RBTree", "images/RBTree3BTree", btreeCnt);
                BTree.ReleaseBTree(pNode);
            }
        }

        System.out.printf("| $2^{%d}$ | %d | %d |\n", log2(n),
                          RedBlackTree.RBTreeBlackHeight(root.get()), RedBlackTree.RBTreeGetRealHeight(root.get()));

        assert errCnt == 0;

        // System.out.printf("*******************************  Testing RBTreeDelete() *******************************\n\n\n");
        for (int i = 0; i < n; i++) {
            if (hasOutput) {
                pCnt[0]++;
                RBTree2Dot.RBTreeGenOneImage(root.get(), "RBTree", "images/RBTree2Delete", pCnt[0], "Before RBTreeDelete()", nums[i]);
            }
            RedBlackTree.RBTreeDelete(root, root, nums[i], pCnt);
            if (checkRBTree) {
                if (!RedBlackTree.IsRBTree(root.get())) {
                    errCnt++;
                }
            }
            if (hasOutput) {
                RedBlackTree.InOrderTraversal(root.get(), Main::PrintNodeInfo);
                System.out.printf("\n");
                pCnt[0]++;
                RBTree2Dot.RBTreeGenOneImage(root.get(), "RBTree", "images/RBTree2Delete", pCnt[0], "After RBTreeDelete()", nums[i]);
            }
            //BTree.BTreeNode pNode = BTree.RBTreeTo234Tree(root.get());
        }

        assert errCnt == 0;
        // Release the tree (the garbage collector frees the memory)
        RedBlackTree.ReleaseRBTree(root.get());
    }

    public static void main(String[] args) {
        long[] cnt = {0};

        system("mkdir -p diagrams");
        // create a sub-directory 'images' (if it is not present) in the current directory
        system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        system("rm -f images/*.dot images/*.png");

        long[] nums = {50, 20, 10, 30, 40, 70, 60, 100, 90, 80};
        TestRBTree(nums, nums.length, cnt, true, true);

        // random inputs
        long n = 16;
        while (n <= MAX_NUM_OF_RANDOM_KEYS) {
            long[] indexes = new long[(int) n];
            GenRandomIndexes(indexes, (int) n, true);
            TestRBTree(indexes, (int) n, cnt, false, false);
            n *= 4;
        }
    }
}
