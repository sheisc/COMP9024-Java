import java.io.IOException;
import java.util.Random;

public class Main {

    // In C:  #define MAX_NUM_OF_RANDOM_KEYS      (1024 * 1024)
    private static final long MAX_NUM_OF_RANDOM_KEYS = 1024 * 1024;

    private static long imgCount = 0;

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

    // (long) log2((double) n) in C; n is a power of 2 here
    private static long log2(long n) {
        return 63 - Long.numberOfLeadingZeros(n);
    }

    /* Driver program to test above function*/
    public static int TestSplayTree(long[] nums, int n, boolean hasOutput) {
        SplayTree.RootPtr root = new SplayTree.RootPtr();
        root.set(SplayTree.CreateSplayTree());
        long max = 0;
        String comment;

        for (int i = 0; i < n; i++) {
            SplayTree.SplayTreeInsert(root, nums[i]);
            long depth = SplayTree.SplayTreeGetHeight(root.get());
            if (depth > max) {
                max = depth;
            }
            if (hasOutput) {
                SplayTree.SplayTreePrintInOrder(root.get());
                System.out.printf("\n");
                comment = String.format("SplayTreeInsert(%d)", nums[i]);
                SplayTree2Dot.SplayTreeGenOneImage(root.get(), "SplayTree", "images/SplayTree", imgCount, comment);
                imgCount++;
            }
        }

        for (int i = 0; i < n; i++) {
            SplayTree.SplayTreeSearch(root, nums[i]);
            long depth = SplayTree.SplayTreeGetHeight(root.get());
            if (depth > max) {
                max = depth;
            }
            if (hasOutput) {
                SplayTree.SplayTreePrintInOrder(root.get());
                System.out.printf("\n");
                comment = String.format("SplayTreeSearch(%d)", nums[i]);
                SplayTree2Dot.SplayTreeGenOneImage(root.get(), "SplayTree", "images/SplayTree", imgCount, comment);
                imgCount++;
            }
        }

        for (int i = 0; i < n; i++) {
            SplayTree.SplayTreeDelete(root, nums[i]);
            long depth = SplayTree.SplayTreeGetHeight(root.get());
            if (depth > max) {
                max = depth;
            }
            if (hasOutput) {
                SplayTree.SplayTreePrintInOrder(root.get());
                System.out.printf("\n");
                comment = String.format("After SplayTreeDelete(%d)", nums[i]);
                SplayTree2Dot.SplayTreeGenOneImage(root.get(), "SplayTree", "images/SplayTree", imgCount, comment);
                imgCount++;
            }
        }
        // | $2^{26}$ | 81|
        System.out.printf("| $2^{%d}$ | %d |\n", log2(n), max);
        SplayTree.ReleaseSplayTree(root.get());
        return 0;
    }

    public static void main(String[] args) {
        system("mkdir -p diagrams");
        // create a sub-directory 'images' (if it is not present) in the current directory
        system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        system("rm -f images/*.dot images/*.png");

        long[] nums = {50, 20, 10, 30, 40, 70, 60, 100, 90, 80};
        int n = nums.length;
        TestSplayTree(nums, n, true);

        // random inputs
        n = 16;
        while (n <= MAX_NUM_OF_RANDOM_KEYS) {
            long[] indexes = new long[n];
            GenRandomIndexes(indexes, n, true);
            // PrintArr(indexes, n);
            TestSplayTree(indexes, n, false);
            n *= 4;
        }
    }
}
