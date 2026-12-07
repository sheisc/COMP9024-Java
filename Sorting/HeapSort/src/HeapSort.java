/*
    Java port of HeapSort.c / HeapSort.h
 */
public final class HeapSort {

    public static final String SORT_ALG_NAME = "HeapSort";

    private static long imgCount = 0;

    private HeapSort() {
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


    /*
        Heapify a subtree at index i.
     */
    private static void Heapify(long[] ptr, int n, int i) {
        int maxIndex = i;

        int leftIndex = 2 * i + 1;
        int rightIndex = 2 * i + 2;

        // left child
        if (leftIndex < n && ptr[leftIndex] > ptr[maxIndex]) {
            maxIndex = leftIndex;
        }

        // right child
        if (rightIndex < n && ptr[rightIndex] > ptr[maxIndex]) {
            maxIndex = rightIndex;
        }

        if (i != maxIndex) {
            // Now the max value is at index i
            Swap(ptr, i, maxIndex);
            // Recursively heapify the sub-subtree at maxIndex
            Heapify(ptr, n, maxIndex);
        }
    }

    public static void HeapSort(long[] ptr, int n) {
        /*
            build a max heap

            (n / 2 - 1) * 2 + 1  = n - 1,  the index of the last element
         */
        for (int i = n / 2 - 1; i >= 0; i--) {
            Heap2Dot.HeapGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, n, i);
            imgCount++;
            Heapify(ptr, n, i);
            Heap2Dot.HeapGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, n, i);
            imgCount++;
        }

        for (int i = n - 1; i > 0; i--) {
            // move the max value to the end
            Swap(ptr, 0, i);
            Heap2Dot.HeapGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, i + 1, 0);
            imgCount++;

            Heap2Dot.HeapGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, i, 0);
            imgCount++;
            // heapify the tree at index 0, with i elements
            Heapify(ptr, i, 0);
            Heap2Dot.HeapGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, i, 0);
            imgCount++;
        }
    }


    public static void TestHeapSort() {
        long[] arr = {30, 50, 20, 10, 60, 40};
        // the number of elements
        int len = arr.length;

        Heap2Dot.HeapGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, arr, len, -1);
        imgCount++;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);

        HeapSort(arr, len);

        Heap2Dot.HeapGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, arr, len, -1);
        imgCount++;

        System.out.printf("After sorting:\n");
        PrintArray(arr, len);
    }
}
