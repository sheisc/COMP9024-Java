/*
    Java port of Stack.h / Stack.c

    A stack of long values (STACK_ITEM_T is long in C), based on a linked list.
    The C functions keep their names as static methods (StackPush(pStack, item), ...).
 */
public class Stack {

    // the definition of a node in a linked list
    private static final class StackNode {
        StackNode next;
        long item;
    }

    // the top element on stack;
    // i.e., the first element in the linked list
    private StackNode top;
    // number of elements on stack
    private long n;

    // Test whether the stack is empty
    public static boolean StackIsEmpty(Stack pStack) {
        return pStack.n == 0;
    }

    // Create a stack
    public static Stack CreateStack() {
        Stack pStack = new Stack();
        // empty stack
        pStack.n = 0;
        pStack.top = null;
        return pStack;
    }

    /*
        Release the heap space

                    ----------            ----------         ----------         ----------
      pStack -----> top         ------>     next      ------>  next      .....   next: null
                    n                       item               item              item
                    ----------            ----------         ----------         ----------
                    Stack                 StackNode          StackNode           StackNode
                                            ^                 ^
                                            ^                 ^
                                            ^                 ^
                                            cur               tmp

        In Java, the garbage collector reclaims the nodes; we just unlink them (like free() in C).
     */
    public static void ReleaseStack(Stack pStack) {
        StackNode cur = pStack.top;
        while (cur != null) {
            StackNode tmp = cur.next;
            cur.next = null;
            cur = tmp;
        }
        pStack.top = null;
        pStack.n = 0;
    }

    /*
        Push an item onto/at the top of the stack.

                    ----------            ----------         ----------         ----------
      pStack -----> top         ------>     next      ------>  next      .....   next: null
                    n                       item               item              item
                    ----------            ----------         ----------         ----------
                    Stack                 StackNode          StackNode           StackNode


                             ----------
              pNode ---->     next
                              item
                             ----------
                            StackNode

     */
    public static void StackPush(Stack pStack, long item) {
        StackNode pNode = new StackNode();
        // save the item in the StackNode
        pNode.item = item;
        // Let the node pointed to by pNode be the first node in the linked list
        pNode.next = pStack.top;
        pStack.top = pNode;
        // increase the number of elements by 1
        pStack.n++;
    }

    /*
       Pop the top item from the stack.

       (1)  Before popping
                    ----------            ----------         ----------         ----------
      pStack -----> top         ------>     next      ------>  next      .....   next: null
                    n                       item               item              item
                    ----------            ----------         ----------         ----------
                    Stack                 StackNode          StackNode           StackNode
                                           ^
                                           ^
                                           ^
                                    StackNode top

       (2)  After popping
                    ----------                               ----------          ----------
      pStack ----->   top        ----------------------->     next        .....   next: null
                       n                                      item                item
                    ----------                               ----------          ----------
                    Stack                                    StackNode            StackNode
                                        ----------
                                         next
                                         item
                                        ----------
                                        StackNode
                                           ^
                                           ^
                                           ^
                                    StackNode top
     */
    public static long StackPop(Stack pStack) {
        assert !StackIsEmpty(pStack);
        // let 'top' point to the first node in the linked list
        StackNode top = pStack.top;
        // remove the first node from the linked list
        pStack.top = top.next;
        // decrease the number of elements by 1
        pStack.n--;
        // the garbage collector reclaims the removed node (free(top) in C)
        return top.item;
    }

    // Peek the top item without popping
    public static long StackPeek(Stack pStack) {
        assert !StackIsEmpty(pStack);
        return pStack.top.item;
    }

    public static void PrintStack(Stack pStack) {
        StackNode cur = pStack.top;
        System.out.printf("Stack: ");
        while (cur != null) {
            System.out.printf("%d", cur.item);
            cur = cur.next;
            if (cur != null) {
                System.out.printf(" ");
            }
        }
        System.out.printf("\n");
    }

    /***********************  Iterator interface for a stack ******************/
    public static final class StackIterator {
        private StackNode pStackElement;
    }

    public static StackIterator GetIterator(Stack pStack) {
        StackIterator iterator = new StackIterator();
        iterator.pStackElement = pStack.top;
        return iterator;
    }

    public static boolean HasNext(StackIterator pIt) {
        StackNode cur = pIt.pStackElement;
        return cur != null;
    }

    public static long NextItem(StackIterator pIt) {
        StackNode cur = pIt.pStackElement;
        assert cur != null;
        long item = cur.item;
        pIt.pStackElement = cur.next;
        return item;
    }

    public static void TestIterator() {
        // Create a stack
        Stack pStack = CreateStack();
        // Push 20, 24, 90 in turn
        StackPush(pStack, 20);
        StackPush(pStack, 24);
        StackPush(pStack, 90);
        // Get an iterator of the stack
        StackIterator it = GetIterator(pStack);
        // visit each element of the stack: 90, 24, 20
        while (HasNext(it)) {
            long item = NextItem(it);
            System.out.printf("NextItem(it) = %d\n", item);
        }
        // All the elements are still on the stack
        PrintStack(pStack);
        // Release the heap space
        ReleaseStack(pStack);
    }
}
