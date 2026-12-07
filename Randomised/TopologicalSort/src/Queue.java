/*
    A queue based on a linked list (QUEUE_ITEM_T is long).

    The C function names (CreateQueue(), QueueEnqueue(pQueue, item), ...) are kept as static methods.
 */
public class Queue {
    // the definition of a node in a linked list
    static class QueueNode {
        QueueNode next;
        long item;
    }

    // The type definition of Queue (based on a linked list)

    // (1) refer to the first node in the queue (2) null when the queue is empty
    QueueNode head;
    // (1) refer to the last node in the queue  (2) null when the queue is empty
    QueueNode tail;
    // number of elements in the queue
    long n;


    public static void PrintQueue(Queue pQueue) {
        QueueNode cur = pQueue.head;
        System.out.printf("Queue: ");
        while (cur != null) {
            System.out.printf("%d", cur.item);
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
      pQueue -----> head: null                                    
                    tail: null             
                    n   :  0         
                    -----------
                     Queue    

     */ 
    public static Queue CreateQueue() {
        Queue pQueue = new Queue();
        pQueue.n = 0;
        pQueue.head = null;
        pQueue.tail = null;
        return pQueue;
    }

    /*
        Release the heap space occupied by the queue.

                    ----------            ----------         ----------         ----------      
      pQueue -----> head         ------>     next      ------>  next      .....   next: null                           
                    tail                     item               item              item          
                    n                     ----------         ----------         ----------  
                    -----------
                     Queue                QueueNode           QueueNode           QueueNode   
                                           ^                  ^  
                                           ^                  ^   
                                           ^                  ^  
                                           cur                tmp                

        In C, each node is free()-ed.
        In Java, the garbage collector reclaims unreachable nodes; we unlink them to mirror the C code.
     */                                                                              
    public static void ReleaseQueue(Queue pQueue) {
        QueueNode cur = pQueue.head;
        while (cur != null) {
            QueueNode tmp = cur.next;
            cur.next = null;      // C: free(cur);
            cur = tmp;
        }
        pQueue.head = null;
        pQueue.tail = null;
        pQueue.n = 0;
    }

    /*
        Add one node at the tail of the queue.

                    ----------            ----------         ----------         ----------      
      pQueue -----> head         ------>     next      ------>  next      .....   next: null                           
                    tail                     item               item              item          
                    n                     ----------         ----------         ----------  
                    -----------
                     Queue                QueueNode           QueueNode           QueueNode   
                                                                                  ^
                                                                                  ^
                                                                                  ^
                                                                                  pQueue.tail


                                                                    ----------
                                                    pNode ---->     next  null
                                                                    item     
                                                                    ----------
                                                                    QueueNode

     */
    public static void QueueEnqueue(Queue pQueue, long item) {
        QueueNode pNode = new QueueNode();
        // The node referred to by pNode is inserted as the last node in the queue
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
      pQueue -----> head         ------>     next      ------>  next      .....   next: null                           
                    tail                     item               item              item          
                    n                     ----------         ----------         ----------  
                    -----------
                     Queue                QueueNode           QueueNode           QueueNode   
                                           ^                                        ^
                                           ^                                        ^
                                           ^                                        ^
                                           ^                                       pQueue.tail
                                           pNode 

     */
    public static long QueueDequeue(Queue pQueue) {
        assert !QueueIsEmpty(pQueue);
        // let pNode refer to the first node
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
        // save the data in a local variable (C: before calling free(pNode))
        long item = pNode.item;
        return item;
    }

    public static boolean QueueIsEmpty(Queue pQueue) {
        return pQueue.n == 0;
    }

    public static long QueuePeek(Queue pQueue) {
        assert !QueueIsEmpty(pQueue);
        long item = pQueue.head.item;
        return item;
    }
}
