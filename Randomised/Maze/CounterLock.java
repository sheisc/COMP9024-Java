/* ******************************************************************************
            How to Use

    Java port of CounterLock.c (pthreads -> java.lang.Thread).

    N_THREADS threads increase a shared counter, protected by a mutex lock
    (java.util.concurrent.locks.ReentrantLock; a synchronized block would work too).
    'counter = counter + 1' is a read-modify-write, which is not atomic,
    with the lock, no update gets lost and the result is always 8000000.

    'counter' is volatile so that the JIT compiler re-reads/re-writes it in
    every iteration (like C at -O0), instead of keeping it in a register.

                                                            COMP9024

 ***********************************************************************************/

import java.util.concurrent.locks.ReentrantLock;

public class CounterLock {

    static final long N_LOOPS = 1000 * 1000;

    static final int N_THREADS = 8;

    // mutually exclusive (C: pthread_mutex_t mutex = PTHREAD_MUTEX_INITIALIZER;)
    static final ReentrantLock mutex = new ReentrantLock();
    // ticket counter
    static volatile long counter = 0;

    // C: #define USE_OUR_MUTEX_LOCK
    static final boolean USE_OUR_MUTEX_LOCK = true;

    /*
        Increase the counter.
     */
    static void run(long arg) {
        for (long i = 0; i < N_LOOPS; i++) {
            if (USE_OUR_MUTEX_LOCK) {
                mutex.lock();
                try {
                    counter = counter + 1;
                } finally {
                    mutex.unlock();
                }
            } else {
                counter = counter + 1;
            }
        }
    }


    public static void main(String[] args) throws InterruptedException {
        Thread[] workers = new Thread[N_THREADS];

        for (int k = 0; k < N_THREADS; k++) {
            /*
                C: pthread_create(&workers[k], NULL, run, (void *) ((long) k))

                In Java, a Thread is created with a Runnable and started by start().
             */
            final long arg = k;
            workers[k] = new Thread(() -> run(arg));
            workers[k].start();
        }
        // The main thread waits until all sub-threads have finished.
        for (int k = 0; k < N_THREADS; k++) {
            workers[k].join();
        }
        //
        System.out.printf("counter == %d\n", counter);
    }
}
