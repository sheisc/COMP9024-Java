import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

/**
 * Java port of OurPrintf32.c
 *
 * Java has no C-style variadic functions (va_list/va_start/va_arg) and no pointers.
 *
 *  - OurPrintf_V1(): Java varargs (Object... args) are used; an index into args[] plays the role
 *    of va_list, and "args[ap++]" plays the role of va_arg(ap, type).
 *  - OurPrintf_V2(): String.format()/System.out.printf() plays the role of vprintf().
 *  - OurPrintf32_V3(): EMULATED. The 32-bit x86 memory (a small global data area holding the
 *    format string, and the call stack) is emulated with a little-endian java.nio.ByteBuffer
 *    addressed by fake 32-bit addresses. The emulated caller pushes the arguments from right to
 *    left (cdecl: int = 4 bytes, double = 8 bytes, char * = 4 bytes) and a fake return address,
 *    then OurPrintf32_V3() does the pointer arithmetic by itself (ap = &fmt + sizeof(char *)).
 */
public final class OurPrintf32 {

    // 32-bit x86
    // In C, it is defined by the Makefile (-D ON_A_32_BIT_SYSTEM -m32).
    // As the 32-bit memory is emulated in Java, it is always available here.
    public static final boolean ON_A_32_BIT_SYSTEM = true;

    private OurPrintf32() {
    }

    /*
        Use va_start() and va_arg() to access the unnamed parameters of a variadic function in C.

        int printf(const char *format, ...);
     */
    public static void ourPrintfV1(String fmt, Object... args) {
        int ap = 0;                     // va_start(ap, fmt);
        int pos = 0;
        System.out.printf("OurPrintf_V1(): ");
        while (pos < fmt.length()) {
            if (fmt.charAt(pos) == '%') { // %: This is the leading sign that denotes the beginning of the format specifier
                pos++;
                char spec = pos < fmt.length() ? fmt.charAt(pos) : '\0';
                if (spec == 'd') {
                    int val = (Integer) args[ap++];      // va_arg(ap, int)
                    System.out.printf("%d", val);
                    // flush the buffered data, for debugging
                    System.out.flush();
                    pos++;
                }
                else if (spec == 'f') {
                    double val = (Double) args[ap++];    // va_arg(ap, double)
                    System.out.printf("%f", val);
                    System.out.flush();
                    pos++;
                }
                else {
                    //...
                }
            }
            else {  // regular character
                System.out.printf("%c", fmt.charAt(pos));
                System.out.flush();
                pos++;
            }
        }
        // va_end(ap);
    }


    /*
        Pass a va_list to vprintf()

            int vprintf(const char *format, va_list ap);

     */
    public static void ourPrintfV2(String fmt, Object... args) {
        System.out.printf("OurPrintf_V2(): ");
        System.out.printf(fmt, args);
    }

    ///////////////////////////// Emulated 32-bit memory /////////////////////////////////////

    // sizeof(char *), sizeof(int) and sizeof(double) on a 32-bit x86 system
    private static final int SIZEOF_PTR = 4;
    private static final int SIZEOF_INT = 4;
    private static final int SIZEOF_DOUBLE = 8;

    // fake addresses of the emulated memory [MEM_BASE, MEM_BASE + MEM_SIZE)
    private static final int MEM_BASE = 0x0804A000;
    private static final int MEM_SIZE = 4096;
    // the global data area starts at the low address
    private static final int DATA_START = MEM_BASE;
    // the call stack grows downwards from the high address
    private static final int STACK_TOP = MEM_BASE + MEM_SIZE;
    // a fake return address (somewhere in main())
    private static final int FAKE_RET_ADDR = 0x08049200;

    private static final ByteBuffer memory = ByteBuffer.allocate(MEM_SIZE).order(ByteOrder.LITTLE_ENDIAN);
    private static int dataTop = DATA_START;
    // the emulated stack pointer (esp)
    private static int esp = STACK_TOP;

