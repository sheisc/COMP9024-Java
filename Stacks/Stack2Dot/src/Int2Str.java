public class Int2Str {
    /*
        Print the prefix

        0x
            hex  
        0b 
            bin  
        0o
            oct
     */
    private static void PrintPrefix(long base) {
        if (base != 10) {
            switch ((int) base) {
            case 2:  // 0b
                System.out.printf("0b");
                break;
            case 8:  // 0o
                System.out.printf("0o");
                break;
            case 16: // 0x
                System.out.printf("0x");
                break;
            default:
                break;
            }
        }
    }

    private static long imgCount = 0;

    /*
        Print the hexadecimal/decimal/octal/binary representation (specified by base) of an integer x.

        @x
            the integer to be printed
        @base
            2, 8, 10, 16


        Similar with the following python code.

            $ python3

            >>> x = 20249024

            >>> hex(x)
            '0x134f9c0'

            >>> oct(x)
            '0o115174700'

            >>> bin(x)
            '0b1001101001111100111000000'
     */
    public static void PrintInteger(long x, int base) {
        Stack pStack = Stack.CreateStack();
        int r;

        x = (x >= 0 ? x : -x);
        base = (base >= 0 ? base: -base);

        System.out.printf("------------- x = %d, base = %d -------------\n\n", x, base);

        Stack.StackGenOneImage(pStack, "Stack", "images/Stack", imgCount);
        imgCount++;
        // push the remainders onto the stack
        while (x != 0) {
            r = (int) (x % base);
            x = x / base;
            System.out.printf("push %d\n", r);
            Stack.StackPush(pStack, r);
            //
            Stack.StackGenOneImage(pStack, "Stack", "images/Stack", imgCount);
            imgCount++;
        }  

        System.out.printf("\n\nAfter popping (First In Last Out):\n\n");
        PrintPrefix(base);
        // output the remainders in the FILO order
        while (!Stack.StackIsEmpty(pStack)) {
            r = (int) Stack.StackPop(pStack);
            Stack.StackGenOneImage(pStack, "Stack", "images/Stack", imgCount);
            imgCount++;

            // see https://www.asciitable.com/
            if (r <= 9) {
                // 1 --> '1' (0x31, 49); ...
                // 1 + 48 == 49
                System.out.printf("%c", r + 48);
            } else if (r <= 15) {
                // 10 --> 'A' (0x41, 65);  11 --> 'B', ...
                // 10 + 55 == 65
                System.out.printf("%c", r + 55);
            } else {
                // unknown base
                System.out.printf("?");
            }
        }
        Stack.ReleaseStack(pStack);
        System.out.printf("\n");
    }
}
