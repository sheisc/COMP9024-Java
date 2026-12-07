/*
    Java port of BubbleSort.c

    Java has no pointers, so "int *ptr" (pointing to the first element of an array)
    becomes "int[] ptr", and the pointer arithmetic "ptr + i" becomes an index i into the array.
 */
public class BubbleSort {

    /*
        Swap the values of the two array elements ptr[i] and ptr[j].

        (In C: void Swap(int *pa, int *pb), called as Swap(ptr + i, ptr + i + 1).
         Java cannot take the address of a variable, so we pass the array and two indices.)
     */
    static void Swap(int[] ptr, int i, int j) {
        int tmp = ptr[i];
        ptr[i] = ptr[j];
        ptr[j] = tmp;
    }

    /*
      Why Swap2(int a, int b) doesn't work?

        Only the values of the two parameters a and b are swapped.
        (Java, like C, passes primitive values such as int by value.)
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
        Bubble sort the n numbers in ptr.
        The elements are sorted in ascending order (from the least to the greatest).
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
                if (ptr[i] > ptr[i+1]) {
                    Swap(ptr, i, i + 1);

                    System.out.printf("After swapping ptr[%d] and ptr[%d]:\n", i, i+1);
                    PrintArray(ptr, iMax + 2);
                    System.out.printf("\n");
                }
            }
        }
    }

// #if 0     (In C, this part is disabled by "#if 0 ... #endif"; here it is commented out by "/* ... */")
/*
    static boolean IsLess(int a, int b) {
        return a < b;
    }

    static boolean IsLarger(int a, int b) {
        return a > b;
    }

    // Define a function pointer type (a functional interface in Java), which points to a function
    @FunctionalInterface
    interface ComparatorFuncPtr {
        boolean compare(int a, int b);
    }


    static void BubbleSort2(int[] ptr, int n, ComparatorFuncPtr compare) {
        for (int iMax = n - 2; iMax >= 0; iMax--) {
            for (int i = 0; ____Q1_____; _____Q2____) {
                if (_____Q3_____) {
                    ____Q4____;
                }
            }
        }
    }

    static int TestBubbleSort2() {
        int[] arr = {30, 50, 20, 10, 60, 40};
        int len = arr.length;

        // a function pointer variable which points to the function IsLarger()
        ComparatorFuncPtr fptr = BubbleSort::IsLarger;
        System.out.printf("Before sorting:\n");
        PrintArray(arr, len);
        BubbleSort2(arr, len, fptr);
        // in ascending order
        System.out.printf("After sorting:\n");
        PrintArray(arr, len);

        // a function pointer variable which points to the function IsLess()
        fptr = ____Q5____;
        System.out.printf("\nBefore sorting:\n");
        PrintArray(arr, len);
        BubbleSort2(arr, len, fptr);
        // in descending order
        System.out.printf("After sorting:\n");
        PrintArray(arr, len);
        return 0;
    }
*/
// #endif

    // Called by Main.main() (in C, main() is defined in BubbleSort.c)
    static void main() {
        // Let the Java compiler determine the number of array elements for us.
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

        // (__LINE__ + 1) and __FILE__ in C: the current line number + 1 and the source file name
        System.out.printf("After completing the code in Q1-Q5 (BubbleSort.java), please also uncomment line %d in %s:\n\n", (new Throwable().getStackTrace()[0].getLineNumber() + 1), "src/" + new Throwable().getStackTrace()[0].getFileName());
        //TestBubbleSort2();
    }
}
