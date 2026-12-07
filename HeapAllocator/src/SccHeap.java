import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/***************************************************************************************
                A customized heap allocator.   (Java port of SccHeap.c / SccHeap.h)

  (1) Based on a free memory-block list (i.e., a singly linked list)

  (2) Some low-level pointer arithmetic involved.

  (3) long OurMalloc(long size);

  (4) void OurFree(long addr);

  (5) Please complete the code in Q1-Q10 in this file.

  (6) Refer to the comments in TestSccHeap.java for an overview.

  ------------------------------------------------------------------------------------
  What is emulated in Java (Java has no pointers):

    - The C array 'static char heap[HEAP_SIZE]' is a little-endian java.nio.ByteBuffer.

    - A pointer is a 'long' holding an emulated (fake) address.
      The heap starts at the fake address HEAP_BASE (0x55797dcdc040, the address shown in
      the README); address 0 is NULL.

    - heap_size_t (unsigned long in C) is an 8-byte 'long'; SIZEOF_HEAP_SIZE_T == sizeof(heap_size_t).

    - Pointer arithmetic is byte-based on these addresses, e.g.
          C:    (heap_size_t *)((char *)cur + n)      Java:   cur + n
          C:    ptr + 1    (heap_size_t *ptr)          Java:   ptr + SIZEOF_HEAP_SIZE_T
          C:    *ptr = val (heap_size_t *ptr)          Java:   writeHeapSize(ptr, val)

    - A 'struct HeapMemBlock *cur' is just an address; its fields are accessed via
          C:    cur->size          Java:  getSize(cur)        cur->size = v   Java: setSize(cur, v)
          C:    cur->next          Java:  getNext(cur)        cur->next = v   Java: setNext(cur, v)

    - Accessing memory outside the emulated heap (e.g. via a NULL pointer) throws
      SegmentationFault, which stands in for the SIGSEGV crash of the C program.
  ------------------------------------------------------------------------------------

                                                                COMP9024
 ***************************************************************************************/
public class SccHeap {

    //
    private static final int HEAP_SIZE = (4 * 1024);

    //
    private static final long RESIDUE = 8;

    // see the comments for STACK_SIZE_ALIGNED() in src/emit.c
    private static final int ALIGN = 3;

    private static long ROUND(long s) {
        return (((1 << ALIGN) - 1) + (s)) & (~((1 << ALIGN) - 1));
    }

    // sizeof(heap_size_t)
    private static final long SIZEOF_HEAP_SIZE_T = 8;

    // NULL
    private static final long NULL = 0;

    // The (fake) address of heap[0]
    private static final long HEAP_BASE = 0x55797dcdc040L;

    // use it as heap space via OurMalloc() and OurFree()
    private static final ByteBuffer heap = ByteBuffer.allocate(HEAP_SIZE).order(ByteOrder.LITTLE_ENDIAN);

    // whether the heap allocator has been initialized
    private static boolean init = false;

    /*
        Thrown when the program accesses memory outside the emulated heap
        (the C program would crash with "Segmentation fault").
     */
    public static final class SegmentationFault extends RuntimeException {
        private static final long serialVersionUID = 1L;

        SegmentationFault(long addr) {
            super(String.format("Segmentation fault (emulated): invalid memory access at address 0x%x", addr));
        }
    }

    ///////////////////////////////// emulated memory access /////////////////////////////////

    private static int offsetOf(long addr) {
        if (addr < HEAP_BASE || addr + SIZEOF_HEAP_SIZE_T > HEAP_BASE + HEAP_SIZE) {
            throw new SegmentationFault(addr);
        }
        return (int) (addr - HEAP_BASE);
    }

    // *ptr, where ptr is a 'heap_size_t *'
    private static long readHeapSize(long ptr) {
        return heap.getLong(offsetOf(ptr));
    }

    // *ptr = val, where ptr is a 'heap_size_t *'
    private static void writeHeapSize(long ptr, long val) {
        heap.putLong(offsetOf(ptr), val);
    }

    /*
        Represents a free memory block in the linked list.

        struct HeapMemBlock {
            // The size of the memory block managed, including the 'next' field, but excluding the 'size' field.
            heap_size_t size;               // offset 0
            // Pointing to its successor
            struct HeapMemBlock *next;      // offset 8
        };
     */
    private static final long OFFSET_OF_SIZE = 0;
    private static final long OFFSET_OF_NEXT = 8;