    private static int off(int addr) {
        return addr - MEM_BASE;
    }

    // *((char *) addr)
    private static byte loadChar(int addr) {
        return memory.get(off(addr));
    }

    // *((int *) addr)
    private static int loadInt(int addr) {
        return memory.getInt(off(addr));
    }

    // *((double *) addr)
    private static double loadDouble(int addr) {
        return memory.getDouble(off(addr));
    }

    // Put a string literal (with its '\0') into the global data area and return its address.
    private static int stringLiteral(String s) {
        byte[] bytes = s.getBytes(StandardCharsets.US_ASCII);
        int addr = dataTop;
        for (int i = 0; i < bytes.length; i++) {
            memory.put(off(addr + i), bytes[i]);
        }
        memory.put(off(addr + bytes.length), (byte) 0);
        dataTop += bytes.length + 1;
        return addr;
    }

    private static void pushInt(int val) {
        esp -= SIZEOF_INT;
        memory.putInt(off(esp), val);
    }

    private static void pushDouble(double val) {
        esp -= SIZEOF_DOUBLE;
        memory.putDouble(off(esp), val);
    }

    /*
        Emulates what the caller (main) does for the call

            OurPrintf32_V3(fmt, args...);

        on a 32-bit x86 system (C calling convention):
        arguments are pushed onto the call stack from right to left,
        then 'call' pushes the return address.
        After the call, the caller cleans up the call stack.
     */
    public static void ourPrintf32V3(String fmt, Object... args) {
        int savedEsp = esp;
        int fmtAddr = stringLiteral(fmt);
        for (int k = args.length - 1; k >= 0; k--) {
            if (args[k] instanceof Integer v) {
                pushInt(v);
            } else if (args[k] instanceof Double v) {
                pushDouble(v);
            } else {
                throw new IllegalArgumentException("only int and double are supported");
            }
        }
        pushInt(fmtAddr);               // char *fmt
        int addrOfFmt = esp;            // &fmt
        pushInt(FAKE_RET_ADDR);         // return address

        ourPrintf32V3Body(addrOfFmt);

        esp = savedEsp;                 // the caller cleans up the call stack
    }

    /*
        In OurPrintf32_V3(), we do the pointer arithmetic by ourselves on a 32-bit system.
        It is not portable.
        But it can help us get a big picture of what is going on under the hood.

        addrOfFmt is &fmt, i.e., the (emulated) address of the parameter 'fmt' on the call stack.
     */
    private static void ourPrintf32V3Body(int addrOfFmt) {
        int fmt = loadInt(addrOfFmt);               // char *fmt
        int ap;                                     // similar with but not necessarily equal to 'va_list ap';
        ap = addrOfFmt + SIZEOF_PTR;                // similar with va_start(ap, fmt);
        System.out.printf("OurPrintf_V3(): ");
        // Now ap points to the unnamed parameters.
        while (loadChar(fmt) != 0) {
            if (loadChar(fmt) == '%') { // %: This is the leading sign that denotes the beginning of the format specifier
                fmt++;
                if (loadChar(fmt) == 'd') {
                    int ival = loadInt(ap);          // similar with va_arg(ap, int)
                    ap += SIZEOF_INT;

                    System.out.printf("%d", ival);
                    // flush the buffered data, for debugging
                    System.out.flush();
                    fmt++;
                }
                else if (loadChar(fmt) == 'f') {
                    double fval = loadDouble(ap);    // similar with va_arg(ap, double)
                    ap += SIZEOF_DOUBLE;
                    System.out.printf("%f", fval);
                    System.out.flush();
                    fmt++;
                }
                else {
                    //...
                }
            }
            else {  // regular character
                System.out.printf("%c", (char) loadChar(fmt));
                System.out.flush();
                fmt++;
            }
        }
        ap = 0;                                     // similar with va_end(ap)
    }
}
