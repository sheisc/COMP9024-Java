// Java port of main.c
public class Main {
    // PrintVector(long) in C: printf("%ld ", ...)
    static void PrintLongVector(Vector<Long> pVec) {
        for (long i = 0; i < Vector.VectorSize(pVec); i++) {
            System.out.printf("%d ", Vector.VectorGet(pVec, i));
        }
        System.out.printf("\n");
    }

    // PrintVector(double) in C: printf("%f ", ...)
    static void PrintDoubleVector(Vector<Double> pVec) {
        for (long i = 0; i < Vector.VectorSize(pVec); i++) {
            System.out.printf("%f ", Vector.VectorGet(pVec, i));
        }
        System.out.printf("\n");
    }

    public static void main(String[] args) {
        // a vector of integers
        Vector<Long> pVec1 = Vector.CreateVector(Vector.LONG_INITIAL_VECTOR_SIZE);
        Vector.VectorAppend(pVec1, 10L);
        Vector.VectorAppend(pVec1, 20L);
        PrintLongVector(pVec1);
        Vector.ReleaseVector(pVec1);

        // a vector of doubles
        Vector<Double> pVec2 = Vector.CreateVector(Vector.DOUBLE_INITIAL_VECTOR_SIZE);
        Vector.VectorAppend(pVec2, 300.0);
        Vector.VectorAppend(pVec2, 3.14);
        PrintDoubleVector(pVec2);
        Vector.ReleaseVector(pVec2);
    }
}
