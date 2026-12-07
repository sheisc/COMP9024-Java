/*
    Java port of main.c (CircularQueue).
 */
public class Main {

    private static final long NUM_OF_ITERATIONS = 3;

    public static void main(String[] args) {
        long len = 7;
        Queue pQueue = Queue.CreateQueue();
        long iterationCnt = 0;
        long imgCount = 0;

        // create a sub-directory 'images' (if it is not present) in the current directory
        Queue.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Queue.system("rm -f images/*.dot images/*.png");

        Queue.QueueGenOneImage(pQueue, "CircularQueue", "images/CircularQueue", imgCount);
        imgCount++;

        while (iterationCnt < NUM_OF_ITERATIONS) {
            //len *= 2;
            System.out.printf("\n\n******************** count == %d *********************\n\n", iterationCnt);
            for (long i = 1; i <= len; i++) {
                long item = i * 10;
                System.out.printf("\nQueueEnqueue(pQueue, %d)\n", item);
                Queue.QueueEnqueue(pQueue, item);
                Queue.PrintQueue(pQueue);
                Queue.QueueGenOneImage(pQueue, "CircularQueue", "images/CircularQueue", imgCount);
                imgCount++;
            }
            System.out.printf("\nQueuePeek(pQueue): %d\n\n", Queue.QueuePeek(pQueue));
            Queue.PrintQueue(pQueue);

            while (!Queue.QueueIsEmpty(pQueue)) {
                long item = Queue.QueueDequeue(pQueue);
                System.out.printf("\nQueueDequeue(pQueue) returns %d\n", item);
                Queue.PrintQueue(pQueue);
                Queue.QueueGenOneImage(pQueue, "CircularQueue", "images/CircularQueue", imgCount);
                imgCount++;
            }
            iterationCnt++;
        }
        Queue.ReleaseQueue(pQueue);
    }
}
