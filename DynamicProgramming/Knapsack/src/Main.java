/*
    Java port of main.c (0/1 knapsack).
 */
public class Main {

    // typedef long (*KnapsackSolveFptrTy)(struct KnapsackInfo *pKnapsack, long n, long cap);
    @FunctionalInterface
    interface KnapsackSolveFptrTy {
        long solve(Knapsack.KnapsackInfo pKnapsack, long n, long cap);
    }

    // static local variable in C
    private static long imgCount = 0;

    private static void TestKnapsackSolver(long[] values, long[] weights, long n, long capacity,
                                           KnapsackSolveFptrTy knapsackSolve, long row, long col) {
        Knapsack.KnapsackInfo pKnapsack = Knapsack.CreateKnapsackInfo(values, weights, n, capacity);
        // query
        System.out.printf("\nKnapsack() = %d \n\n", knapsackSolve.solve(pKnapsack, row, col));
        Knapsack.PrintKnapsack(pKnapsack, row, col);

        Knapsack2Dot.KnapsackGenOneImage("Knapsack", "images/Knapsack", imgCount, pKnapsack, row, col);
        imgCount++;

        Knapsack.ReleaseKnapsackInfo(pKnapsack);
    }

    public static void main(String[] args) {
        // create a sub-directory 'images' (if it is not present) in the current directory
        Knapsack2Dot.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Knapsack2Dot.system("rm -f images/*.dot images/*.png");

        long[] values = {300, 200, 200, 500};
        long[] weights = {2, 1, 5, 3};

        // Subset sum
        // long[] values = {5, 7, 8, 9};
        // long[] weights = {5, 7, 8, 9};

        long n = values.length;
        long capacity = 10;
        // 0 <= row <= n, 0 <= col <= capacity
        long row = n;
        long col = capacity;

        // Bottom up
        TestKnapsackSolver(values, weights, n, capacity, Knapsack::SolveKnapsackTabulation, row, col);
        // Top down
        TestKnapsackSolver(values, weights, n, capacity, Knapsack::SolveKnapsackMem, row, col);
    }
}
