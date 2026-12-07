/*
    Java port of Stack.c / Stack.h: a stack based on a linked list.

    STACK_ITEM_T is long (typedef long STACK_ITEM_T in Stack.h).
    Java has no free(): unreachable nodes are reclaimed by the garbage collector.
 */
public class Stack {
    // the definition of a node in a linked list
    static class StackNode {
        StackNode next;
        long item;
    }

    // The type definition of our Stack (based on a linked list)
    // the top element on stack;
    // i.e., the first element in the linked list
    StackNode top;
    // number of elements on stack
    long n;

    // Test whether the stack is empty
    static boolean StackIsEmpty(Stack pStack) {
        return pStack.n == 0;
    }

    // Create a stack
    static Stack CreateStack() {
        Stack pStack = new Stack();
        // empty stack
        pStack.n = 0;
        pStack.top = null;
        return pStack;
    }

    /*
        Release the heap space

                    ----------            ----------         ----------         ----------
      pStack -----> top         ------>     next      ------>  next      .....   next: NULL
                    n                       item               item              item
                    ----------            ----------         ----------         ----------
                   struct Stack           StackNode          StackNode           StackNode
                                            ^                 ^
                                            ^                 ^
                                            ^                 ^
                                            cur               tmp

        (In Java, unlinking the nodes is enough; the garbage collector frees them.)
     */
    static void ReleaseStack(Stack pStack) {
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
      pStack -----> top         ------>     next      ------>  next      .....   next: NULL
                    n                       item               item              item
                    ----------            ----------         ----------         ----------
                   struct Stack           StackNode          StackNode           StackNode


                             ----------
              pNode ---->     next
                              item
                             ----------
                            StackNode

     */
    static void StackPush(Stack pStack, long item) {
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
      pStack -----> top         ------>     next      ------>  next      .....   next: NULL
                    n                       item               item              item
                    ----------            ----------         ----------         ----------
                   struct Stack           StackNode          StackNode           StackNode
                                           ^
                                           ^
                                           ^
                                    StackNode *top

       (2)  After popping
                    ----------                               ----------          ----------
      pStack ----->   top        ----------------------->     next        .....   next: NULL
                       n                                      item                item
                    ----------                               ----------          ----------
                   struct Stack                              StackNode            StackNode
                                        ----------
                                         next
                                         item
                                        ----------
                                        StackNode
                                           ^
                                           ^
                                           ^
                                    StackNode *top
     */
    static long StackPop(Stack pStack) {
        assert !StackIsEmpty(pStack);
        // let 'top' point to the first node in the linked list
        StackNode top = pStack.top;
        // remove the first node from the linked list
        pStack.top = top.next;
        // decrease the number of elements by 1
        pStack.n--;
        // save the data in a local variable before the node becomes garbage
        long item = top.item;
        return item;
    }

    // Peek the top item without popping
    static long StackPeek(Stack pStack) {
        assert !StackIsEmpty(pStack);

        long item = pStack.top.item;
        return item;
    }

    // For debugging
    static void PrintStack(Stack pStack) {
        StackNode cur = pStack.top;
        System.out.printf("Stack: ");
        while (cur != null) {
            System.out.printf("%d", cur.item);
            cur = cur.next;
            if (cur != null) {
                System.out.printf(" --> ");
            }
        }
        System.out.printf("\n");
    }
}
