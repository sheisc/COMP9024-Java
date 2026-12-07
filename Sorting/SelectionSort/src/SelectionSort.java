/*
    Java port of SelectionSort.c / SelectionSort.h
 */
public final class SelectionSort {

    private static long imgCount = 0;

    private SelectionSort() {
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


    public static void SelectionSort(long[] ptr, long left, long right, long n) {
        for (int i = 0; i <= n - 2; i++) {
            // Elements: ptr[i], ptr[i+1], ...,  ptr[n-1]
            int minIndex = i;
            Array2Dot.ArrayGenOneImage("SelectionSort", "images/SelectionSort", imgCount, ptr, n, i, n - 1, i);
            imgCount++;
            for (int j = i + 1; j <= n - 1; j++) {
                if (ptr[j] < ptr[minIndex]) {
                    minIndex = j;
                }
            }

            Array2Dot.ArrayGenOneImage("SelectionSort", "images/SelectionSort", imgCount, ptr, n, i, n - 1, minIndex);
            imgCount++;
            Swap(ptr, i, minIndex);
            Array2Dot.ArrayGenOneImage("SelectionSort", "images/SelectionSort", imgCount, ptr, n, i, n - 1, i);
            imgCount++;
        }
    }


    public static void TestSelectionSort() {
        long[] arr = {30, 50, 20, 10, 60, 40};
        // the number of elements
        long len = arr.length;

        Array2Dot.ArrayGenOneImage("SelectionSort", "images/SelectionSort", imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);

        SelectionSort(arr, 0, len - 1, len);

        Array2Dot.ArrayGenOneImage("SelectionSort", "images/SelectionSort", imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("After sorting:\n");
        PrintArray(arr, len);
    }
}
