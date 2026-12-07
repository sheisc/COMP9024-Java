/*
    A stack based on a linked list (STACK_ITEM_T is Maze.PositionInfo).

    The C function names (CreateStack(), StackPush(pStack, item), ...) are kept as static methods.
 */
public class Stack {
    // the definition of a node in a linked list
    static class StackNode {
        StackNode next;
        Maze.PositionInfo item;
    }

    // The type definition of our Stack (based on a linked list)

    // the top element on stack; 
    // i.e., the first element in the linked list
    StackNode top;
    // number of elements on stack
    long n;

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
                     Stack                StackNode          StackNode           StackNode   
                                            ^                 ^
                                            ^                 ^
                                            ^                 ^
                                            cur               tmp                        

        In C, each node is free()-ed.
        In Java, the garbage collector reclaims the nodes once they are unreachable;
        we unlink them to mirror the C code.
     */
    public static void ReleaseStack(Stack pStack) {
        StackNode cur = pStack.top;
        while (cur != null) {
            StackNode tmp = cur.next;
            cur.next = null;       // C: free(cur);
            cur = tmp;
        }
        pStack.top = null;         // C: free(pStack);
    }

    /*
        Push an item onto/at the top of the stack.
     
                    ----------            ----------         ----------         ----------      
      pStack -----> top         ------>     next      ------>  next      .....   next: null                           
                    n                       item               item              item          
                    ----------            ----------         ----------         ----------  
                     Stack                StackNode          StackNode           StackNode   
                          

                             ----------
              pNode ---->     next    
                              item     
                             ----------
                            StackNode

     */
    public static void StackPush(Stack pStack, Maze.PositionInfo item) {
        StackNode pNode = new StackNode();
        // save the item in the StackNode
        pNode.item = item;
        // Let the node referred to by pNode be the first node in the linked list        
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
                     Stack                StackNode          StackNode           StackNode  
                                           ^
                                           ^
                                           ^
                                    StackNode top  

       (2)  After popping
                    ----------                               ----------          ----------      
      pStack ----->   top        ----------------------->     next        .....   next: null              
                       n                                      item                item    
                    ----------                               ----------          ----------  
                     Stack                                   StackNode            StackNode   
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
    public static Maze.PositionInfo StackPop(Stack pStack) {
        assert !StackIsEmpty(pStack);
        // let 'top' refer to the first node in the linked list
        StackNode top = pStack.top;
        // remove the first node from the linked list
        pStack.top = top.next;
        // decrease the number of elements by 1
        pStack.n--;
        // save the data in a local variable on call stack (C: before calling free(top))
        Maze.PositionInfo item = top.item;
        // C: free(top); in Java, the node becomes garbage now
        return item;
    }

    // Peek the top item without popping
    public static Maze.PositionInfo StackPeek(Stack pStack) {
        assert !StackIsEmpty(pStack);

        Maze.PositionInfo item = pStack.top.item;
        return item;
    }
}
