import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;

/*
    A stack based on a dynamically-allocated array (STACK_ITEM_T is long).

    The C function names (CreateStack(), StackPush(pStack, item), ...) are kept as static methods.

    JAVA PORT NOTE:
        The dot files of the C version use the addresses of the array elements
        (pStack->pItems + cur) as node names.  Java has no pointers, so each array
        gets a FAKE base address (itemsAddr, from a simple emulated heap allocator)
        when it is allocated; the address of pItems[i] is itemsAddr + i * sizeof(long).
 */
public class Stack {
    // number of items, not in bytes
    static final int INITIAL_STACK_SIZE = 64;

    // the top position when a stack is empty
    static final int TOP_POS_FOR_EMPTY_STACK = -1;

    // sizeof(STACK_ITEM_T)
    static final int SIZEOF_STACK_ITEM_T = Long.BYTES;

    // the current capacity size of a stack, in the number of items, not in bytes
    long size;
    // the stack top position
    long top;
    // pItems refers to an array dynamically allocated in heap
    long[] pItems;
    // the fake address of pItems[0] (used in the dot files only)
    long itemsAddr;

    ////////////// a tiny emulated heap allocator, giving fake addresses (see above) ////////////
    private static long nextFakeHeapAddr = 0x5555555592c0L;

    static long FakeMalloc(long nBytes) {
        long addr = nextFakeHeapAddr;
        nextFakeHeapAddr += (nBytes + 16 + 15) & ~15L;
        return addr;
    }
    ////////////////////////////////////////////////////////////////////////////////////////////

    // Test whether the stack is full
    private static boolean StackIsFull(Stack pStack) {
        return pStack.top == pStack.size - 1;
    }

    // Test whether the stack is empty
    public static boolean StackIsEmpty(Stack pStack) {
        return pStack.top == TOP_POS_FOR_EMPTY_STACK;
    }

    // Create a stack
    public static Stack CreateStack() {
        Stack pStack = new Stack();
        long[] pItems = new long[INITIAL_STACK_SIZE];

        pStack.size = INITIAL_STACK_SIZE;
        pStack.top = TOP_POS_FOR_EMPTY_STACK;
        pStack.pItems = pItems;
        pStack.itemsAddr = FakeMalloc((long) SIZEOF_STACK_ITEM_T * INITIAL_STACK_SIZE);

        return pStack;
    }

    // Release the heap space (In Java, the garbage collector reclaims unreachable objects)
    public static void ReleaseStack(Stack pStack) {
        if (pStack != null) {
            pStack.pItems = null;
        }
    }

    // Push an item onto/at the top of the stack 
    public static void StackPush(Stack pStack, long item) {
        if (StackIsFull(pStack)) {
            /*
                Please complete the following code in Q1-Q5.

                Q1. use 'new long[...]' to allocate a big enough array in heap memory,
                    and save it in a variable named as newItems
                    (also give it a fake address by calling FakeMalloc(), for the dot files)

                Q2. call System.arraycopy() to copy the items in pStack.pItems 
                    to the array newItems

                    (In C: memcpy().  For help, please type 'man memcpy' in the command line.

                    $ man memcpy)
                 
                Q3. release the unused heap memory
                    (In C: call free(). In Java, there is no free(); the garbage collector reclaims an
                     array once it is no longer referenced. Think about when the old array becomes garbage.)
                Q4. double the capacity size of the stack
                Q5. let pStack.pItems refer to the array allocated in Q1 (and update pStack.itemsAddr)

                You need to echo these questions in our weekly Quiz.
                Our tutors will NOT answer these questions in the tutorial.

                To test the code you have completed, you can set INITIAL_STACK_SIZE to be 2 (line 20 in Stack.java)
             */
        
            // Double the capacity of the stack        
            
            // Q1. ___________________
            // assert newItems != null;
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
    public static long StackPop(Stack pStack) {
        assert !StackIsEmpty(pStack);

        long item = pStack.pItems[(int) pStack.top];
        pStack.top--;

        return item;
    }

    // Peek the top item without popping
    public static long StackPeek(Stack pStack) {
        assert !StackIsEmpty(pStack);

        long item = pStack.pItems[(int) pStack.top];
        return item;
    }


    ////////////////////////////// Stack2Dot (for visualizing the algorithm) ///////////////////////////////////////

    // C's "%p"
    private static String ptr(long addr) {
        return String.format("0x%x", addr);
    }

    /*
        Dot Files
     */
    static void Stack2Dot(Stack pStack, 
                          String filePath,
                          String graphName,
                          boolean displayVisited) {
        try (PrintWriter dotFile = new PrintWriter(Files.newBufferedWriter(Path.of(filePath)))) {
            dotFile.printf("digraph %s {\n", graphName);
            dotFile.printf("rankdir=\"LR\";\n");

            String pseduoStackNode = ptr(-8L);
            String pseduoTopNode = ptr(-16L);

            long cur = 0; 

            if (StackIsEmpty(pStack)) {
                dotFile.printf("\"%s\" [label=\"size=%d, n=0\"] \n", pseduoStackNode, pStack.size);
            } else {
                dotFile.printf("\"%s\" -> \"%s\" [style=invis] \n", pseduoStackNode, ptr(pStack.itemsAddr));
                dotFile.printf("\"%s\" [label=\"size=%d, n=%d\"] \n", pseduoStackNode, pStack.size, pStack.top + 1);
            }

            while (cur <= pStack.top) {
                String curNode = ptr(pStack.itemsAddr + cur * SIZEOF_STACK_ITEM_T);
                // test whether there is a successor
                if (cur + 1 <= pStack.top) {
                    dotFile.printf("\"%s\" -> \"%s\" [style=invis] \n", curNode,
                                   ptr(pStack.itemsAddr + (cur + 1) * SIZEOF_STACK_ITEM_T));
                }
                // draw the current node
                dotFile.printf("\"%s\" [label=\"%d\"] [shape=box] \n", curNode, pStack.pItems[(int) cur]);
                // draw the top index
                if (cur == pStack.top) {
                    dotFile.printf("\"%s\" -> \"%s\" [color=orange] \n", pseduoTopNode, curNode);
                    dotFile.printf("\"%s\" [label=\"top=%d\"] [shape=hexagon]\n", pseduoTopNode, cur);
                }
                cur++;
            }      
            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C: silently ignore it if the file cannot be opened
        }
    }

    // Execute the command in a child process (like C's system(), fork() + exec() on Linux)
    static int system(String command) {
        try {
            return new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start().waitFor();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    public static void StackGenOneImage(Stack pStack, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Stack2Dot(pStack, dotFileName, graphName, true);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        system(command);
    }
}
