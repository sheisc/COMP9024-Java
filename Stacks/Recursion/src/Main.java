/****************************************************************************************
                Recursive functions and call stack

    1.  Observe the stack frames when calling a recursive function

    2.  Different versions/instances of the local variable 'n' in Factorial(n)

    3.  The Memory Layout of a Linux Process (userspace)

    JAVA PORT:
        The JVM does not expose the addresses of local variables.
        To observe the stack frames, each call of Factorial() allocates a frame on an
        EMULATED call stack (see Memory.java) and stores its parameter 'n' there.
        The printed addresses are fake, but each recursive call really gets its own
        instance of 'n' at a lower address, 0x30 bytes below the caller's.

                                                                    COMP9024

 ******************************************************************************************/

public class Main {
    // stack frame sizes (bytes) of the emulated functions
    static final int MAIN_FRAME_SIZE = 0x20;
    static final int FACTORIAL_FRAME_SIZE = 0x30;

    static long Factorial(long n) {
        long frame = Memory.enterFrame(FACTORIAL_FRAME_SIZE);
        // the parameter 'n' (at frame + 0x08) and the local variable 'result' (at frame + 0x18)
        long addrN = frame + 0x08;
        long addrResult = frame + 0x18;
        Memory.putLong(addrN, n);

        System.out.printf("Factorial(): n = %d, &n = %s\n", Memory.getLong(addrN), Memory.ptr(addrN));
        long ret;
        if (Memory.getLong(addrN) <= 1) {
            // the base case for the recursive function
            ret = 1;
        } else {
            Memory.putLong(addrResult, Factorial(Memory.getLong(addrN) - 1));
            Memory.putLong(addrResult, Memory.getLong(addrResult) * Memory.getLong(addrN));
            ret = Memory.getLong(addrResult);
        }
        Memory.leaveFrame(FACTORIAL_FRAME_SIZE);
        return ret;
    }

    public static void main(String[] args) {
        long frame = Memory.enterFrame(MAIN_FRAME_SIZE);
        long addrN = frame + 0x08;
        Memory.putLong(addrN, 4);
        long n = Memory.getLong(addrN);
        System.out.printf("main(): n = %d, &n = %s\n", n, Memory.ptr(addrN));

        long x = Factorial(n);

        System.out.printf("\nFactorial(%d) = %d\n", n, x);

        MemoryLayout.TestMemoryLayout();
        Memory.leaveFrame(MAIN_FRAME_SIZE);
    }
}
