/*
    Java port of Queue.c / Queue.h: a queue based on a linked list.

    QUEUE_ITEM_T is the type parameter T (BiTreeNodePtr in this project, typedef'ed in Queue.h).
    Java has no free(): unreachable nodes are reclaimed by the garbage collector.
 */
public class Queue<T> {
    // the definition of a node in a linked list
    static class QueueNode<T> {
        QueueNode<T> next;
        T item;
    }

    // The type defintion of Queue (based on a linked list)
    // (1) point to the first node in the queue (2) null when the queue is empty
    QueueNode<T> head;
    // (1) point to the last node in the queue  (2) null when the queue is empty
    QueueNode<T> tail;
    // number of elements in the queue
    long n;

    /*
        For debugging.

        C prints each item (a pointer) with "%p". Java has no pointers, so we print
        a stand-in address: "0x" followed by System.identityHashCode(item) in hex.
     */
    static <T> void PrintQueue(Queue<T> pQueue) {
        QueueNode<T> cur = pQueue.head;
        System.out.printf("Queue: ");
        while (cur != null) {
            System.out.printf("0x%x", System.identityHashCode(cur.item));
            cur = cur.next;
            if (cur != null) {
                System.out.printf(" --> ");
            }
        }
        System.out.printf("\n");
    }

    /*
        Create an empty queue.

                    ----------
      pQueue -----> head: NULL
                    tail: NULL
                    n   :  0
                    -----------
                   struct Queue

     */
    static <T> Queue<T> CreateQueue() {
        Queue<T> pQueue = new Queue<>();
        pQueue.n = 0;
        pQueue.head = null;
        pQueue.tail = null;
        return pQueue;
    }

    /*
        Release the heap space occupied by the queue.

                    ----------            ----------         ----------         ----------
      pQueue -----> head         ------>     next      ------>  next      .....   next: NULL
                    tail                     item               item              item
                    n                     ----------         ----------         ----------
                    -----------
                   struct Queue           QueueNode           QueueNode           QueueNode
                                           ^                  ^
                                           ^                  ^
                                           ^                  ^
                                           cur                tmp

        (In Java, unlinking the nodes is enough; the garbage collector frees them.)
     */
    static <T> void ReleaseQueue(Queue<T> pQueue) {
        QueueNode<T> cur = pQueue.head;
        while (cur != null) {
            QueueNode<T> tmp = cur.next;
            cur.next = null;
            cur = tmp;
        }
        pQueue.head = null;
        pQueue.tail = null;
        pQueue.n = 0;
    }

    /*
        Add one node at the tail of the queue.

                    ----------            ----------         ----------         ----------
      pQueue -----> head         ------>     next      ------>  next      .....   next: NULL
                    tail                     item               item              item
                    n                     ----------         ----------         ----------
                    -----------
                   struct Queue           QueueNode           QueueNode           QueueNode
                                                                                  ^
                                                                                  ^
                                                                                  ^
                                                                                  pQueue->tail


                                                                    ----------
                                                    pNode ---->     next  NULL
                                                                    item
                                                                    ----------
                                                                    QueueNode

     */
    static <T> void QueueEnqueue(Queue<T> pQueue, T item) {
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

                    ----------            ----------         ----------         ----------
      pQueue -----> head         ------>     next      ------>  next      .....   next: NULL
                    tail                     item               item              item
                    n                     ----------         ----------         ----------
                    -----------
                   struct Queue           QueueNode           QueueNode           QueueNode
                                           ^                                        ^
                                           ^                                        ^
                                           ^                                        ^
                                           ^                                       pQueue->tail
                                           pNode

     */
    static <T> T QueueDequeue(Queue<T> pQueue) {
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
        // save the data in a local variable before the node becomes garbage
        T item = pNode.item;
        return item;
    }

    static <T> boolean QueueIsEmpty(Queue<T> pQueue) {
        return pQueue.n == 0;
    }

    static <T> T QueuePeek(Queue<T> pQueue) {
        assert !QueueIsEmpty(pQueue);
        T item = pQueue.head.item;
        return item;
    }
}
