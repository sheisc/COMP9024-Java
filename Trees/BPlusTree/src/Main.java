import java.util.Random;

public class Main {

    // At least md-way
    static final int BPlusTree_MINIMUM_DEGREE = 2;

    static final int MAX_N = 100000;

    // C: srandom(time(NULL)) / random()
    private static final Random rand = new Random(System.currentTimeMillis() / 1000);

    // C: static void Swap(long *pa, long *pb), here on two array elements
    private static void Swap(long[] arr, int a, int b) {
        long tmp = arr[a];
        arr[a] = arr[b];
        arr[b] = tmp;
    }

    /*
        Randomly generate n integers in {0, 1, 2, ..., n-1} and store them in indexes one by one.
     */
    static void GenRandomIndexes(long[] indexes, int n) {
        assert n > 0;
        // Generate a sorted list {0, 1, 2, ..., n-1}
        for (int i = 0; i < n; i++) {
            indexes[i] = i;
        }
        int x;
        int count = n;
        // randomly generate an integer x in {0, 1, 2, 3, count-1},
        while (count > 0) {
            x = rand.nextInt(Integer.MAX_VALUE);
            x %= count;
            Swap(indexes, x, count - 1);
            count--;
        }
    }

    private static void TestBPlusTree(int md, long[] randKeys1, long[] randKeys2, int n) {
        BPlusTree pBPlusTree = BPlusTree.CreateBPlusTree(md);
        long max = 0;
        // insert + traverse + range query
        for (int i = 0; i < n; i++) {
            if (BPlusTree.USE_KEY_VALUE_GAP_FOR_TESTING) {
                BPlusTree.BPlusTreeInsert(pBPlusTree, randKeys1[i], randKeys1[i] + BPlusTree.KEY_VALUE_GAP_FOR_TESTING);
            } else {
                BPlusTree.BPlusTreeInsert(pBPlusTree, randKeys1[i], randKeys1[i]);
            }
            BPlusTree.BPlusTreeTraverse(pBPlusTree);
            if (max < randKeys1[i]) {
                max = randKeys1[i];
            }
            BPlusTree.BPlusTreeRangeQuery(pBPlusTree, 0, max);
        }

        // delete + traverse + range query
        for (int i = 0; i < n; i++) {
            BPlusTree.BPlusTreeDelete(pBPlusTree, randKeys2[i]);
            BPlusTree.BPlusTreeTraverse(pBPlusTree);
            BPlusTree.BPlusTreeRangeQuery(pBPlusTree, 0, max);
        }
        BPlusTree.ReleaseBPlusTree(pBPlusTree);
    }

    static void PrintArr(long[] arr, int n) {
        for (int i = 0; i < n; i++) {
            System.out.printf("%d, ", arr[i]);
        }
        System.out.printf("\n");
    }

    public static void main(String[] args) {
        // BPlusTreeValueTy represents the data pointer (e.g. page/block offset), not DB record itself
        // (C asserts sizeof(BPlusTreeValueTy) <= sizeof(struct BPlusTreeNode *); not needed in Java)

        BPlusTree2Dot.system("mkdir -p diagrams");
        // create a sub-directory 'images' (if it is not present) in the current directory
        BPlusTree2Dot.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        BPlusTree2Dot.system("rm -f images/*.dot images/*.png");

        //

        /*
        // disabled with "#if 0" in C
        long[] arr1 = {0, 1, 2, 3, 4, 5, 6, 7, 8, 9};
        TestBPlusTree(BPlusTree_MINIMUM_DEGREE, arr1, arr1, arr1.length);

        int n = 20;
        long[] arr = new long[n];
        for (int i = 0; i < n; i++) {
            arr[i] = i + 1;
        }
        TestBPlusTree(BPlusTree_MINIMUM_DEGREE, arr, arr, n);

        long[] randKeys1 = {5, 9, 3, 0, 8, 1, 2, 7, 6, 4};
        long[] randKeys2 = {1, 5, 6, 7, 3, 0, 2, 9, 8, 4};
        TestBPlusTree(BPlusTree_MINIMUM_DEGREE, randKeys1, randKeys2, randKeys1.length);
        */

        long[] arr2 = {50, 20, 10, 30, 40, 70, 60, 100, 90, 80};
        TestBPlusTree(BPlusTree_MINIMUM_DEGREE, arr2, arr2, arr2.length);

        if (BPlusTree.ENABLE_OUT_OF_ORDER_TEST) {
            for (int md = 2; md <= 256; md *= 2) {
                for (int n = 10; n <= MAX_N; n *= 10) {
                    System.out.printf("md = %d, n = %d\n", md, n);
                    long[] randKeys1 = new long[n];
                    GenRandomIndexes(randKeys1, n);
                    //PrintArr(randKeys1, n);

                    long[] randKeys2 = new long[n];
                    GenRandomIndexes(randKeys2, n);
                    //PrintArr(randKeys2, n);

                    TestBPlusTree(md, randKeys1, randKeys2, n);
                }
            }
        }
    }
}
