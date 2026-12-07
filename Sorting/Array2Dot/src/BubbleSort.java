/*
    Java port of BubbleSort.c / BubbleSort.h

    C pointers (ptr + i) are replaced by an array plus an index in Java.
 */
public final class BubbleSort {

    public static final String SORT_ALG_NAME = "BubbleSort";

    private static long imgCount = 0;

    private BubbleSort() {
    }

    /*
        Swap the values of the two elements arr[a] and arr[b].
        (In C: Swap(ArrayElementTy *pa, ArrayElementTy *pb), called as Swap(ptr + i, ptr + i + 1))
     */
    public static void Swap(long[] arr, int a, int b) {
        long tmp = arr[a];
        arr[a] = arr[b];
        arr[b] = tmp;
    }


    /*
        void PrintArray(long[] ptr, long n);

            Print the values of the first n elements of the array ptr:

                ptr[0],  ptr[1],    ptr[2],    ...,  ptr[n-1]

            (In C, also written as *ptr, *(ptr+1), *(ptr+2), ..., *(ptr + n -1))

     */
    public static void PrintArray(long[] ptr, long n) {
        for (int i = 0; i < n; i++) {
            System.out.printf("%d ", ptr[i]);
        }
        System.out.printf("\n");
    }

    /*
        Bubble sort the n numbers in the array ptr.
        The elements are sorted in an ascending order (from the least to the greatest).
     */
    public static void BubbleSort(long[] ptr, long n) {
        /*
            1. iMax represents the max value of i in a pass
                  (in the following "if (ptr[i] > ptr[i+1])")

            2. (n-1) passes needed in Bubble Sort
         */
        for (long iMax = n - 2; iMax >= 0; iMax--) { // (n-1) passes

            // printf() is quite useful in observing the behavior of a program
            System.out.printf("............... iMax = %d ...............\n\n", iMax);
            PrintArray(ptr, iMax + 2);
            System.out.printf("\n\n");

            // i is in [0, iMax] in the current pass
            for (int i = 0; i <= iMax; i++) {
                Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                           ptr, n, 0, iMax + 1, i);
                imgCount++;

                if (ptr[i] > ptr[i + 1]) {
                    Swap(ptr, i, i + 1);
                    System.out.printf("After swapping ptr[%d] and ptr[%d]:\n", i, i + 1);
                    PrintArray(ptr, iMax + 2);
                    System.out.printf("\n");

                    Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                               ptr, n, 0, iMax + 1, i);
                    imgCount++;
                }
            }
        }
    }

    public static void TestBubbleSort() {
        long[] arr = {30, 50, 20, 10, 60, 40};
        // the number of elements
        long len = arr.length;

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);
        BubbleSort(arr, len);
        System.out.printf("After sorting:\n");
        PrintArray(arr, len);

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;
    }
}
