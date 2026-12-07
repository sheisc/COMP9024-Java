/*******************************************************************
    Queue.java (Java port of Queue.c / Queue.h)

    A queue based on a singly linked list.
    QUEUE_ITEM_T is long.

    C                               Java
    ------------------------------  ---------------------------
    CreateQueue()                   new Queue()
    ReleaseQueue(pQueue)            (garbage collector)
    QueueEnqueue(pQueue, item)      pQueue.enqueue(item)
    QueueDequeue(pQueue)            pQueue.dequeue()
    QueueIsEmpty(pQueue)            pQueue.isEmpty()
    QueuePeek(pQueue)               pQueue.peek()
    PrintQueue(pQueue)              pQueue.printQueue()
 *******************************************************************/
public class Queue {
    // the definition of a node in a linked list
    private static final class QueueNode {
        QueueNode next;
        long item;
    }

    // (1) point to the first node in the queue (2) null when the queue is empty
    private QueueNode head;
    // (1) point to the last node in the queue  (2) null when the queue is empty
    private QueueNode tail;
    // number of elements in the queue
    private long n;

    // for debugging
    public void printQueue() {
        QueueNode cur = head;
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
    public Queue() {
        n = 0;
        head = null;
        tail = null;
    }

    /*
        Add one node at the tail of the queue.

                    ----------            ----------         ----------         ----------      
      pQueue -----> head         ------>     next      ------>  next      .....   next: null                           
                    tail                     item               item              item          
                    n                     ----------         ----------         ----------  
                    -----------
                    Queue                 QueueNode           QueueNode           QueueNode   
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
    public void enqueue(long item) {
        QueueNode pNode = new QueueNode();
        // The node pointed to by pNode is inserted as the last node in the queue
        pNode.item = item;
        pNode.next = null;
        // Test whether the queue is empty
        if (isEmpty()) {
            head = pNode;
            tail = pNode;
        } else {
            tail.next = pNode;
            tail = pNode;
        }
        // increase the number of nodes by 1
        n++;
    }

    /*
        Remove the first node from the queue.

                    ----------            ----------         ----------         ----------      
      pQueue -----> head         ------>     next      ------>  next      .....   next: null                           
                    tail                     item               item              item          
                    n                     ----------         ----------         ----------  
                    -----------
                    Queue                 QueueNode           QueueNode           QueueNode   
                                           ^                                        ^
                                           ^                                        ^
                                           ^                                        ^
                                           ^                                       pQueue.tail
                                           pNode 

     */
    public long dequeue() {
        assert !isEmpty();
        // let pNode point to the first node
        QueueNode pNode = head;
        // remove the first node from the queue
        head = pNode.next;
        // If the queue becomes empty after dequeue(),
        // we also need to set tail to be null
        if (head == null) {
            tail = null;
        }
        // decrease the number of nodes by 1
        n--;
        // (no free(pNode) in Java: the garbage collector reclaims it)
        return pNode.item;
    }

    public boolean isEmpty() {
        return n == 0;
    }

    public long peek() {
        assert !isEmpty();
        return head.item;
    }
}
