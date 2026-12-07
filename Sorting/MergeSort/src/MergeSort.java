/*
    Java port of MergeSort.c / MergeSort.h
 */
public final class MergeSort {

    public static final String SORT_ALG_NAME = "MergeSort";

    private static long imgCount = 0;

    private MergeSort() {
    }

    /*
        Swap arr[a] and arr[b]  (In C: Swap(ArrayElementTy *pa, ArrayElementTy *pb))
     */
    public static void Swap(long[] arr, int a, int b) {
        long tmp = arr[a];
        arr[a] = arr[b];
        arr[b] = tmp;
    }


    public static void PrintArray(long[] ptr, long n) {
        for (int i = 0; i < n; i++) {
            System.out.printf("%d ", ptr[i]);
        }
        System.out.printf("\n");
    }


    private static void DoMerge(long[] ptr, long[] tmp, int left, int middle, int right, long n) {
        int i = left;
        int j = middle + 1;
        int k = left;

        // copy dst[] to tmp[]
        for (int t = left; t <= right; t++) {
            tmp[t] = ptr[t];
        }
        // merging
        while (i <= middle && j <= right) {
            if (tmp[i] <= tmp[j]) {
                ptr[k] = tmp[i];
                i++;
                k++;
            } else {
                ptr[k] = tmp[j];
                j++;
                k++;
            }
        }
        //
        while (i <= middle) {
            ptr[k] = tmp[i];
            i++;
            k++;
        }
        //
        while (j <= right) {
            ptr[k] = tmp[j];
            j++;
            k++;
        }
    }


    private static void RecurMergeSort(long[] ptr, long[] tmp, int left, int right, long n) {
        if (left < right) {
            int middle = (left + right) / 2;
            RecurMergeSort(ptr, tmp, left, middle, n);

            Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, n, left, middle, -1);
            imgCount++;

            RecurMergeSort(ptr, tmp, middle + 1, right, n);

            Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, n, middle + 1, right, -1);
            imgCount++;

            //Post-order traversal
            DoMerge(ptr, tmp, left, middle, right, n);
        }
    }

    public static void MergeSort(long[] ptr, int left, int right, long n) {
        if (left < right) {
            long[] tmp = new long[(int) n];
            RecurMergeSort(ptr, tmp, left, right, n);

            Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, n, left, right, -1);
            imgCount++;
            // no free(tmp) needed: garbage collected
        }
    }


    public static void TestMergeSort() {
        long[] arr = {30, 50, 20, 10, 60, 40};
        // the number of elements
        int len = arr.length;

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);

        MergeSort(arr, 0, len - 1, len);

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("After sorting:\n");
        PrintArray(arr, len);
    }
}
