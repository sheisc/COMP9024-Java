/*
    Java port of LfuCache.h + LfuCache.c

    LfuCache: Least Frequently Used Cache (Doubly linked list + Hashtable)

    Java notes:
      - C uses intrusive doubly linked lists (struct ListHead embedded in a struct) and the
        container_of() macro to get the enclosing struct from a ListHead pointer.
        Java has no pointer arithmetic, so each ListHead keeps a reference to its enclosing
        object ('owner'), and containerOf(link) simply returns link.owner.
      - malloc()/free() are replaced by 'new' and the garbage collector;
        ReleaseLfuCache() still unlinks all the nodes like the C version.
      - LfuCacheGet(cache, key, &value) returns a boolean and stores the value in pValue[0].
 */
public final class LfuCache {

    // doubly linked node
    static final class ListHead<T> {
        ListHead<T> prev;
        ListHead<T> next;
        // the object which contains this ListHead (used to emulate container_of() in C)
        final T owner;

        ListHead(T owner) {
            this.owner = owner;
        }
    }

    // Node in the Lfu list
    static final class LfuNode {
        final ListHead<LfuNode> lfuLink = new ListHead<>(this);          // to form the Lfu List, in ascending order of frequency
        final ListHead<ItemNode> listWithSameFreq = new ListHead<>(null); // head node of the list with the same frequency
        long n;                           // number of nodes in listWithSameFreq
        long freq;
    }

    // ItemNode, which is in both a hashtable bucket and the listWithSameFreq
    static final class ItemNode {
        long key;
        long value;
        long freq;                  // access frequency, increase by 1 after put() and get()

        final ListHead<ItemNode> bucketLink = new ListHead<>(this); // in the hash bucket
        final ListHead<ItemNode> freqLink = new ListHead<>(this);   // in the the list which has nodes with the same frequency

        LfuNode pLfuNode;           // points to the Lfu node which contains the listWithSameFreq
    }

    // LfuCache: Doubly linked list + Hashtable
    long capacity;              // the capacity of the LfuCache
    long num_of_keys;           // the current number of keys stored in the LfuCache

    final ListHead<LfuNode> lfuList = new ListHead<>(null);    // the least frequently used list, each entry of which is a listWithSameFreq.
    final ListHead<ItemNode>[] buckets;  // buckets of hastable. TBD: Its size should be determined by loadfactor.

    @SuppressWarnings("unchecked")
    private LfuCache(long capacity) {
        this.buckets = (ListHead<ItemNode>[]) new ListHead<?>[(int) capacity];
    }

    /*
        @ptr is a ListHead embedded in an object.
        This method returns the object which contains the ListHead
        (container_of(ptr, type, member) in C).
     */
    private static <T> T containerOf(ListHead<T> ptr) {
        return ptr.owner;
    }

    /*
        Init the doubly linked list
     */
    private static <T> void InitListHead(ListHead<T> list) {
        list.prev = list;
        list.next = list;
    }

    /*
        Test whether @pEntry is the tail node of the list.
     */
    private static <T> boolean IsTailNode(ListHead<T> list, ListHead<T> pEntry) {
        return pEntry.next == list;
    }

    // private static <T> boolean IsFrontNode(ListHead<T> list, ListHead<T> pEntry) {
    //     return pEntry == list.next;
    // }

    /*
        Insert pNode in the middle of prev and next
     */
    private static <T> void InsertNode(ListHead<T> prev, ListHead<T> pNode, ListHead<T> next) {
        prev.next = pNode;
        pNode.prev = prev;
        next.prev = pNode;
        pNode.next = next;
    }

    /*
        list points to the head node.
        pNode is the node to be inserted into the front of the list
     */
    private static <T> void AddToFront(ListHead<T> list, ListHead<T> pNode) {
        InsertNode(list, pNode, list.next);
    }

    private static <T> void AddToTail(ListHead<T> list, ListHead<T> pNode) {
        InsertNode(list.prev, pNode, list);
    }

    /*
        Remove the node from the list
     */
    private static <T> void RemoveFromList(ListHead<T> pNode) {
        pNode.prev.next = pNode.next;
        pNode.next.prev = pNode.prev;
    }

