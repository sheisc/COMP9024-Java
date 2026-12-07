/**
 * Java port of BoyerMooreBadChar.c
 */
public final class BoyerMooreBadChar {

    private static long imgCount = 0;

    private static final long[] lastOccurrences = new long[BoyerMoore.NUM_OF_CHARS];

    private BoyerMooreBadChar() {
    }

    /*
        A bad char is a character in the text which has caused a mismatch
        at the current position.
     */

    private static void initLastOccurrences(String pattern, long m, long[] lastOccurrences) {
        for (int i = 0; i < BoyerMoore.NUM_OF_CHARS; i++) {
            lastOccurrences[i] = -1;
        }

        for (long i = 0; i < m; i++) {
            // like C's (unsigned char): keep the low 8 bits
            int val = pattern.charAt((int) i) & 0xFF;
            // save the last occurrence of a character in the pattern
            lastOccurrences[val] = i;
        }
    }

    public static void boyerMooreBadChar(String pattern, String text) {
        long n = text.length();
        long m = pattern.length();
        // index i for traversing the text
        long i = 0;
        char badChar = 0;
        long shiftVal = 0;

        // assert(m > 0 && n > 0) in C (always checked, unlike Java's 'assert')
        if (!(m > 0 && n > 0)) {
            throw new AssertionError("m > 0 && n > 0");
        }

        initLastOccurrences(pattern, m, lastOccurrences);

        while (i <= (n - m)) {
            // index j for traversing the pattern from right to left
            long j = m - 1;

            Array2Dot.arrayGenOneImage("BoyerMooreBadChar", "images/BoyerMooreBadChar", imgCount,
                                       lastOccurrences, pattern, m, text, n,
                                       j, i);
            imgCount++;

            while (j >= 0 && pattern.charAt((int) j) == text.charAt((int) (i + j))) {
                j--;
                Array2Dot.arrayGenOneImage("BoyerMooreBadChar", "images/BoyerMooreBadChar", imgCount,
                                           lastOccurrences, pattern, m, text, n,
                                           j, i);
                imgCount++;
            }

            if (j < 0) {
                // Found one
                System.out.printf("%s found at index %d in %s\n", pattern, i, text);
                if (i + m < n) {
                    // make sure text[i+m] is a legal memory access, not out-of-bound.
                    badChar = text.charAt((int) (i + m));
                    int val = badChar & 0xFF;
                    shiftVal = m - lastOccurrences[val];
                    i += shiftVal;
                } else {
                    i += 1;
                }
            } else {
                badChar = text.charAt((int) (i + j));
                int val = badChar & 0xFF;
                long lastIndex = lastOccurrences[val];
                if (j > lastIndex) {
                    /*
                    (1)
                        The last occurrence of the badChar b is on the left side of pattern[j]
                        in the pattern.


                                            j
                        pattern:      . b . a . . .

                           text:  . . . . . b . . .
                                      i

                    (2) lastIndex == -1

                        the badChar b does not exist in the pattern.
                     */
                    shiftVal = j - lastIndex;
                    i += shiftVal;
                } else {
                    /*
                        The last occurrence of the badChar b is NOT ot on the left side of pattern[j]
                        in the pattern.

                                            j
                        pattern:      . . . a . . b . .

                           text:  . . . . . b . . b . .
                                      i
                     */
                    i += 1;
                }
            }
        }
    }
}
