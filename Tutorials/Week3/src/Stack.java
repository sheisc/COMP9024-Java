/*
    Java port of Stack.c / Stack.h: an array-based stack.

    STACK_ITEM_T is long (typedef long STACK_ITEM_T in Stack.h).
    In Java, the items live in a long[] array allocated in the heap by 'new';
    there is no free(): unused arrays are reclaimed by the garbage collector.
 */
public class Stack {
    // number of items, not in bytes
    static final int INITIAL_STACK_SIZE = 64;

    // the top position when a stack is empty
    static final int TOP_POS_FOR_EMPTY_STACK = -1;

    // The type defintion of our Stack
    // the current capacity size of a stack, in the number of items, not in bytes
    long size;
    // the stack top position
    long top;
    // pItems refers to an array dynamically allocated in heap
    long[] pItems;

    // Test whether the stack is full
    static boolean StackIsFull(Stack pStack) {
        return pStack.top == pStack.size - 1;
    }

    // Test whether the stack is empty
    static boolean StackIsEmpty(Stack pStack) {
        return pStack.top == TOP_POS_FOR_EMPTY_STACK;
    }

    // Create a stack
    static Stack CreateStack() {
        Stack pStack = new Stack();
        long[] pItems = new long[INITIAL_STACK_SIZE];

        pStack.size = INITIAL_STACK_SIZE;
        pStack.top = TOP_POS_FOR_EMPTY_STACK;
        pStack.pItems = pItems;

        return pStack;
    }

    // Release the heap space (nothing to do in Java; kept to mirror the C API)
    static void ReleaseStack(Stack pStack) {
        if (pStack != null) {
            pStack.pItems = null;
        }
    }

    // Push an item onto/at the top of the stack
    static void StackPush(Stack pStack, long item) {
        if (StackIsFull(pStack)) {
            /*
                Please complete the following code in Q1-Q5.

                Q1. call malloc() to allocate enough bytes of heap memory,
                    and save the return value in a pointer variable named as newItems
                    (Java: use 'new long[...]' and save the array reference in a variable named newItems)

                Q2. call memcpy() to copy the items pointed to by pStack->pItems
                    to the heap memory pointed to by newItems
                    (Java: copy the items in pStack.pItems to newItems, e.g., with System.arraycopy())

                    For help, please type 'man memcpy' in the command line.

                    $ man memcpy

                Q3. call free() to release the unused heap memory
                    (Java: there is no free(); the garbage collector reclaims unreachable arrays,
                     so you could write a comment here)
                Q4. double the capacity size of the stack
                Q5. let pStack->pItems point to the heap space allocated in Q1

                You need to echo these questions in our weekly Quiz.
                Our tutors will NOT answer these questions in the tutorial.

                To test the code you have completed, you can set INITIAL_STACK_SIZE to be 2 (line 10 in Stack.java)
             */

            // Double the capacity of the stack

            // Q1. ___________________
            // assert(newItems);
            // Q2. ___________________
            // Q3. ___________________
            // Q4. ___________________
            // Q5. ___________________
        }

        // Now the stack is not full. Let us do the push operation.
        pStack.top++;
        pStack.pItems[(int) pStack.top] = item;
    }

    // Pop the top item from the stack
    static long StackPop(Stack pStack) {
        assert !StackIsEmpty(pStack);

        long item = pStack.pItems[(int) pStack.top];
        pStack.top--;

        return item;
    }

    // Peek the top item without popping
    static long StackPeek(Stack pStack) {
        assert !StackIsEmpty(pStack);

        long item = pStack.pItems[(int) pStack.top];
        return item;
    }
}
