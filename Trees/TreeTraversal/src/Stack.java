/*
    A stack based on a singly linked list (Java port of Stack.c).

    In C, STACK_ITEM_T is BiTreeNodePtr; here the stack is generic.
 */
public class Stack<T> {
    // the definition of a node in a linked list
    private static final class StackNode<T> {
        StackNode<T> next;
        T item;
    }

    // the top element on stack;
    // i.e., the first element in the linked list
    private StackNode<T> top;
    // number of elements on stack
    private long n;

    // Test whether the stack is empty
    public static <T> boolean StackIsEmpty(Stack<T> pStack) {
        return pStack.n == 0;
    }

    // Create a stack
    public static <T> Stack<T> CreateStack() {
        Stack<T> pStack = new Stack<>();
        // empty stack
        pStack.n = 0;
        pStack.top = null;
        return pStack;
    }

    /*
        Release the stack.
        In Java, the garbage collector reclaims the nodes; we only drop the references.
     */
    public static <T> void ReleaseStack(Stack<T> pStack) {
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
    public static <T> void StackPush(Stack<T> pStack, T item) {
        StackNode<T> pNode = new StackNode<>();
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
     */
    public static <T> T StackPop(Stack<T> pStack) {
        assert !StackIsEmpty(pStack);
        // let 'top' point to the first node in the linked list
        StackNode<T> top = pStack.top;
        // remove the first node from the linked list
        pStack.top = top.next;
        // decrease the number of elements by 1
        pStack.n--;
        return top.item;
    }

    // Peek the top item without popping
    public static <T> T StackPeek(Stack<T> pStack) {
        assert !StackIsEmpty(pStack);
        return pStack.top.item;
    }
}
