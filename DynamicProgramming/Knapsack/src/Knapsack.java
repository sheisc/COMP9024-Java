import java.util.Arrays;

/*
    Java port of Knapsack.c / Knapsack.h (0/1 knapsack).

    The C macros DpTableElement(), DpTableElementVisited(), ItemValue() and ItemWeight()
    become small static getter/setter methods.
 */
public class Knapsack {

    public static final long KNAPSACK_INVALID_VALUE = -1;

    public static final class KnapsackInfo {
        long[] values;
        long[] weights;
        long numOfItems;
        long capacity;
        long[] dpTable;
        // for visualizing the algorithm
        int[] visited;
    }

    // DpTableElement(pKnapsack, i, j)
    static long DpTableElement(KnapsackInfo pKnapsack, long i, long j) {
        return pKnapsack.dpTable[(int) (i * (pKnapsack.capacity + 1) + j)];
    }

    static void SetDpTableElement(KnapsackInfo pKnapsack, long i, long j, long val) {
        pKnapsack.dpTable[(int) (i * (pKnapsack.capacity + 1) + j)] = val;
    }

    // DpTableElementVisited(pKnapsack, i, j)
    static int DpTableElementVisited(KnapsackInfo pKnapsack, long i, long j) {
        return pKnapsack.visited[(int) (i * (pKnapsack.capacity + 1) + j)];
    }

    static void SetDpTableElementVisited(KnapsackInfo pKnapsack, long i, long j, int val) {
        pKnapsack.visited[(int) (i * (pKnapsack.capacity + 1) + j)] = val;
    }

    // r is the row number in the dpTable, from 0 to n
    static long ItemValue(KnapsackInfo pKnapsack, long r) {
        return pKnapsack.values[(int) (r - 1)];
    }

    // r is the row number in the dpTable, from 0 to n
    static long ItemWeight(KnapsackInfo pKnapsack, long r) {
        return pKnapsack.weights[(int) (r - 1)];
    }

    // static long imgCount = 0;

    /*
        The parameter 'count' represents the current index for appending an item in choices[].
     */
    private static void VisitChoiceDag(KnapsackInfo pKnapsack, long row, long col, long[] choices, long count) {
        if (row == 0) {
            // leaf node
            System.out.printf("Choices: ");
            for (long i = 0; i < count; i++) {
                System.out.printf("%d ", choices[(int) i]);
            }
            System.out.printf("\n");
            return;
        } else {
            if (col < ItemWeight(pKnapsack, row)) {
                //DpTableElement(pKnapsack, row, col) = DpTableElement(pKnapsack, row - 1, col);
                if (DpTableElement(pKnapsack, row - 1, col) > 0) {
                    VisitChoiceDag(pKnapsack, row - 1, col, choices, count);
                }
            } else {
                long k = col - ItemWeight(pKnapsack, row);
                long included = ItemValue(pKnapsack, row) + DpTableElement(pKnapsack, row - 1, k);
                long excluded = DpTableElement(pKnapsack, row - 1, col);
                // count + 1: the item is included;  (row, col) --> (row - 1, k)
                if (included >= excluded && included > 0) {
                    choices[(int) count] = row;
                    VisitChoiceDag(pKnapsack, row - 1, k, choices, count + 1);
                }
                // count: the item is excluded; (row, col) --> (row - 1, col)
                if (included <= excluded && excluded > 0) {
                    VisitChoiceDag(pKnapsack, row - 1, col, choices, count);
                }
            }
        }
    }

    private static void PrintAllChoices(KnapsackInfo pKnapsack, long row, long col) {
        long n = pKnapsack.numOfItems;
        long[] choices = new long[(int) (n + 1)];
        VisitChoiceDag(pKnapsack, row, col, choices, 0);
    }

    public static KnapsackInfo CreateKnapsackInfo(long[] values, long[] weights, long numbOfItems, long capacity) {
        KnapsackInfo pKnapsack = new KnapsackInfo();
        long[] dpTable = new long[(int) ((numbOfItems + 1) * (capacity + 1))];

        pKnapsack.values = Arrays.copyOf(values, (int) numbOfItems);

        pKnapsack.weights = Arrays.copyOf(weights, (int) numbOfItems);

        pKnapsack.visited = new int[(int) ((numbOfItems + 1) * (capacity + 1))];

        pKnapsack.numOfItems = numbOfItems;
        pKnapsack.capacity = capacity;
        pKnapsack.dpTable = dpTable;

        for (long i = 0; i <= numbOfItems; i++) {
            for (long j = 0; j <= capacity; j++) {
                SetDpTableElement(pKnapsack, i, j, KNAPSACK_INVALID_VALUE);
                SetDpTableElementVisited(pKnapsack, i, j, 0);
            }
        }
        return pKnapsack;
    }