    /*
        Create the LfuCache: doubly linked list + hashtable
     */
    public static LfuCache CreateLfuCache(long capacity) {
        assert capacity > 0;
        LfuCache cache = new LfuCache(capacity);
        cache.num_of_keys = 0;
        cache.capacity = capacity;
        InitListHead(cache.lfuList);
        for (int i = 0; i < capacity; i++) {
            cache.buckets[i] = new ListHead<>(null);
            InitListHead(cache.buckets[i]);
        }
        return cache;
    }

    /*
        Release the LfuCache:
        (1) Free all ItemNodes.
        (2) Free all LfuNodes in the lfuList.
        (In Java, the garbage collector frees the memory; we only unlink the nodes.)
     */
    public static void ReleaseLfuCache(LfuCache cache) {
        ListHead<LfuNode> plfuList = cache.lfuList;
        // for_each_entry_safe(pCurLfuNode, pNextLfuNode, plfuList, lfuLink)
        for (ListHead<LfuNode> cur = plfuList.next, next = cur.next; cur != plfuList; cur = next, next = cur.next) {
            LfuNode pCurLfuNode = containerOf(cur);
            RemoveFromList(pCurLfuNode.lfuLink);
            //
            ListHead<ItemNode> pListWithSameFreq = pCurLfuNode.listWithSameFreq;
            for (ListHead<ItemNode> c = pListWithSameFreq.next, nx = c.next; c != pListWithSameFreq; c = nx, nx = c.next) {
                ItemNode pCurItemNode = containerOf(c);
                RemoveFromList(pCurItemNode.freqLink);
            }
        }
    }

    // TBD: a better hash function needed
    private static long GetHashValue(long key) {
        return key;
    }

    /*
        Create a LfuNode, which is a node in the lfuList.
        Each lfuNode itself has a list which contains the ItemNodes with the same access frequency.
     */
    private static LfuNode CreateLfuNode(long freq) {
        LfuNode newLfuNode = new LfuNode();
        newLfuNode.freq = freq;
        newLfuNode.n = 0;
        InitListHead(newLfuNode.lfuLink);
        InitListHead(newLfuNode.listWithSameFreq);
        return newLfuNode;
    }

    /*
        Add a new ItemNode into the LfuCache.
        (1) Insert it at the front of the listWithSameFreq where freq is 1.
        (2) Insert it at the front of its corresponding hashtable bucket.
     */
    private static void AddNewItemNode(LfuCache cache, long key, long value, LfuNode pLfuNode) {
        ItemNode pItemNode = new ItemNode();
        pItemNode.key = key;
        pItemNode.value = value;
        pItemNode.freq = 1;
        pItemNode.pLfuNode = pLfuNode;

        AddToFront(pLfuNode.listWithSameFreq, pItemNode.freqLink);
        pLfuNode.n++;
        assert pLfuNode.freq == 1;
        long i = GetHashValue(key) % cache.capacity;
        AddToFront(cache.buckets[(int) i], pItemNode.bucketLink);
        cache.num_of_keys++;
    }

    /*
        Increase the access frequency fo pCur by 1. 
        Remove it from its current listWithSameFreq. 
        Move it to the listWithSameFreq which has the frequency (old freq of pCur + 1).
        Create a new LfuNode if needed.
     */
    private static void UpdateLfuList(ListHead<LfuNode> lfuList, ItemNode pCur) {
        // curList is the head node of the list with the same frequency
        LfuNode pCurLfuNode = pCur.pLfuNode;
        LfuNode pNextLfuNode = null;
        if (!IsTailNode(lfuList, pCurLfuNode.lfuLink)) {
            pNextLfuNode = containerOf(pCurLfuNode.lfuLink.next);
        }

        // NOTE: like the C version, pCur.pLfuNode is not updated after the move (kept as is).
        pCur.freq++;
        RemoveFromList(pCur.freqLink);
        pCurLfuNode.n--;
        if (pCurLfuNode.n == 0) {
            RemoveFromList(pCurLfuNode.lfuLink);
        }

        if (pNextLfuNode != null && pNextLfuNode.freq == pCur.freq) {
            AddToFront(pNextLfuNode.listWithSameFreq, pCur.freqLink);
            pNextLfuNode.n++;
        } else {
            LfuNode newLfuNode = CreateLfuNode(pCur.freq);
            AddToFront(newLfuNode.listWithSameFreq, pCur.freqLink);
            newLfuNode.n++;
            if (pNextLfuNode != null) {
                InsertNode(pNextLfuNode.lfuLink.prev, newLfuNode.lfuLink, pNextLfuNode.lfuLink);
            } else {
                AddToTail(lfuList, newLfuNode.lfuLink);
            }
        }
    }

