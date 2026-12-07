/**
 * Java port of KMP.c/KMP.h
 */
public final class KMP {

    private static long imgCount = 0;

    private KMP() {
    }

    // C's assert() (always checked here, unlike Java's 'assert' which is disabled by default)
    private static void check(boolean cond, String expr) {
        if (!cond) {
            throw new AssertionError(expr);
        }
    }

    /*
        LPPS: the Longest Proper Prefix (also a Suffix).

        lppsArr[i] is the length of the longest proper prefix of pattern[0..i]
        which is also a suffix of pattern[0..i].
     */
    private static void initLPPSArray(String pattern, long[] lppsArr, long m) {
        /*
            Base case:

                The empty string "" (with a length of 0) is the LPPS of pattern[0 .. 0].
         */
        lppsArr[0] = 0;

        int i = 1;
        int len = 0;
        while (i < m) {
            /*
                We have
                    lppsArr[i-1] == len

                pattern[0 .. len-1] == pattern[i-len .. i-1]
             */
            if (pattern.charAt(len) == pattern.charAt(i)) {
                /*
                    pattern[0 .. len] == pattern[i-len .. i]
                 */
                lppsArr[i] = len + 1;
                len++;
                i++;
            } else {
                if (len > 0) {
                    /*
                        Since lppsArr[i-1] == len,
                        pattern[0 .. len-1] is the LPPS of pattern[0 .. i-1].

                        Try a shorter proper prefix of pattern[0 .. i-1].
                     */
                    len = (int) lppsArr[len - 1];
                } else {
                    // no shorter one, only "" left.
                    check(len == 0, "len == 0");
                    lppsArr[i] = 0;
                    i++;
                }
            }
        }
    }


    /*
        Test whether pattern[0..j] is a LPPS of pattern[0..i].

        LPPS: the Longest Proper Prefix (also a Suffix)
     */
    private static boolean isLPPS(String pattern, int i, int j) {
        check(i > j, "i > j");
        for (int k = j; k >= 0; k--, i--) {
            if (pattern.charAt(i) != pattern.charAt(k)) {
                return false;
            }
        }
        return true;
    }

    /*
        Naive method in calculating the length of the longest proper prefix (also a suffix).
     */
    public static void initLPPSArrayV2(String pattern, long[] lppsArr, long m) {
        lppsArr[0] = 0;

        for (int i = 1; i < m; i++) {
            lppsArr[i] = 0;
            // Test each possible prefix:
            for (int j = i - 1; j >= 0; j--) {
                if (isLPPS(pattern, i, j)) {
                    // j+1 is the length of patter[0..j]
                    lppsArr[i] = j + 1;
                    break;
                }
            }
        }
    }


    /*
        Search the pattern in the text.
     */
    public static void kmpSearch(String pattern, String text) {
        long m = pattern.length();
        long n = text.length();
        check(m > 0 && n > 0, "m > 0 && n > 0");

        long[] lppsArr = new long[(int) m];

        initLPPSArray(pattern, lppsArr, m);

        long i = 0, j = 0;

        while (i < n) {
            Array2Dot.arrayGenOneImage("KMP", "images/KMP", imgCount,
                                       lppsArr, pattern, m, text, n,
                                       j, i);
            imgCount++;

            if (pattern.charAt((int) j) == text.charAt((int) i)) {
                i++;
                j++;
                if (j == m) {
                    Array2Dot.arrayGenOneImage("KMP", "images/KMP", imgCount,
                                               lppsArr, pattern, m, text, n,
                                               j, i);
                    imgCount++;

                    System.out.printf("%s found in %s at index %d\n", pattern, text, i - m);
                    j = lppsArr[(int) (m - 1)];
                }
            } else {
                if (j > 0) {
                    // try the second longest proper prefix (also a suffix)
                    j = lppsArr[(int) (j - 1)];
                } else {
                    check(j == 0, "j == 0");
                    i++;
                }
            }
        }
        // lppsArr is reclaimed by the garbage collector (free() in C)
    }
}
