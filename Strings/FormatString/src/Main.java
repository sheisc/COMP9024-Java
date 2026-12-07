/**
 * main() of OurPrintf32.c
 */
public class Main {

    public static void main(String[] args) {
        int a = 30;
        int b = 40;
        int c = 50;
        double d = 3.14;
        System.out.printf("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);
        OurPrintf32.ourPrintfV1("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);
        OurPrintf32.ourPrintfV2("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);
        if (OurPrintf32.ON_A_32_BIT_SYSTEM) {
            OurPrintf32.ourPrintf32V3("a = %d, b = %d, c = %d, d = %f \n", a, b, c, d);
        }
    }
}
