/*
    Java port of QuickSort.c / QuickSort.h
 */
public final class QuickSort {

    private static long imgCount = 0;

    private QuickSort() {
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
        Given an array, one element is chosen and others are partitioned 
        into two subsets:
        (1) those less than the partition element
        (2) those greater than or equal to it

        The same process is then applied recursively to the two subsets.

        When a subset has fewer than two elements, 
        it doesn't need any sorting; this stops the recursion.

     */
    public static void QuickSort(long[] ptr, int left, int right, long n) {
        if (left >= right) {
            return;
        }
        int pivot = (left + right) / 2;

        Array2Dot.ArrayGenOneImage("QuickSort", "images/QuickSort", imgCount, ptr, n, left, right, pivot);
        imgCount++;

        // move partition element to ptr[left]
        Swap(ptr, left, pivot);

        Array2Dot.ArrayGenOneImage("QuickSort", "images/QuickSort", imgCount, ptr, n, left, right, left);
        imgCount++;

        int last = left;

        // partitionElement, [smaller elements],  [elements larger or equal to]
        for (int i = left + 1; i <= right; i++) {
            if (ptr[i] < ptr[left]) {
                last++;
                Swap(ptr, last, i);
            }
        }

        Array2Dot.ArrayGenOneImage("QuickSort", "images/QuickSort", imgCount, ptr, n, left, right, left);
        imgCount++;

        // [smaller elements],  partitionElement, [elements larger or equal to]
        Swap(ptr, left, last);

        Array2Dot.ArrayGenOneImage("QuickSort", "images/QuickSort", imgCount, ptr, n, left, right, last);
        imgCount++;
        //
        QuickSort(ptr, left, last - 1, n);
        QuickSort(ptr, last + 1, right, n);
    }


    public static void TestQuickSort() {
        long[] arr = {30, 50, 20, 10, 60, 40};
        // the number of elements
        int len = arr.length;

        Array2Dot.ArrayGenOneImage("QuickSort", "images/QuickSort", imgCount, arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);

        QuickSort(arr, 0, len - 1, len);

        System.out.printf("After sorting:\n");
        PrintArray(arr, len);

        Array2Dot.ArrayGenOneImage("QuickSort", "images/QuickSort", imgCount, arr, len, -1, -1, -1);
        imgCount++;
    }
}
