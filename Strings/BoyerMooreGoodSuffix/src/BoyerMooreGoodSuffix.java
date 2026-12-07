/**
 * Java port of BoyerMooreGoodSuffix.c
 */
public final class BoyerMooreGoodSuffix {

    private static long imgCount = 0;

    private BoyerMooreGoodSuffix() {
    }

    // C's assert() (always checked here, unlike Java's 'assert' which is disabled by default)
    private static void check(boolean cond, String expr) {
        if (!cond) {
            throw new AssertionError(expr);
        }
    }

    /*
        Only use longestBP[0 .. m-1].

        longestBP stands for the longest border position.
     */
    private static void preprocessLongestBP(long[] shiftTable,
                                            long[] longestBP,
                                            String pattern,
                                            long m) {

        int i = (int) m - 1;
        int j = (int) m;

        //longestBP[m-1] = m;
        longestBP[i] = j;

        while (i > 0) {
            check(j > i, "j > i");
            /*
                We already know longestBP[i] == j.
                Based on this, we want to calculate longestBP[i-1].
             */
            if (pattern.charAt(i - 1) == pattern.charAt(j - 1)) {
                // pattern[j-1 .. m-1] is the longest border of pattern[i-1 .. m-1]
                longestBP[i - 1] = j - 1;
                //
                i--;
                j--;
            } else {
                // Case 1 found
                if (shiftTable[j] == 0) {
                    /*
                        When a mismatch occurs at index (j-1),
                        shiftTable[j] will be used to skip characters in the Boyer-Moore algorithm.
                     */
                    shiftTable[j] = j - i;
                }
                //
                if (j != m) {
                    /*
                        Try the second longest border
                     */
                    j = (int) longestBP[j];
                } else {
                    // no shorter border than the empty string ""
                    longestBP[i - 1] = m;
                    i--;
                }
            }
        }
    }


    private static void preprocessCase2AndCase3(long[] shiftTable,
                                                long[] longestBP,
                                                String pattern,
                                                long m) {

        long j = longestBP[0];

        for (int k = 0; k <= m; k++) {
            if (shiftTable[k] == 0) {
                shiftTable[k] = j;
            }
            if (k < m && k == j) {
                // If we comment the following line, it will lead to unnecessary comparisons.
                j = longestBP[(int) j];
            }
        }
    }



    public static void boyerMooreGoodSuffix(String pattern, String text) {
        long i = 0;
        long j;
        long m = pattern.length();
        long n = text.length();

        check(m > 0 && n > 0, "m > 0 && n > 0");
        /*
            A border is a substring that is both a proper prefix and a proper suffix.

            longestBP[i]

                contains the index of the longest border of pattern[i .. m-1].
         */
        long[] longestBP = new long[(int) (m + 1)];
        /*
            shiftTable[i]

                contains the distance pattern will shift if mismatch occur at position i-1
         */
        long[] shiftTable = new long[(int) (m + 1)];

        for (j = 0; j < m + 1; j++) {
            shiftTable[(int) j] = 0;
            longestBP[(int) j] = 0;
        }

        preprocessLongestBP(shiftTable, longestBP, pattern, m);

        Array2Dot.arrayGenOneImage("BoyerMooreGoodSuffix", "images/BoyerMooreGoodSuffix", imgCount,
                                   shiftTable, longestBP, pattern, m, text, n,
                                   j, i);
        imgCount++;

        preprocessCase2AndCase3(shiftTable, longestBP, pattern, m);

        while (i <= n - m) {
            j = m - 1;

            Array2Dot.arrayGenOneImage("BoyerMooreGoodSuffix", "images/BoyerMooreGoodSuffix", imgCount,
                                       shiftTable, longestBP, pattern, m, text, n,
                                       j, i);
            imgCount++;

            while (j >= 0 && pattern.charAt((int) j) == text.charAt((int) (i + j))) {
                j--;

                Array2Dot.arrayGenOneImage("BoyerMooreGoodSuffix", "images/BoyerMooreGoodSuffix", imgCount,
                                           shiftTable, longestBP, pattern, m, text, n,
                                           j, i);
                imgCount++;
            }

            if (j < 0) {
                System.out.printf("%s found at index %d in %s\n", pattern, i, text);
                i += shiftTable[0];
            } else {
                i += shiftTable[(int) (j + 1)];
            }
        }
        // longestBP and shiftTable are reclaimed by the garbage collector (free() in C)
    }
}
