import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Locale;

/*
    Java port of OurPrintf32.c.

    Java has no C-style variadic functions: "Object... args" is just syntactic sugar
    for an Object[] array created by the caller.  So:

      OurPrintf_V1()   walks the format string and fetches the "unnamed parameters" one by
                       one from args[] (the Java counterpart of va_start()/va_arg()).

      OurPrintf_V2()   passes the arguments on to String.format() (the counterpart of vprintf()).

      OurPrintf32_V3() EMULATES what happens on a 32-bit x86 system: Java cannot take the
                       address of a parameter, so we build a fake little-endian 32-bit call stack
                       in a java.nio.ByteBuffer (pushing the arguments from right to left, like
                       the cdecl calling convention), and then do the "pointer arithmetic" (ap)
                       on that emulated stack ourselves.
                       The stack addresses (e.g., 0xffffd000) are fake, chosen for illustration.
 */
public class OurPrintf32 {

    // 32-bit x86
    // static final boolean ON_A_32_BIT_SYSTEM = true;

    static void printf(String fmt, Object... args) {
        System.out.print(String.format(Locale.ROOT, fmt, args));
    }

    /*
        Use args[] to access the unnamed parameters of a variadic method in Java.

        (In C: va_start() and va_arg(), int printf(const char *format, ...);)
     */
    public static void OurPrintf_V1(String fmt, Object... ap) {
        int argIndex = 0;      // similar with va_start(ap, fmt);
        int i = 0;
        printf("OurPrintf_V1(): ");
        while (i < fmt.length()) {
            if (fmt.charAt(i) == '%') { // %: This is the leading sign that denotes the beginning of the format specifier
                i++;
                if (i < fmt.length() && fmt.charAt(i) == 'd') {
                    int val = (Integer) ap[argIndex++];   // similar with va_arg(ap, int)
                    printf("%d", val);
                    // flush the buffered data, for debugging
                    System.out.flush();
                    i++;
                }
                else if (i < fmt.length() && fmt.charAt(i) == 'f') {
                    double val = (Double) ap[argIndex++]; // similar with va_arg(ap, double)
                    printf("%f", val);
                    System.out.flush();
                    i++;
                }
                else {
                    //...
                }
            }
            else {  // regular character
                printf("%c", fmt.charAt(i));
                System.out.flush();
                i++;
            }
        }
        // similar with va_end(ap)
    }

    /*
        Pass the arguments to String.format()

        (In C: int vprintf(const char *format, va_list ap);)
     */
    public static void OurPrintf_V2(String fmt, Object... ap) {
        printf("OurPrintf_V2(): ");
        printf(fmt, ap);
    }

    /*
        Emulated 32-bit call stack (see the comment at the top of this file).
     */
    static final int STACK_SIZE = 256;
    // fake address of the highest byte of the emulated stack
    static final int STACK_TOP_ADDR = 0xffffd000;
    // fake address of the format string in the Global Data Area
    static final int FMT_ADDR = 0x0804a008;
    // fake return address in main()
    static final int RET_ADDR = 0x08049200;

    static final ByteBuffer stack =
        ByteBuffer.allocate(STACK_SIZE).order(ByteOrder.LITTLE_ENDIAN);
    // the emulated stack pointer (esp), an offset into stack; the stack grows downwards
    static int esp = STACK_SIZE;

    static int addrToOffset(int addr) {
        return STACK_SIZE - (STACK_TOP_ADDR - addr);
    }

    static int offsetToAddr(int off) {
        return STACK_TOP_ADDR - (STACK_SIZE - off);
    }

    static void pushInt(int x) {
        esp -= Integer.BYTES;
        stack.putInt(esp, x);
    }

    static void pushDouble(double x) {
        esp -= Double.BYTES;
        stack.putDouble(esp, x);
    }

    /*
        What the caller main() does on a 32-bit system for
            OurPrintf32_V3("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);

        The arguments are pushed from right to left, then the return address.
     */
    public static void callOurPrintf32_V3(String fmt, int a, int b, int c, double d) {
        int savedEsp = esp;
        pushDouble(d);
        pushInt(c);
        pushInt(b);
        pushInt(a);
        pushInt(FMT_ADDR);       // fmt
        int addrOfFmt = offsetToAddr(esp);
        pushInt(RET_ADDR);       // return address
        OurPrintf32_V3(fmt, addrOfFmt);
        esp = savedEsp;          // the caller cleans up the arguments (cdecl)
    }

    /*
        In OurPrintf32_V3(), we do the pointer arithmetic by ourselves on an (emulated) 32-bit system.
        It is not portable.
        But it can help us get a big picture of what is going on under the hood.

        In C, &fmt is the address of the parameter fmt on the call stack;
        here it is passed explicitly as addrOfFmt (Java cannot take addresses).
     */
    static void OurPrintf32_V3(String fmt, int addrOfFmt) {
        int ap;                                     // similar with but not necessarily equal to 'va_list ap';
        ap = addrOfFmt + Integer.BYTES;             // similar with va_start(ap, fmt);  sizeof(char *) == 4
        int i = 0;
        printf("OurPrintf_V3(): ");
        // Now ap points to the unnamed parameters.
        while (i < fmt.length()) {
            if (fmt.charAt(i) == '%') { // %: This is the leading sign that denotes the beginning of the format specifier
                i++;
                if (i < fmt.length() && fmt.charAt(i) == 'd') {
                    int ival = stack.getInt(addrToOffset(ap));         // similar with va_arg(ap, int)
                    ap += Integer.BYTES;

                    printf("%d", ival);
                    // flush the buffered data, for debugging
                    System.out.flush();
                    i++;
                }
                else if (i < fmt.length() && fmt.charAt(i) == 'f') {
                    double fval = stack.getDouble(addrToOffset(ap));   // similar with va_arg(ap, double)
                    ap += Double.BYTES;
                    printf("%f", fval);
                    System.out.flush();
                    i++;
                }
                else {
                    //...
                }
            }
            else {  // regular character
                printf("%c", fmt.charAt(i));
                System.out.flush();
                i++;
            }
        }
        ap = 0;                                     // similar with va_end(ap)
    }
}
