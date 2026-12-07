/*
    Java port of main.c (Queue_LL).
 */
public class Main {
    public static void main(String[] args) {
        long[] arr = {30, 20, 50, 60, 70};
        int len = arr.length;
        Queue pQueue = Queue.CreateQueue();

        for (int i = 0; i < len; i++) {
            System.out.printf("\nQueueEnqueue(pQueue, %d)\n", arr[i]);
            Queue.QueueEnqueue(pQueue, arr[i]);
            Queue.PrintQueue(pQueue);
        }
        System.out.printf("\nQueuePeek(pQueue): %d\n\n", Queue.QueuePeek(pQueue));
        Queue.PrintQueue(pQueue);

        while (!Queue.QueueIsEmpty(pQueue)) {
            long item = Queue.QueueDequeue(pQueue);
            System.out.printf("\nQueueDequeue(pQueue) returns %d\n", item);
            Queue.PrintQueue(pQueue);
        }
        Queue.ReleaseQueue(pQueue);
    }
}