    public static void PrintKnapsack(KnapsackInfo pKnapsack, long row, long col) {
        System.out.printf("%9s%9s%9s", "weights", "values", "item");
        for (long j = 0; j <= pKnapsack.capacity; j++) {
            System.out.printf("%9d", j);
        }
        System.out.printf("\n");

        for (long i = 0; i <= pKnapsack.numOfItems; i++) {
            if (i != 0) {
                System.out.printf("%9d%9d%9d", ItemWeight(pKnapsack, i), ItemValue(pKnapsack, i), i);
            } else {
                System.out.printf("%9s%9s%9s", " ", " ", " ");
            }
            for (long j = 0; j <= pKnapsack.capacity; j++) {
                System.out.printf("%9d", DpTableElement(pKnapsack, i, j));
            }
            System.out.printf("\n");
        }
        System.out.printf("\n");

        PrintAllChoices(pKnapsack, row, col);
    }

    // Java is garbage-collected: just drop the references (kept for mapping to the C code)
    public static void ReleaseKnapsackInfo(KnapsackInfo pKnapsack) {
        if (pKnapsack != null) {
            pKnapsack.dpTable = null;
            pKnapsack.weights = null;
            pKnapsack.values = null;
            pKnapsack.visited = null;
        }
    }

    private static long GetMax(long a, long b) {
        return (a > b) ? a : b;
    }

    public static long SolveKnapsackNoMem(KnapsackInfo pKnapsack, long n, long cap) {
        if (n == 0 || cap == 0) {
            return 0;
        } else if (ItemWeight(pKnapsack, n) > cap) {
            return SolveKnapsackNoMem(pKnapsack, n - 1, cap);
        } else {
            long value = ItemValue(pKnapsack, n);
            long weight = ItemWeight(pKnapsack, n);
            long included = value + SolveKnapsackNoMem(pKnapsack, n - 1, cap - weight);
            long excluded = SolveKnapsackNoMem(pKnapsack, n - 1, cap);
            return GetMax(included, excluded);
        }
    }

    /*
        Top-down.

        Memorize the solutions for the solved sub-problems.
     */
    public static long SolveKnapsackMem(KnapsackInfo pKnapsack, long n, long cap) {
        assert (n >= 0 && n <= pKnapsack.numOfItems && cap >= 0 && cap <= pKnapsack.capacity);

        if (DpTableElement(pKnapsack, n, cap) != KNAPSACK_INVALID_VALUE) {
            return DpTableElement(pKnapsack, n, cap);
        }

        if (n == 0 || cap == 0) {
            SetDpTableElement(pKnapsack, n, cap, 0);
        } else if (ItemWeight(pKnapsack, n) > cap) {
            SetDpTableElement(pKnapsack, n, cap, SolveKnapsackMem(pKnapsack, n - 1, cap));
        } else {
            long k = cap - ItemWeight(pKnapsack, n);
            long included = ItemValue(pKnapsack, n) + SolveKnapsackMem(pKnapsack, n - 1, k);
            long excluded = SolveKnapsackMem(pKnapsack, n - 1, cap);
            SetDpTableElement(pKnapsack, n, cap, GetMax(included, excluded));
        }
        return DpTableElement(pKnapsack, n, cap);
    }

    /*
        Bottom-up.
     */
    public static long SolveKnapsackTabulation(KnapsackInfo pKnapsack, long n, long cap) {
        assert (n >= 0 && n <= pKnapsack.numOfItems && cap >= 0 && cap <= pKnapsack.capacity);

        if (DpTableElement(pKnapsack, n, cap) != KNAPSACK_INVALID_VALUE) {
            return DpTableElement(pKnapsack, n, cap);
        }

        // row 0
        for (long col = 0; col <= pKnapsack.capacity; col++) {
            SetDpTableElement(pKnapsack, 0, col, 0);
        }
        // col 0
        for (long row = 0; row <= pKnapsack.numOfItems; row++) {
            SetDpTableElement(pKnapsack, row, 0, 0);
        }
        // other rows
        for (long row = 1; row <= pKnapsack.numOfItems; row++) {
            for (long col = 1; col <= pKnapsack.capacity; col++) {
                if (col < ItemWeight(pKnapsack, row)) {
                    SetDpTableElement(pKnapsack, row, col, DpTableElement(pKnapsack, row - 1, col));
                } else {
                    long k = col - ItemWeight(pKnapsack, row);
                    long included = ItemValue(pKnapsack, row) + DpTableElement(pKnapsack, row - 1, k);
                    long excluded = DpTableElement(pKnapsack, row - 1, col);
                    SetDpTableElement(pKnapsack, row, col, GetMax(included, excluded));
                }
            }
        }
        return DpTableElement(pKnapsack, n, cap);
    }
}
