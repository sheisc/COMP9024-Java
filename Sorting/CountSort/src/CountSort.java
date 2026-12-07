/*
    Java port of CountSort.c / CountSort.h
 */
public final class CountSort {

    public static final String SORT_ALG_NAME = "CountSort";

    private static long imgCount = 0;

    private CountSort() {
    }

    public static void PrintArray(long[] ptr, long n) {
        for (int i = 0; i < n; i++) {
            System.out.printf("%d ", ptr[i]);
        }
        System.out.printf("\n");
    }


    public static void CountSort(long[] ptr, long left, long right, long n) {
        long maxVal = ptr[0];
        assert maxVal >= 0;
        for (int i = 1; i < n; i++) {
            assert ptr[i] >= 0;
            if (ptr[i] > maxVal) {
                maxVal = ptr[i];
            }
        }

        // In C: malloc(sizeof(ArrayElementTy) * (maxVal + 1)); Java zero-initializes it anyway
        long[] counters = new long[(int) (maxVal + 1)];

        // init counters
        for (int i = 0; i <= maxVal; i++) {
            counters[i] = 0;
        }

        // counting
        for (int i = 0; i < n; i++) {
            long val = ptr[i];
            counters[(int) val]++;
        }

        // save the sorted elements in the array ptr
        int k = 0;
        for (int i = 0; i <= maxVal; i++) {
            long count = counters[i];
            if (count != 0) {
                Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, counters, maxVal + 1, 0, maxVal, i);
                imgCount++;
            }

            while (counters[i] > 0) {
                ptr[k] = i;
                k++;
                counters[i]--;
            }

            if (count != 0) {
                Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, k, k - count, k - 1, -1);
                imgCount++;
            }
        }
        // no free(counters) needed: garbage collected
    }


    public static void TestCountSort() {
        long[] arr = {3, 5, 2, 1, 6, 4, 3, 5, 2};
        // the number of elements
        long len = arr.length;

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);

        CountSort(arr, 0, len - 1, len);

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("After sorting:\n");
        PrintArray(arr, len);
    }
}
