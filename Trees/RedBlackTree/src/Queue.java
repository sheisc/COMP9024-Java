/*
    A queue based on a singly linked list (Java port of Queue.c).

    In C, QUEUE_ITEM_T is 'void *'; here the queue is generic.
 */
public class Queue<T> {
    // the definition of a node in a linked list
    private static final class QueueNode<T> {
        QueueNode<T> next;
        T item;
    }

    // (1) point to the first node in the queue (2) null when the queue is empty
    private QueueNode<T> head;
    // (1) point to the last node in the queue  (2) null when the queue is empty
    private QueueNode<T> tail;
    // number of elements in the queue
    private long n;

    /*
        Create an empty queue.

                    ----------
      pQueue -----> head: NULL
                    tail: NULL
                    n   :  0
                    -----------
                   struct Queue
     */
    public static <T> Queue<T> CreateQueue() {
        return new Queue<>();
    }

    /*
        Release the queue.
        In Java, the garbage collector reclaims the nodes; we only drop the references.
     */
    public static <T> void ReleaseQueue(Queue<T> pQueue) {
        pQueue.head = null;
        pQueue.tail = null;
        pQueue.n = 0;
    }

    // for debugging (C prints the item pointers with %p; we print the items' toString())
    public static <T> void PrintQueue(Queue<T> pQueue) {
        QueueNode<T> cur = pQueue.head;
        System.out.print("Queue: ");
        while (cur != null) {
            System.out.print(cur.item);
            cur = cur.next;
            if (cur != null) {
                System.out.print(" --> ");
            }
        }
        System.out.print("\n");
    }

    /*
        Add one node at the tail of the queue.
     */
    public static <T> void QueueEnqueue(Queue<T> pQueue, T item) {
        QueueNode<T> pNode = new QueueNode<>();
        // The node pointed to by pNode is inserted as the last node in the queue
        pNode.item = item;
        pNode.next = null;
        // Test whether the queue is empty
        if (QueueIsEmpty(pQueue)) {
            pQueue.head = pNode;
            pQueue.tail = pNode;
        } else {
            pQueue.tail.next = pNode;
            pQueue.tail = pNode;
        }
        // increase the number of nodes by 1
        pQueue.n++;
    }

    /*
        Remove the first node from the queue.
     */
    public static <T> T QueueDequeue(Queue<T> pQueue) {
        assert !QueueIsEmpty(pQueue);
        // let pNode point to the first node
        QueueNode<T> pNode = pQueue.head;
        // remove the first node from the queue
        pQueue.head = pNode.next;
        // If the queue becomes empty after QueueDequeue(),
        // we also need to set pQueue.tail to be null
        if (pQueue.head == null) {
            pQueue.tail = null;
        }
        // decrease the number of nodes by 1
        pQueue.n--;
        return pNode.item;
    }

    public static <T> boolean QueueIsEmpty(Queue<T> pQueue) {
        return pQueue.n == 0;
    }

    public static <T> T QueuePeek(Queue<T> pQueue) {
        assert !QueueIsEmpty(pQueue);
        return pQueue.head.item;
    }
}