    // cur->size
    private static long getSize(long blk) {
        return readHeapSize(blk + OFFSET_OF_SIZE);
    }

    // cur->size = size
    private static void setSize(long blk, long size) {
        writeHeapSize(blk + OFFSET_OF_SIZE, size);
    }

    // cur->next
    private static long getNext(long blk) {
        return readHeapSize(blk + OFFSET_OF_NEXT);
    }

    // cur->next = next
    private static void setNext(long blk, long next) {
        writeHeapSize(blk + OFFSET_OF_NEXT, next);
    }

    ///////////////////////////////////////////////////////////////////////////////////////////

    // struct HeapMemBlock *first;
    private static long first;

    // Initialize the heap allocator
    private static void initialHeap() {
        first = HEAP_BASE;  // (struct HeapMemBlock *)&heap
        // excluding the memory occupied by the 'size' field
        setSize(first, HEAP_SIZE - SIZEOF_HEAP_SIZE_T);
        setNext(first, NULL);
    }

    /*

      1. The OurMalloc() function allocates @size bytes and returns a pointer to the allocated memory.

      2. The memory allocated is not initialized.

     */
    private static long OurMalloc(long size) {
        if (!init) {
            init = true;
            initialHeap();
        }
        if (size <= 0)
            return NULL;
        //
        long alignedSize = ROUND(size);

        // struct HeapMemBlock *cur = NULL, *pre = NULL;
        long cur = NULL, pre = NULL;
        // heap_size_t *ptr = NULL;
        long ptr = NULL;

        for (cur = first; cur != NULL; pre = cur, cur = getNext(cur)) {
            if (getSize(cur) >= alignedSize) {
                if (getSize(cur) >= (alignedSize + RESIDUE + SIZEOF_HEAP_SIZE_T)) {
                    /*
                    When the memory block is large enough after cutting,
                        just cut (alignedSize + sizeof(heap_size_t)) bytes of memory from the end of the block.

                        (1) alignedSize bytes of memory will be returned and used as heap memory.

                        (2) sizeof(heap_size_t) bytes of memory will be used to
                            save the size of memory returned (i.e., alignedSize).

                            In this way, when the allocated memory is returned via OurFree(long addr),
                            our heap allocator can know its size (i.e., alignedSize).

                            Please refer to:

                                private static void OurFree(long addr).

                    Q1. Reset cur->size to be (cur->size - alignedSize - sizeof(heap_size_t)).
                    Q2. Let ptr be (heap_size_t *)((char *)cur + cur->size + sizeof(heap_size_t)),
                        i.e., skipping the HeapMemBLock managed by cur.
                    Q3. Save the value of alignedSize into the memory location pointed to by ptr.

                    (In Java: use getSize()/setSize(), byte-based address arithmetic on 'long' addresses,
                     SIZEOF_HEAP_SIZE_T and writeHeapSize(); see the header comment of this file.)
                    */

                    ////////////////////////////////////////////////////////////////////////////////////
                    //
                    //    Please read the above comments first and then complete the following code.
                    //
                    ////////////////////////////////////////////////////////////////////////////////////

                    // Q1. ___________________
                    // Q2. ___________________
                    // Q3. ___________________

                    // return (ptr + 1);   in C, i.e., skip the heap_size_t pointed to by ptr
                    return ptr + SIZEOF_HEAP_SIZE_T;
                } else {
                    /*
                    When the memory block is not large, no cutting is performed any more.
                    Just remove cur from the linked list.

                    If pre is NULL (i.e., cur is the first node in the list),
                        reset first (i.e., the original second node now becomes the first node)
                    else
                        let cur's successor be pre's successor.
                    */
                    if (pre == NULL) {
                        first = getNext(first);
                    } else {
                        setNext(pre, getNext(cur));
                    }
                    // return (char *)cur + sizeof(heap_size_t);
                    return cur + SIZEOF_HEAP_SIZE_T;
                }
            }
        }
        return NULL;
    }

    /*
        If the two nodes are adjacent,
          merge them into one node.
     */
    private static void mergeIfAdjacent(long one, long two) {
        if (one > two) {
            long tmp = one;
            one = two;
            two = tmp;
            //System.out.printf("one > two\n");
        }
        long cptr = one;   // char *cptr = (char *)one;
        if (cptr + getSize(one) + SIZEOF_HEAP_SIZE_T == two) {
            /*
                When @two is merged into @one,
                sizeof(heap_size_t) bytes of memory space occupied by its field 'size'
                can be released and used as heap space.

                So, we have
                    one->size += two->size + sizeof(heap_size_t);
            */
            setSize(one, getSize(one) + getSize(two) + SIZEOF_HEAP_SIZE_T);
            setNext(one, getNext(two));
        }
    }

