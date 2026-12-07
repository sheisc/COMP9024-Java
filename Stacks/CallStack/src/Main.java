import java.util.Locale;

public class Main {
    public static void main(String[] args) {
        int a = 30;
        int b = 40;
        int c = 50;
        double d = 3.14;
        System.out.print(String.format(Locale.ROOT, "a = %d, b = %d, c = %d, d = %f \n", a, b, c, d));
        OurPrintf32.OurPrintf_V1("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);
        OurPrintf32.OurPrintf_V2("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);
        // emulated 32-bit call stack (ON_A_32_BIT_SYSTEM)
        OurPrintf32.callOurPrintf32_V3("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);
    }
}
