/*
    Java port of AccessImage.c

    img[0][0], img[0][1], ..., img[0][2047],
    img[1][0], img[1][1], ..., img[1][2047],

    ...

    img[1023][0], ....         img[1023][2047]

    Note: in Java, int[ROWS][COLS] is an array of ROWS row arrays (each row is contiguous,
    but rows are separate objects), while in C it is one contiguous block.
    The cache effect (row by row is much faster than column by column) is the same.
 */
public class AccessImage {

    static final int ROWS = 1024;
    static final int COLS = 2048;

    static final int[][] img = new int[ROWS][COLS];

    /**********************************************************
        Time complexity:

            O(ROWS * COLS)

        Access the image column by column.  (Much slower)

           img[0][0], img[1][0], img[2][0], ...
     **********************************************************/
    static void F() {
        for (int col = 0; col < COLS; col++) {
            for (int row = 0; row < ROWS; row++) {
                img[row][col] = 0;
            }
        }
    }

    /************************************************************
        Time complexity:

            O(ROWS * COLS)

        Access the image row by row.   (Much faster)

            img[0][0], img[0][1], img[0][2],  ...
     ************************************************************/
    static void G() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                img[row][col] = 0;
            }
        }
    }

    // C: gettimeofday()
    static long get_time_in_us() {
        return System.nanoTime() / 1000;
    }

    // C: void Test(void (* func)(void), char *funcName)
    static void Test(Runnable func, String funcName) {
        long from, to;
        from = get_time_in_us();
        for (int i = 0; i < 1000; i++) {
            func.run();
        }
        to = get_time_in_us();
        System.out.printf("TimeNeeded in %s = %d us\n", funcName, to - from);
    }

    /**************************************************

    $ make
    $ ./AccessImage

    TimeNeeded in F() = ... us
    TimeNeeded in G() = ... us
     **************************************************/
    public static void main(String[] args) {
        Test(AccessImage::F, "F()");
        Test(AccessImage::G, "G()");
    }
}
