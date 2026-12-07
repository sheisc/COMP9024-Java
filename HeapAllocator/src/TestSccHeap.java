/******************************************************************************************
    Java port of TestSccHeap.c

1. After completing the code in Q1-Q10 in SccHeap.java, we can run the following commands in CSE VLAB.

    HeapAllocator$ make

    HeapAllocator$ ./main


2. If everything goes well, we will see the output as follows.
   (In this Java port the heap lives at the fixed fake address 0x55797dcdc040,
    see the header comment of SccHeap.java; in C the addresses differ due to ASLR.)

[0x55797dcdc040,4088]

************** SccMalloc() *****************

void * ptr16 = SccMalloc(16)

	[0x55797dcdc040,4064]

void * ptr32 = SccMalloc(32)

	[0x55797dcdc040,4024]

void * ptr48 = SccMalloc(48)

	[0x55797dcdc040,3968]

void * ptr64 = SccMalloc(64)

	[0x55797dcdc040,3896]

void * ptr80 = SccMalloc(80)

	[0x55797dcdc040,3808]

************** SccFree() *****************

SccFree(ptr32)

	[0x55797dcdc040,3808]-->[0x55797dcdd000,32]

SccFree(ptr64)

	[0x55797dcdc040,3808]-->[0x55797dcdcf80,64]-->[0x55797dcdd000,32]

SccFree(ptr16)

	[0x55797dcdc040,3808]-->[0x55797dcdcf80,64]-->[0x55797dcdd000,56]

SccFree(ptr48)

	[0x55797dcdc040,3808]-->[0x55797dcdcf80,184]

SccFree(ptr80)

	[0x55797dcdc040,4088]

 ******************************************************************************************/
public class TestSccHeap {

    /*
        The C version uses macros with token pasting (ptr##n):

        #define ALLOC(n)                                                    \
            printf("\nvoid * ptr%d = SccMalloc(%d)\n\n\t", (n), (n));       \
            void *ptr##n = SccMalloc(n);                                    \
            printList();

        #define FREE(n)                                                     \
            printf("\nSccFree(ptr%d)\n\n\t", (n));                          \
            SccFree(ptr##n);                                                \
            printList();

        Java has no preprocessor, so ALLOC() returns the (emulated) address and
        FREE() takes it as a parameter.
     */
    private static long ALLOC(int n) {
        System.out.printf("\nvoid * ptr%d = SccMalloc(%d)\n\n\t", n, n);
        long ptr = SccHeap.SccMalloc(n);
        SccHeap.printList();
        return ptr;
    }

    private static void FREE(int n, long ptr) {
        System.out.printf("\nSccFree(ptr%d)\n\n\t", n);
        SccHeap.SccFree(ptr);
        SccHeap.printList();
    }

    public static void main(String[] args) {
        SccHeap.printList();

        System.out.printf("\n************** SccMalloc() *****************\n");
        long ptr16 = ALLOC(16);
        long ptr32 = ALLOC(32);
        long ptr48 = ALLOC(48);
        long ptr64 = ALLOC(64);
        long ptr80 = ALLOC(80);

        System.out.printf("\n************** SccFree() *****************\n");

        FREE(32, ptr32);
        FREE(64, ptr64);
        FREE(16, ptr16);
        FREE(48, ptr48);
        FREE(80, ptr80);
    }
}
