/*
    Java port of Queue.h / Queue.c: a queue based on a singly linked list.

    QUEUE_ITEM_T is Expr.AstExprNode (a reference to an AST node).
 */
public class Queue {

    // the definition of a node in a linked list
    private static class QueueNode {
        QueueNode next;
        Expr.AstExprNode item;
    }

    // (1) point to the first node in the queue (2) null when the queue is empty
    private QueueNode head;
    // (1) point to the last node in the queue  (2) null when the queue is empty
    private QueueNode tail;
    // number of elements in the queue
    private long n;

    // for debugging.
    // C prints (long) item, i.e. the address; we print the node's fake address instead.
    public static void PrintQueue(Queue pQueue) {
        QueueNode cur = pQueue.head;
        System.out.print("Queue: ");
        while (cur != null) {
            System.out.printf("%d", cur.item.addr);
            cur = cur.next;
            if (cur != null) {
                System.out.print(" --> ");
            }
        }
        System.out.print("\n");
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
    public static Queue CreateQueue() {
        Queue pQueue = new Queue();
        pQueue.n = 0;
        pQueue.head = null;
        pQueue.tail = null;
        return pQueue;
    }

    /*
        Release the queue.
        In C, the heap space of all nodes is freed one by one;
        in Java, the garbage collector does it, so we only unlink the nodes.
     */
    public static void ReleaseQueue(Queue pQueue) {
        QueueNode cur = pQueue.head;
        while (cur != null) {
            QueueNode tmp = cur.next;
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
                                                                                  pQueue->tail

                                                                    ----------
                                                    pNode ---->     next  NULL
                                                                    item
                                                                    ----------
                                                                    QueueNode
     */
    public static void QueueEnqueue(Queue pQueue, Expr.AstExprNode item) {
        QueueNode pNode = new QueueNode();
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
                                           pNode                                   pQueue->tail
     */
    public static Expr.AstExprNode QueueDequeue(Queue pQueue) {
        assert !QueueIsEmpty(pQueue);
        // let pNode point to the first node
        QueueNode pNode = pQueue.head;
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

    public static boolean QueueIsEmpty(Queue pQueue) {
        return pQueue.n == 0;
    }

    public static Expr.AstExprNode QueuePeek(Queue pQueue) {
        assert !QueueIsEmpty(pQueue);
        return pQueue.head.item;
    }
}
