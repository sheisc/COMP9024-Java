import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

/*
    Java port of Queue.c / Queue.h (a circular queue based on an array).

    QUEUE_ITEM_T (typedef long in C) is Java's long.

    Java has no pointers. Where the C version prints addresses (pQueue->pItems + i) as dot node
    names, we use a fake address: a per-array base (derived from System.identityHashCode())
    + i * sizeof(long). The pseudo nodes (QUEUE_ITEM_T *)(-8), (-16), (-24) are printed exactly
    as C's %p does (0xfffffffffffffff8, ...).
 */
public class Queue {

    // number of items, not in bytes, INITIAL_QUEUE_SIZE  >= 2
    private static final int INITIAL_QUEUE_SIZE = 2;

    // The index of the first element in the queue
    private long head;
    // The index of the next available slot
    private long tail;
    // The current capacity of the queue.
    // At most (size - 1) elements are used for simplifying QueueEnQueue(), QueueIsFull(), QueueIsEmpty(), ...
    private long size;
    // An array dynamically allocated on heap
    private long[] pItems;

    // Get the next position in the circular queue
    private static long NextPosition(Queue pQueue, long cur) {
        long nextPos = (cur + 1) % pQueue.size;
        return nextPos;
    }

    // Only (size - 1) slots are used
    private static boolean QueueIsFull(Queue pQueue) {
        return pQueue.head == NextPosition(pQueue, pQueue.tail);
        // return pQueue.head == (pQueue.tail + 1) % pQueue.size;
    }

    public static boolean QueueIsEmpty(Queue pQueue) {
        return pQueue.head == pQueue.tail;
    }

    public static void PrintQueue(Queue pQueue) {

        long cur = pQueue.head;
        System.out.printf("Queue(head = %d, tail = %d, size = %d, len = %d): ",
                          pQueue.head, pQueue.tail, pQueue.size, QueueLength(pQueue));
        while (cur != pQueue.tail) {
            System.out.printf("%d ", pQueue.pItems[(int) cur]);
            cur = NextPosition(pQueue, cur);
        }
        System.out.printf("\n");
    }

    /*
        Create an empty queue.

                      ----------                   ----------------
        pQueue -----> head                          pItems[size-1]
                      tail
                      n                               ...
                      size                          pItems[1]
                      pItems      --------------->  pItems[0]
                      -----------                  ----------------
                      Queue                         Array on the heap

     */
    public static Queue CreateQueue() {
        Queue pQueue = new Queue();
        long[] pItems = new long[INITIAL_QUEUE_SIZE];
        assert (INITIAL_QUEUE_SIZE >= 2);

        pQueue.head = 0;
        pQueue.tail = 0;
        pQueue.size = INITIAL_QUEUE_SIZE;
        pQueue.pItems = pItems;
        return pQueue;
    }

    // This function is used to increase the capacity of the queue when it is full.
    private static void ResizeQueue(Queue pQueue) {
        assert (QueueIsFull(pQueue));
        //System.out.printf("\t\t\t\t\t\t\t\t ................ ResizeQueue() ...............\n");

        long newSize = pQueue.size * 2;
        long[] pNewItems = new long[(int) newSize];

        long head = pQueue.head;
        long tail = pQueue.tail;
        if (tail > head) {
            /*
            Items in the queue pointed to by pQueue:
                                                                         (Not Used)
                pItems[0] pItems[1] pItems[2]  ...   pItems[size - 2]  pItems[size - 1]
                 ^                                                          ^
                 ^                                                          ^
                 |                                                          |
                 head==0                                                     tail==size -1

             */
            long n = tail - head;
            System.arraycopy(pQueue.pItems, (int) head, pNewItems, (int) head, (int) n);
        } else {
            assert (tail < head);
            /*
            Items in the queue pointed to by pQueue:
                              (Not Used)
                pItems[0] ...  pItems[i] ...  pItems[k]  ...   pItems[size - 2]  pItems[size - 1]
                                 ^               ^
                                 ^               ^
                                 |               |
                                tail==i          head==k

                                                 | .............  n2  ....................|
                |... n1  ...|

                There are n2 elements from pItems[head] to pItems[size-1].

                There are n1 elements from pItems[0] to pItems[tail - 1].

             */
            long n2 = (pQueue.size - head);
            long n1 = tail - 0;
            System.arraycopy(pQueue.pItems, (int) head, pNewItems, (int) head, (int) n2);
            // n1 might be 0 when tail is 0
            if (n1 > 0) {
                System.arraycopy(pQueue.pItems, 0, pNewItems, (int) (head + n2), (int) n1);
            }
            // adjust the position of tail
            pQueue.tail = head + n1 + n2;
        }
        pQueue.size = newSize;
        pQueue.pItems = pNewItems;
    }

    /*
        Release the heap space occupied by the queue.
        (garbage-collected in Java; kept for mapping to the C code)

                      ----------                   ----------------
        pQueue -----> head                          pItems[size-1]
                      tail
                      n                               ...
                      size                          pItems[1]
                      pItems      --------------->  pItems[0]
                      -----------                  ----------------
                      Queue                         Array on the heap

     */
    public static void ReleaseQueue(Queue pQueue) {
        if (pQueue != null) {
            pQueue.pItems = null;
        }
    }