    /*

      The OurFree() function frees the memory space pointed to by @addr,
      which must have been returned by a previous call to OurMalloc().

      If addrs is NULL, no operation is performed.

     */
    private static void OurFree(long addr) {
        if (addr == NULL)
            return;

        long ptr = addr;  // heap_size_t *ptr = (heap_size_t *)addr;
        // Let freedNode point to the memory block:   (struct HeapMemBlock *)(ptr - 1)
        long freedNode = ptr - SIZEOF_HEAP_SIZE_T;
        // Initialize its next field to be NULL.
        setNext(freedNode, NULL);
        /*
                    WARNING

            The field freeNode->size has already been set to 'alignedSize' in OurMalloc().
            and it will be used in mergeIfAdjacent().
        */

        // If the free memory block list is empty, then just need to insert the node
        if (first == NULL) {
            first = freedNode;
            return;
        }

        long pre = NULL, cur = NULL;
        /*
        1. When the control flow gets here, we are sure that 'first' is not NULL

        2. The linked list is sorted by ascending memory block addresses (from low to high).

        3. The following loop tries to insert the freedNode into the linked list.
       */
        assert (first != NULL);
        for (cur = first; cur != NULL; pre = cur, cur = getNext(cur)) {
            if (cur > freedNode) { // The insert point found
                if (pre == NULL) {
                    /*
                    When pre is NULL (no predecessor node),
                        cur is the first node in the list.

                    Q4. Let the freedNode be the new first node.
                    Q5. Let cur be the successor of freedNode
                    Q6. Merge freedNode and cur if they are adjacent
                    */
                    ////////////////////////////////////////////////////////////////////////////////////
                    //
                    //    Please read the above comments first and then complete the following code (Q4-Q6).
                    //
                    ////////////////////////////////////////////////////////////////////////////////////

                    // Q4. ___________________
                    // Q5. ___________________
                    // Q6. ___________________
                } else {
                    /*
                    When pre is not NULL,
                        cur is not the first node in the list.

                    Let us insert freedNode into the position between pre and cur.

                    Q7. Let freedNode be the successor of pre
                    Q8. Let cur be the successor of freedNode
                    Q9. Merge freedNode and cur if they are adjacent
                    Q10. Merge pre and freedNode if they are adjacent
                    */
                    ////////////////////////////////////////////////////////////////////////////////////
                    //
                    //    Please read the above comments first and then complete the following code (Q7-Q10).
                    //
                    ////////////////////////////////////////////////////////////////////////////////////

                    // Q7. ___________________
                    // Q8. ___________________
                    // Q9. ___________________
                    // Q10. __________________
                }
                return;
            }
        }
        /*
            1. When the control flow reaches here, it means that
            no insert point has been found in the above loop.

            2. It also means the freedNode should be inserted at the end of the linked list.
            (i.e., its memory address is larger than that of any node in the list).

            3. The variable 'pre' must point to the last node of the linked list
            after the above loop.
        */
        assert (pre != NULL);
        setNext(pre, freedNode);
        mergeIfAdjacent(pre, freedNode);
    }

    /*
      For testing.
     */
    public static void printList() {
        if (!init) {
            init = true;
            initialHeap();
        }
        long cur = first;
        for (; cur != NULL; cur = getNext(cur)) {
            System.out.printf("[0x%x,%d]", cur, getSize(cur));
            if (getNext(cur) != NULL)
                System.out.printf("-->");
            else
                System.out.printf("\n");
        }
    }

    /*
      if USE_OUR_MALLOC_FREE is true
          Use OurMalloc() and OurFree()
      else
          (C: use malloc() and free() in the C library; not available in this Java emulation)
     */
    private static final boolean USE_OUR_MALLOC_FREE = true;

    public static long SccMalloc(long size) {
        if (USE_OUR_MALLOC_FREE) {
            return OurMalloc(size);
        } else {
            throw new UnsupportedOperationException("malloc() is not available in the Java emulation");
        }
    }

    public static void SccFree(long addr) {
        if (USE_OUR_MALLOC_FREE) {
            OurFree(addr);
        } else {
            throw new UnsupportedOperationException("free() is not available in the Java emulation");
        }
    }
}
