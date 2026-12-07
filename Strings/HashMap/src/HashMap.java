import java.io.IOException;
import java.io.PrintWriter;

/**
 * Java port of HashMap.c/HashMap.h (both keys and values are strings).
 *
 * Note: this is our own HashMap, not java.util.HashMap.
 */
public final class HashMap {

    private static final int BUCKET_COUNT = 2;

    private static final double LOAD_FACTOR_THRESHOLD = 0.75;

    // typedef char *HashMapKeyTy; typedef char *HashMapValueTy;  ===> String

    static final class BucketEntry {
        String key;
        String value;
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
    // the number of slots/buckets in the HashMap
    private int capacity;
    // the number of key-value pairs in the HashMap
    private int n;

    private HashMap() {
    }

    // C's assert() (always checked here, unlike Java's 'assert' which is disabled by default)
    private static void check(boolean cond) {
        if (!cond) {
            throw new AssertionError();
        }
    }

    /////////////////////////////// Both key and value are strings ///////////////////////////////////////////////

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

    private static String copyValue(String value) {
        return copyString(value);
    }

    private static void releaseValue(String value) {
        releaseString(value);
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

    static BucketEntry createBucketEntry(String key, String value) {
        BucketEntry pEntry = new BucketEntry();
        // Copy key and value.
        pEntry.key = copyKey(key);
        pEntry.value = copyValue(value);
        pEntry.next = null;
        return pEntry;
    }

    static void releaseBucketEntry(BucketEntry pEntry) {
        if (pEntry != null) {
            releaseKey(pEntry.key);
            releaseValue(pEntry.value);
        }
    }


    public static HashMap createHashMap() {
        HashMap pMap = new HashMap();
        BucketEntry[] buckets = new BucketEntry[BUCKET_COUNT];

        pMap.buckets = buckets;
        pMap.capacity = BUCKET_COUNT;
        pMap.n = 0;
        for (int i = 0; i < pMap.capacity; i++) {
            pMap.buckets[i] = null;
        }
        return pMap;
    }

    private static void hashMapResize(HashMap pMap) {
        int newCapacity = pMap.capacity * 2;
        check(newCapacity > pMap.capacity);
        BucketEntry[] newBuckets = new BucketEntry[newCapacity];
        for (int i = 0; i < newCapacity; i++) {
            newBuckets[i] = null;
        }

        // move the existing bucket entries
        for (int i = 0; i < pMap.capacity; i++) {
            BucketEntry current = pMap.buckets[i];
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
        pMap.buckets = newBuckets;
        pMap.capacity = newCapacity;
    }

    public static double hashMapLoadFactor(HashMap pMap) {
        check(pMap.capacity > 0);
        double loadFactor = ((double) (pMap.n)) / pMap.capacity;
        return loadFactor;
    }

    // insert or update a key-value pair in a HashMap
    public static void hashMapPut(HashMap pMap, String key, String value) {
        int index = getIndex(key, pMap.capacity);
        BucketEntry current = pMap.buckets[index];

        // Update the value if its key already exists
        while (current != null) {
            if (isEqual(current.key, key)) {
                // Release current.value
                releaseValue(current.value);
                // Copy the value
                current.value = copyValue(value);
                return;
            }
            current = current.next;
        }

        // Add a key-value pair
        BucketEntry pEntry = createBucketEntry(key, value);
        // add the entry at the front of the bucket
        pEntry.next = pMap.buckets[index];
        pMap.buckets[index] = pEntry;
        //increase the number of key-value pairs
        pMap.n++;

        // Test whether we need to resize the HashMap for better performance
        if (hashMapLoadFactor(pMap) >= LOAD_FACTOR_THRESHOLD) {
            hashMapResize(pMap);
        }
    }

    // get the value associated with a key
    public static String hashMapGet(HashMap pMap, String key) {
        int index = getIndex(key, pMap.capacity);
        BucketEntry current = pMap.buckets[index];

        while (current != null) {
            if (isEqual(current.key, key)) {
                return current.value;
            }
            current = current.next;
        }
        // Not found
        return null;
    }

    // delete a key-value pair
    public static void hashMapDelete(HashMap pMap, String key) {
        int index = getIndex(key, pMap.capacity);
        BucketEntry current = pMap.buckets[index];
        BucketEntry prev = null;

        while (current != null) {
            if (isEqual(current.key, key)) {
                if (prev != null) {
                    // current is not the first element
                    prev.next = current.next;
                } else {
                    // current is the first element
                    pMap.buckets[index] = current.next;
                }
                releaseBucketEntry(current);
                // decrease the number of key-value pairs
                pMap.n--;
                return;
            }
            prev = current;
            current = current.next;
        }
    }

    public static void releaseHashMap(HashMap pMap) {
        for (int i = 0; i < pMap.capacity; i++) {
            BucketEntry current = pMap.buckets[i];
            // Release the elements in each bucket
            while (current != null) {
                BucketEntry tmp = current;
                current = current.next;
                releaseBucketEntry(tmp);
            }
        }
        pMap.buckets = null;
    }

    //////////////////////////// HashMap2Dot ////////////////////////////////////////

    public static void genOneImage(HashMap pMap, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        hashMap2Dot(pMap, dotFileName, graphName);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    /*
        digraph OurHashMap {
        "HashMap_c=8_n=3"
        "HashMap_c=8_n=3" -> {"ear"} [label="0"]
        "HashMap_c=8_n=3" -> {"apply"} [label="6"]
        "apply" -> {"ape"}
        }
     */
    public static void hashMap2Dot(HashMap pMap, String filePath, String graphName) {
        check(pMap != null);
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath, "UTF-8")) {
            String edgeConnectorStr = "->";
            dotFile.printf("digraph %s {\n", graphName);
            // Node for the whole HashMap
            dotFile.printf("\"HashMap_c=%d_n=%d\"\n",
                           pMap.capacity,
                           pMap.n);
            for (int i = 0; i < pMap.capacity; i++) {
                if (pMap.buckets[i] != null) {
                    dotFile.printf("\"HashMap_c=%d_n=%d\" %s {\"%s\"} [label=\"%d\"]\n",
                                   pMap.capacity,
                                   pMap.n,
                                   edgeConnectorStr,
                                   keyToString(pMap.buckets[i].key),
                                   i);
                    BucketEntry next = pMap.buckets[i].next;
                    BucketEntry current = pMap.buckets[i];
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