    public static void QueueEnqueue(Queue pQueue, long item) {
        if (QueueIsFull(pQueue)) {
            ResizeQueue(pQueue);
        }

        pQueue.pItems[(int) pQueue.tail] = item;
        // let tail point to the next available slot
        pQueue.tail = NextPosition(pQueue, pQueue.tail);
    }

    public static long QueueDequeue(Queue pQueue) {
        assert (!QueueIsEmpty(pQueue));

        // Get the first element
        long item = pQueue.pItems[(int) pQueue.head];
        // Its successor now becomes the new first element
        pQueue.head = NextPosition(pQueue, pQueue.head);

        return item;
    }

    public static long QueuePeek(Queue pQueue) {
        assert (!QueueIsEmpty(pQueue));
        long item = pQueue.pItems[(int) pQueue.head];
        return item;
    }

    // Get the number of elements in the queue
    public static long QueueLength(Queue pQueue) {
        long n;

        if (pQueue.tail >= pQueue.head) {
            n = pQueue.tail - pQueue.head;
        } else {
            n = pQueue.tail + pQueue.size - pQueue.head;
        }
        return n;
    }

    ////////////////////////////// Queue2Dot (for visualizing the algorithm) ///////////////////////////////////////

    private static boolean IsLegalIndex(Queue pQueue, long i) {
        long head = pQueue.head;
        long tail = pQueue.tail;
        if (!QueueIsEmpty(pQueue)) {
            if (tail > head) {
                return (i >= head) && (i < tail);
            } else { // tail < head
                return (i >= head && i <= pQueue.size - 1) || (i >= 0 && i < tail);
            }
        } else {
            return false;
        }
    }

    // stand-in for C's %p of (pQueue->pItems + i): fake base address of the array + i * sizeof(long)
    private static String addrOfItem(Queue pQueue, long i) {
        long base = 0x5550_0000_0000L + ((long) System.identityHashCode(pQueue.pItems) << 4);
        return String.format("0x%x", base + i * Long.BYTES);
    }

    // C's %p of a pointer value
    private static String ptr(long addr) {
        return String.format("0x%x", addr);
    }

    /*
        Dot Files
     */
    public static void Queue2Dot(Queue pQueue,
                                 String filePath,
                                 String graphName,
                                 int displayVisited) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath)) {
            //String edgeConnectorStr = "->";
            dotFile.printf("digraph %s {\n", graphName);
            dotFile.printf("rankdir=\"LR\";\n");

            long cur = 0;
            String pseudoQueueNode = ptr(-8);
            dotFile.printf("\"%s\" [label=\"size=%d, n=%d\"]  \n",
                           pseudoQueueNode, pQueue.size, QueueLength(pQueue));

            dotFile.printf("\"%s\" -> \"%s\" [style=invis] \n", pseudoQueueNode, addrOfItem(pQueue, cur));

            while (cur < pQueue.size) {
                // test whether there is a successor
                if (cur + 1 < pQueue.size) {
                    dotFile.printf("\"%s\" -> \"%s\" \n", addrOfItem(pQueue, cur), addrOfItem(pQueue, cur + 1));
                }
                // draw the current node
                if (IsLegalIndex(pQueue, cur)) {
                    dotFile.printf("\"%s\" [label=\"%d\"] [shape=box] \n", addrOfItem(pQueue, cur), pQueue.pItems[(int) cur]);
                } else {
                    dotFile.printf("\"%s\" [label=\" \"] [color=grey] [shape=box] [style=filled] \n", addrOfItem(pQueue, cur));
                }
                // draw the head index
                if (cur == pQueue.head) {
                    String pseudoHeadNode = ptr(-16);
                    dotFile.printf("\"%s\" -> {\"%s\"}  [color=orange]\n", pseudoHeadNode, addrOfItem(pQueue, cur));
                    dotFile.printf("\"%s\" [label=\"head=%d\"] [shape=hexagon]\n", pseudoHeadNode, cur);
                }
                // draw the tail index
                if (cur == pQueue.tail) {
                    String pseudoTailNode = ptr(-24);
                    dotFile.printf("\"%s\" -> {\"%s\"}  [color=blue]\n", pseudoTailNode, addrOfItem(pQueue, cur));
                    dotFile.printf("\"%s\" [label=\"tail=%d\"] [shape=hexagon]\n", pseudoTailNode, cur);
                }
                cur++;
            }
            dotFile.printf("}\n");
        } catch (FileNotFoundException e) {
            // like fopen() returning NULL in C: silently skip
        }
    }

    public static void QueueGenOneImage(Queue pQueue, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        Queue2Dot(pQueue, dotFileName, graphName, 1);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    // C's system(): run the command via "/bin/sh -c" and wait for it
    public static int system(String command) {
        try {
            System.out.flush();
            return new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start().waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }
}
