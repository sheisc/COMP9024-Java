/*
    Java port of Vector.h + Vector.c

    In C, a vector "template" is implemented with macros:
        #define Vector(type)        type##Vector
        VectorDeclaration(long);            // declarations of longVector, CreatelongVector(), ...
        VectorDefinition(long, 64);         // definitions, with INITIAL_VECTOR_SIZE 64
    The preprocessor generates one copy of the code for each type (compile-time polymorphism).

    In Java, the analogue is a generic class: Vector<T>.
        struct Vector(long)   -->  Vector<Long>
        struct Vector(double) -->  Vector<Double>
    The compiler type-checks Vector<T> once; only one copy of the code exists
    (type erasure), and primitive types (long, double) are boxed (Long, Double).
    INITIAL_VECTOR_SIZE becomes a parameter of CreateVector().

    The function names mirror the C macros:
        CreateVector(type)()          -->  Vector.CreateVector(INITIAL_VECTOR_SIZE)
        ReleaseVector(type)(pVec)     -->  Vector.ReleaseVector(pVec)
        VectorAdd(type)(pVec, i, x)   -->  Vector.VectorAdd(pVec, i, x)
        ...
 */
import java.util.Arrays;

public final class Vector<T> {
    private long capacity;
    private long count;
    private Object[] pItems;

    // the INITIAL_VECTOR_SIZE used in VectorDefinition(long, 64) and VectorDefinition(double, 32)
    public static final int LONG_INITIAL_VECTOR_SIZE = 64;
    public static final int DOUBLE_INITIAL_VECTOR_SIZE = 32;

    private Vector() {}

    public static <T> Vector<T> CreateVector(int INITIAL_VECTOR_SIZE) {
        Vector<T> pVec = new Vector<>();
        pVec.capacity = INITIAL_VECTOR_SIZE;
        pVec.count = 0;
        pVec.pItems = new Object[INITIAL_VECTOR_SIZE];
        return pVec;
    }

    // In Java, the garbage collector frees the memory
    public static <T> void ReleaseVector(Vector<T> pVec) {
        if (pVec != null) {
            pVec.pItems = null;
        }
    }

    private static <T> void VectorIncreaseCapacity(Vector<T> pVec) {
        // malloc() + memcpy() + free() in C
        pVec.pItems = Arrays.copyOf(pVec.pItems, (int) (pVec.capacity * 2));
        pVec.capacity *= 2;
    }

    public static <T> void VectorAdd(Vector<T> pVec, long index, T element) {
        assert index >= 0 && index <= pVec.count;
        if (pVec.capacity == pVec.count) {
            VectorIncreaseCapacity(pVec);
        }
        for (long i = pVec.count - 1; i >= index; i--) {
            pVec.pItems[(int) i + 1] = pVec.pItems[(int) i];
        }
        pVec.pItems[(int) index] = element;
        pVec.count++;
    }

    public static <T> void VectorAppend(Vector<T> pVec, T element) {
        VectorAdd(pVec, pVec.count, element);
    }

    @SuppressWarnings("unchecked")
    private T item(long index) {
        return (T) pItems[(int) index];
    }

    public static <T> T VectorRemove(Vector<T> pVec, long index) {
        assert index >= 0 && index < pVec.count;
        T element = pVec.item(index);
        for (long i = index + 1; i < pVec.count; i++) {
            pVec.pItems[(int) i - 1] = pVec.pItems[(int) i];
        }
        pVec.count--;
        pVec.pItems[(int) pVec.count] = null;
        return element;
    }

    public static <T> T VectorGet(Vector<T> pVec, long index) {
        assert index >= 0 && index < pVec.count;
        return pVec.item(index);
    }

    public static <T> T VectorSet(Vector<T> pVec, long index, T element) {
        assert index >= 0 && index < pVec.count;
        T old = pVec.item(index);
        pVec.pItems[(int) index] = element;
        return old;
    }

    public static <T> long VectorSize(Vector<T> pVec) {
        return pVec.count;
    }

    /*
        In C (#if 0 in Vector.h):
            struct BinaryTree { struct BinaryTree *left; struct BinaryTree *right; long key; };
            typedef struct BinaryTree *BinaryTreePtr;
            VectorDeclaration(BinaryTreePtr);
        In Java, no declaration is needed: Vector<BinaryTree> can be used directly.
     */
}
