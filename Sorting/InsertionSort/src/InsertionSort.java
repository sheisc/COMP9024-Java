/*
    Java port of InsertionSort.c / InsertionSort.h
 */
public final class InsertionSort {

    public static final String SORT_ALG_NAME = "InsertionSort";

    private static long imgCount = 0;

    private InsertionSort() {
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


    public static void InsertionSort(long[] ptr, long n) {
        for (int i = 1; i < n; i++) {
            long curValue = ptr[i];
            int insPos = i;
            Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, n, 0, i, i);
            imgCount++;
            for (int j = i - 1; j >= 0 && ptr[j] > curValue; j--) {
                ptr[j + 1] = ptr[j];
                insPos = j;
            }
            ptr[insPos] = curValue;
            Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, ptr, n, 0, i, insPos);
            imgCount++;
        }
    }


    public static void TestInsertionSort() {
        long[] arr = {30, 50, 20, 10, 60, 40};
        // the number of elements
        long len = arr.length;

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);

        InsertionSort(arr, len);

        Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount,
                                   arr, len, -1, -1, -1);
        imgCount++;

        System.out.printf("After sorting:\n");
        PrintArray(arr, len);
    }
}
