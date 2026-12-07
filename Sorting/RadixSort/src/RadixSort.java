/*
    Java port of RadixSort.c / RadixSort.h
 */
public final class RadixSort {

    public static final String SORT_ALG_NAME = "RadixSort";

    // DEFAULT_RADIX can be 2, 8, 10, ...
    public static final int DEFAULT_RADIX = 10;

    /*
        struct DigitBucket in C
     */
    public static final class DigitBucket {
        // for storing n elements at most, where n is specified in RadixInfo
        long[] elements;
        // the actual number of elements stored
        long count;
    }

    /*
        struct RadixInfo in C
     */
    public static final class RadixInfo {
        DigitBucket[] arr = new DigitBucket[DEFAULT_RADIX];
        // for sorting n elements
        long n;
    }

    private static long imgCount = 0;

    private RadixSort() {
    }


    public static RadixInfo CreateRadixInfo(long n) {
        RadixInfo pRadixInfo = new RadixInfo();
        for (int r = 0; r < DEFAULT_RADIX; r++) {
            pRadixInfo.arr[r] = new DigitBucket();
            pRadixInfo.arr[r].count = 0;
            pRadixInfo.arr[r].elements = new long[(int) n];
        }
        pRadixInfo.n = n;
        return pRadixInfo;
    }

    /*
        In C, the buckets are freed here.
        In Java, the garbage collector reclaims them; kept for mapping to the C code.
     */
    public static void ReleaseRadixInfo(RadixInfo pRadixInfo) {
    }

    public static void PrintArray(long[] ptr, long n) {
        for (int i = 0; i < n; i++) {
            System.out.printf("%d", ptr[i]);
            if (i < n - 1) {
                System.out.printf(", ");
            } else {
                System.out.printf(" ");
            }
        }
        System.out.printf("\n");
    }

    private static long GetMaxValue(long[] ptr, long n) {
        long maxVal = ptr[0];

        for (int i = 0; i < n; i++) {
            assert ptr[i] >= 0;
            if (ptr[i] > maxVal) {
                maxVal = ptr[i];
            }
        }
        return maxVal;
    }

    public static void RadixSort(long[] ptr, long n) {
        long maxVal = GetMaxValue(ptr, n);

        RadixInfo pRadixInfo = CreateRadixInfo(n);

        long exp = 1;

        while ((maxVal / exp) > 0) {
            for (int i = 0; i < n; i++) {
                int r = (int) ((ptr[i] / exp) % DEFAULT_RADIX);
                int count = (int) pRadixInfo.arr[r].count;
                pRadixInfo.arr[r].elements[count] = ptr[i];
                pRadixInfo.arr[r].count++;
            }

            int k = 0;
            for (int r = 0; r < DEFAULT_RADIX; r++) {
                for (int j = 0; j < pRadixInfo.arr[r].count; j++) {
                    ptr[k] = pRadixInfo.arr[r].elements[j];
                    k++;
                }
            }

            Array2Dot.ArrayGenOneImage(SORT_ALG_NAME, "images/" + SORT_ALG_NAME, imgCount, pRadixInfo);
            imgCount++;

            PrintArray(ptr, n);

            // reset the counters
            for (int r = 0; r < DEFAULT_RADIX; r++) {
                pRadixInfo.arr[r].count = 0;
            }

            exp *= DEFAULT_RADIX;
        }
        ReleaseRadixInfo(pRadixInfo);
    }


    public static void TestRadixSort() {
        long[] arr = {22, 45, 308, 90, 9024, 24, 2, 64, 17, 20, 0};
        // the number of elements
        long len = arr.length;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);

        RadixSort(arr, len);

        System.out.printf("After sorting:\n");
        PrintArray(arr, len);
    }
}