    /*
        Remove one ItemNode from the cache.
        (1) Remove it from the listWithSameSeq. 
        (2) Remove it from the hashtable bucket.
     */
    private static void RemoveOneKeyFromCache(LfuCache cache) {
        // the first LfuNode in Lfulist, in ascending order by frequency
        LfuNode pCurLfuNode = containerOf(cache.lfuList.next);
        // the last item in the list with the same frequency
        ItemNode pItemNode = containerOf(pCurLfuNode.listWithSameFreq.prev);

        RemoveFromList(pItemNode.bucketLink);
        RemoveFromList(pItemNode.freqLink);
        pCurLfuNode.n--;
        if (pCurLfuNode.n == 0) {
            RemoveFromList(pCurLfuNode.lfuLink);
        }
        cache.num_of_keys--;
    }

    /*
        Print the lfuList in the Lfu Cache.

        TBD: print the hashtable.
     */
    public static void PrintLfuCache(LfuCache cache, String info) {
        ListHead<LfuNode> plfuList = cache.lfuList;
        System.out.printf("\n\n\n--------  %s(): %s -----------\n\n", "PrintLfuCache", info);
        //
        for (ListHead<LfuNode> cur = plfuList.next; cur != plfuList; cur = cur.next) {
            LfuNode pCurLfuNode = containerOf(cur);
            System.out.printf("\t ======  freq = %d, n = %d ====== \n\n", pCurLfuNode.freq, pCurLfuNode.n);
            //
            ListHead<ItemNode> pListWithSameFreq = pCurLfuNode.listWithSameFreq;
            for (ListHead<ItemNode> c = pListWithSameFreq.next; c != pListWithSameFreq; c = c.next) {
                ItemNode pCurItemNode = containerOf(c);
                System.out.printf("\t\t key = %d, value = %d\n", pCurItemNode.key, pCurItemNode.value);
            }
        }
    }

    /*
        Put a pair of (key, value) into the hashtable. 
        If @key exists, both its value and access frequency are updated. 

        If the cache is full, remove one ItemNode which has the least access frequency. 
        If there is a tie, remove the Tail node (least recently used) in the listWithSameFreq.

        Add new ItemNode and update the lfuList. 
     */
    public static void LfuCachePut(LfuCache cache, long key, long value) {
        long index = GetHashValue(key) % cache.capacity;

        ListHead<ItemNode> pList = cache.buckets[(int) index];
        //
        for (ListHead<ItemNode> cur = pList.next, next = cur.next; cur != pList; cur = next, next = cur.next) {
            ItemNode pCur = containerOf(cur);
            if (pCur.key == key) {
                pCur.value = value;
                UpdateLfuList(cache.lfuList, pCur);
                return;
            }
        }

        if (cache.num_of_keys == cache.capacity) {
            // remove one node from the cache
            RemoveOneKeyFromCache(cache);
        }

        LfuNode pLfuNode = null;
        if (cache.num_of_keys > 0) {
            pLfuNode = containerOf(cache.lfuList.prev);
            if (pLfuNode.freq != 1) {
                pLfuNode = null;
            }
        }
        // If there is no LfuNode which has the frequency 1
        if (pLfuNode == null) {
            pLfuNode = CreateLfuNode(1);
            AddToFront(cache.lfuList, pLfuNode.lfuLink);
        }
        AddNewItemNode(cache, key, value, pLfuNode);
    }

    /*
        If found
            pValue[0] = foundValue      (*pValue = foundValue in C)
            update the access frequency.
            return true
        else
            return false
     */
    public static boolean LfuCacheGet(LfuCache cache, long key, long[] pValue) {
        long index = GetHashValue(key) % cache.capacity;

        ListHead<ItemNode> pList = cache.buckets[(int) index];
        //
        for (ListHead<ItemNode> cur = pList.next, next = cur.next; cur != pList; cur = next, next = cur.next) {
            ItemNode pCur = containerOf(cur);
            if (pCur.key == key) {
                UpdateLfuList(cache.lfuList, pCur);
                pValue[0] = pCur.value;
                return true;
            }
        }
        return false;
    }
}
