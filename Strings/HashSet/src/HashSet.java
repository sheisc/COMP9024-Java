import java.io.IOException;
import java.io.PrintWriter;

/**
 * Java port of HashSet.c/HashSet.h (keys are strings).
 *
 * Note: this is our own HashSet, not java.util.HashSet.
 */
public final class HashSet {

    private static final int BUCKET_COUNT = 2;

    private static final double LOAD_FACTOR_THRESHOLD = 0.75;

    // typedef char *HashSetKeyTy;  ===> String

    static final class BucketEntry {
        String key;
        BucketEntry next;
    }

    /*
                             ------------------------
                                buckets[capacity-1]    ---->  BucketEntry  ----> ....   ---> BucketEntry
                                buckets[capacity-2]
                                     ...
            buckets   ---->     buckets[0]             ---->  BucketEntry  ----> ....   ---> BucketEntry
                             ------------------------
                              Array of references on the heap
     */
    private BucketEntry[] buckets;
    // the number of slots/buckets in the HashSet
    private int capacity;
    // the number of keys in the HashSet
    private int n;

    private HashSet() {
    }

    // C's assert() (always checked here, unlike Java's 'assert' which is disabled by default)
    private static void check(boolean cond) {
        if (!cond) {
            throw new AssertionError();
        }
    }

    /////////////////////////////// key strings ///////////////////////////////////////////////

    /*
        Java strings are immutable, so "copying" a string just shares it;
        "releasing" is done by the garbage collector.
     */
    private static String copyString(String str) {
        return str;
    }

    private static void releaseString(String str) {
        // nothing to do: garbage collected
    }

    private static String copyKey(String key) {
        return copyString(key);
    }

    private static void releaseKey(String key) {
        releaseString(key);
    }

    private static boolean isEqual(String k1, String k2) {
        return k1.equals(k2);
    }

    private static String keyToString(String key) {
        return key;
    }
    /*
        For more about hash functions, please refer to

            https://cseweb.ucsd.edu/~kube/cls/100/Lectures/lec16/lec16.html

        The int result is treated as a C 'unsigned int' (see Integer.remainderUnsigned()).
     */
    private static int getHash(String key) {
        int sum = 0;
        for (int i = 0; i < key.length(); i++) {
            sum += (key.charAt(i) & 0xFF);
        }
        return sum;
    }

    // unsigned int index = GetHash(key) % capacity;
    private static int getIndex(String key, int capacity) {
        return Integer.remainderUnsigned(getHash(key), capacity);
    }

    ///////////////////////////////////////////////////////////////////////////////////

    static BucketEntry createBucketEntry(String key) {
        BucketEntry pEntry = new BucketEntry();
        // Copy key.
        pEntry.key = copyKey(key);
        pEntry.next = null;
        return pEntry;
    }

    static void releaseBucketEntry(BucketEntry pEntry) {
        if (pEntry != null) {
            releaseKey(pEntry.key);
        }
    }


    public static HashSet createHashSet() {
        HashSet pSet = new HashSet();
        BucketEntry[] buckets = new BucketEntry[BUCKET_COUNT];

        pSet.buckets = buckets;
        pSet.capacity = BUCKET_COUNT;
        pSet.n = 0;
        for (int i = 0; i < pSet.capacity; i++) {
            pSet.buckets[i] = null;
        }
        return pSet;
    }

    private static void hashSetResize(HashSet pSet) {
        int newCapacity = pSet.capacity * 2;
        check(newCapacity > pSet.capacity);
        BucketEntry[] newBuckets = new BucketEntry[newCapacity];
        for (int i = 0; i < newCapacity; i++) {
            newBuckets[i] = null;
        }

        // move the existing bucket entries
        for (int i = 0; i < pSet.capacity; i++) {
            BucketEntry current = pSet.buckets[i];
            while (current != null) {
                BucketEntry tmp = current;
                // rehash the element into a larger table.
                int index = getIndex(tmp.key, newCapacity);
                current = current.next;
                // insert the BucketEntry at the head of the linked list pointed to by newBuckets[index]
                tmp.next = newBuckets[index];
                newBuckets[index] = tmp;
            }
        }
        // the old buckets are released by the garbage collector
        // resize
        pSet.buckets = newBuckets;
        pSet.capacity = newCapacity;
    }

