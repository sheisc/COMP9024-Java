import java.io.IOException;
import java.util.Random;

public class Main {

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

    private static void Swap(long[] arr, int a, int b) {
        long tmp = arr[a];
        arr[a] = arr[b];
        arr[b] = tmp;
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

    private static long imgCount = 0;

    private static void TestRBTree(long[] nums, int n, boolean checkRBTree, boolean hasOutput) {
        RedBlackTree pRBTree = RedBlackTree.CreateRBTree();

        for (int i = 0; i < n; i++) {
            RedBlackTree.RBTreeInsert(pRBTree, nums[i]);
            if (checkRBTree) {
                assert RedBlackTree.IsRBTree(pRBTree);
            }
            if (hasOutput) {
                RedBlackTree.RBTreePrintInOrder(pRBTree);
                RBTree2Dot.RBTreeGenOneImage(pRBTree, "RBTree", "images/RBTree", imgCount);
                imgCount++;
            }
        }
        for (int i = 0; i < n; i++) {
            RedBlackTree.RBTreeDelete(pRBTree, nums[i]);
            if (checkRBTree) {
                assert RedBlackTree.IsRBTree(pRBTree);
            }
            if (hasOutput) {
                RedBlackTree.RBTreePrintInOrder(pRBTree);
                RBTree2Dot.RBTreeGenOneImage(pRBTree, "RBTree", "images/RBTree", imgCount);
                imgCount++;
            }
        }

        RedBlackTree.ReleaseRBTree(pRBTree);
    }

    public static void PrintArr(long[] arr, int n) {
        for (int i = 0; i < n; i++) {
            System.out.printf("%d,", arr[i]);
        }
        System.out.printf("\n");
    }

    public static void main(String[] args) {
        system("mkdir -p diagrams");
        // create a sub-directory 'images' (if it is not present) in the current directory
        system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        system("rm -f images/*.dot images/*.png");

        long[] nums = {50, 20, 10, 30, 40, 70, 60, 100, 90, 80};
        int n = nums.length;
        TestRBTree(nums, n, true, true);

        // #if 1 in C
        // random inputs
        n = 100000;
        long[] indexes = new long[n];
        GenRandomIndexes(indexes, n, true);
        //PrintArr(indexes, n);
        TestRBTree(indexes, n, false, false);
        // #endif

        // statistics
        System.out.printf("GetLeftRotationCount(): %d\n", RedBlackTree.GetLeftRotationCount());
        System.out.printf("GetRightRotationCount(): %d\n", RedBlackTree.GetRightRotationCount());
    }
}
