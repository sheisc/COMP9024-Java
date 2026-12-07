/*
    Java port of BubbleSort.c (a single-file C program; its main() lives here).

    C pointers (ptr + i) are replaced by an array plus an index in Java.
 */
public class Main {

    /*
        Swap the values of the two elements arr[a] and arr[b].
        (In C: Swap(int *pa, int *pb), called as Swap(ptr + i, ptr + i + 1))
     */
    static void Swap(int[] arr, int a, int b) {
        int tmp = arr[a];
        arr[a] = arr[b];
        arr[b] = tmp;
    }

    /*
      Why Swap2(int a, int b) doesn't work?

        Only the values of the two parameters a and b are swapped.
        (Java, like C, passes primitive values by value.)

     */
    static void Swap2(int a, int b) {
        System.out.printf("a = %d, b = %d\n", a, b);
        int tmp = a;
        a = b;
        b = tmp;
        System.out.printf("a = %d, b = %d\n", a, b);
    }


    /*
        void PrintArray(int[] ptr, int n);

            Print the values of the first n elements of the array ptr:

                ptr[0],  ptr[1],    ptr[2],    ...,  ptr[n-1]

            (In C, also written as *ptr, *(ptr+1), *(ptr+2), ..., *(ptr + n -1))

     */
    static void PrintArray(int[] ptr, int n) {
        for (int i = 0; i < n; i++) {
            System.out.printf("%d ", ptr[i]);
        }
        System.out.printf("\n");
    }

    /*
        Bubble sort the n numbers in the array ptr.
        The elements are sorted in an ascending order (from the least to the greatest).
     */
    static void BubbleSort(int[] ptr, int n) {
        /*
            1. iMax represents the max value of i in a pass
                  (in the following "if (ptr[i] > ptr[i+1])")

            2. (n-1) passes needed in Bubble Sort
         */
        for (int iMax = n - 2; iMax >= 0; iMax--) { // (n-1) passes

            // printf() is quite useful in observing the behavior of a program
            System.out.printf("............... iMax = %d ...............\n\n", iMax);
            PrintArray(ptr, iMax + 2);
            System.out.printf("\n\n");

            // i is in [0, iMax] in the current pass
            for (int i = 0; i <= iMax; i++) {
                if (ptr[i] > ptr[i + 1]) {
                    Swap(ptr, i, i + 1);

                    System.out.printf("After swapping ptr[%d] and ptr[%d]:\n", i, i + 1);
                    PrintArray(ptr, iMax + 2);
                    System.out.printf("\n");
                }
            }
        }
    }

    public static void main(String[] args) {
        int[] arr = {30, 50, 20, 10, 60, 40};
        // the number of elements
        int len = arr.length;

        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);
        BubbleSort(arr, len);
        System.out.printf("After sorting:\n");
        PrintArray(arr, len);

        System.out.printf("\n\nWhy Swap2(i, j) doesn't work?\n\n");
        int i = 20, j = 24;
        System.out.printf("i = %d, j = %d\n\n", i, j);
        System.out.printf("\nSwap2(i, j)\n");
        // The values of i and j are passed.
        Swap2(i, j);
        System.out.printf("i = %d, j = %d\n\n", i, j);
    }
}