    public static double hashSetLoadFactor(HashSet pSet) {
        check(pSet.capacity > 0);
        double loadFactor = ((double) (pSet.n)) / pSet.capacity;
        return loadFactor;
    }

    // insert a key in a HashSet
    public static void hashSetInsert(HashSet pSet, String key) {
        int index = getIndex(key, pSet.capacity);
        BucketEntry current = pSet.buckets[index];

        while (current != null) {
            // Do nothing if the key exists
            if (isEqual(current.key, key)) {
                return;
            }
            current = current.next;
        }

        // Add a key
        BucketEntry pEntry = createBucketEntry(key);
        // add the entry at the front of the bucket
        pEntry.next = pSet.buckets[index];
        pSet.buckets[index] = pEntry;
        //increase the number of keys
        pSet.n++;

        // Test whether we need to resize the HashSet for better performance
        if (hashSetLoadFactor(pSet) >= LOAD_FACTOR_THRESHOLD) {
            hashSetResize(pSet);
        }
    }

    // test whether the HashSet contains the key
    public static boolean hashSetContains(HashSet pSet, String key) {
        int index = getIndex(key, pSet.capacity);
        BucketEntry current = pSet.buckets[index];

        while (current != null) {
            if (isEqual(current.key, key)) {
                return true;
            }
            current = current.next;
        }
        // Not found
        return false;
    }

    // delete a key
    public static void hashSetDelete(HashSet pSet, String key) {
        int index = getIndex(key, pSet.capacity);
        BucketEntry current = pSet.buckets[index];
        BucketEntry prev = null;

        while (current != null) {
            if (isEqual(current.key, key)) {
                if (prev != null) {
                    // current is not the first element
                    prev.next = current.next;
                } else {
                    // current is the first element
                    pSet.buckets[index] = current.next;
                }
                releaseBucketEntry(current);
                // decrease the number of keys
                pSet.n--;
                return;
            }
            prev = current;
            current = current.next;
        }
    }

    public static void releaseHashSet(HashSet pSet) {
        for (int i = 0; i < pSet.capacity; i++) {
            BucketEntry current = pSet.buckets[i];
            // Release the elements in each bucket
            while (current != null) {
                BucketEntry tmp = current;
                current = current.next;
                releaseBucketEntry(tmp);
            }
        }
        pSet.buckets = null;
    }

    //////////////////////////// HashSet2Dot ////////////////////////////////////////

    public static void genOneImage(HashSet pSet, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        hashSet2Dot(pSet, dotFileName, graphName);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    /*
        digraph OurHashSet {
        "HashSet_c=8_n=3"
        "HashSet_c=8_n=3" -> {"ear"} [label="0"]
        "HashSet_c=8_n=3" -> {"apply"} [label="6"]
        "apply" -> {"ape"}
        }
     */
    public static void hashSet2Dot(HashSet pSet, String filePath, String graphName) {
        check(pSet != null);
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath, "UTF-8")) {
            String edgeConnectorStr = "->";
            dotFile.printf("digraph %s {\n", graphName);
            // Node for the whole HashSet
            dotFile.printf("\"HashSet_c=%d_n=%d\"\n",
                           pSet.capacity,
                           pSet.n);
            for (int i = 0; i < pSet.capacity; i++) {
                if (pSet.buckets[i] != null) {
                    dotFile.printf("\"HashSet_c=%d_n=%d\" %s {\"%s\"} [label=\"%d\"]\n",
                                   pSet.capacity,
                                   pSet.n,
                                   edgeConnectorStr,
                                   keyToString(pSet.buckets[i].key),
                                   i);
                    BucketEntry next = pSet.buckets[i].next;
                    BucketEntry current = pSet.buckets[i];
                    while (next != null) {
                        dotFile.printf("\"%s\" %s {\"%s\"}\n",
                                       keyToString(current.key),
                                       edgeConnectorStr,
                                       keyToString(next.key));
                        current = next;
                        next = current.next;
                    }
                }
            }
            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C's "if (dotFile)": silently skip when the file cannot be opened
        }
    }

    /**
     * Emulates C's system(): runs the command with /bin/sh -c and waits for it.
     */
    public static int system(String command) {
        System.out.flush();
        try {
            Process p = new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }
}
