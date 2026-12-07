import java.security.SecureRandom;

/*
    Java port of ASLR.c

        int year = 2024;
        printf("&year == %p \n", &year);

    Java cannot take the address of a local variable.
    This program EMULATES what Address Space Layout Randomization (ASLR) does to the call stack
    on x86-64 Linux: the stack top is placed at a random (page-aligned) address below 0x7fff_ffff_f000
    on each run, so the (FAKE) address of 'year' differs from run to run, e.g., 0x7ffebbe95bd4.
 */
public class ASLR {
    public static void main(String[] args) {
        int year = 2024;
        // a random stack top (like the kernel does when ASLR is enabled), page-aligned
        long stackTop = 0x7ffffffff000L - ((new SecureRandom().nextLong() & 0x3fffffL) << 12);
        // the fake offset of 'year' below the stack top
        long addrOfYear = stackTop - 0x1000 + 0x1d4;
        System.out.printf("&year == 0x%x \n", addrOfYear);
        if (year != 2024) {
            System.out.println("unreachable");
        }
    }
}
