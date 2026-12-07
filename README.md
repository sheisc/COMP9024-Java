# COMP9024-Java

> This is a Java port of the COMP9024 C programs. Every directory that has a Makefile in the original
> repository has a matching Java project at the same path here. It needs a JDK (Java 25 was used, e.g.
> `sudo apt install openjdk-25-jdk-headless` on Ubuntu). Build and run with `make && ./main`.
> See each project's README for details; code snippets in those READMEs may still show the original C code.


<!--
As suggested by the [TIOBE Index](https://www.tiobe.com/tiobe-index/), Python and C stand out as the two most 
popular programming languages.

Python, introduced in COMP9021, provides a higher-level abstraction (e.g., garbage collection).
Known for its simplicity and versatility, Python has gained widespread adoption in various domains, 
from web development and software security to AI. 

On the other hand, C, renowned for its efficiency and control over hardware, remains a cornerstone in system programming (e.g., [Linux Kernel](https://github.com/torvalds/linux) and [Python Interpreter](https://github.com/python/cpython)) and embedded systems. 

Interestingly, the official Python interpreter, [CPython](https://github.com/python/cpython), is written in C.
-->

COMP9024 is a 2-in-1 course.  It consists of two parts:

1. The C Programming Language

2. Data Structures and Algorithms

Together, we have **Data Structures and Algorithms in C**.

But, we don’t have the luxury of learning the C programming language through traditional methods (like those used in [COMP1511](https://cgi.cse.unsw.edu.au/~cs1511/24T2/)).

It means:

- On one hand, you pay for one course but get the content of two (C + Data Structures and Algorithms).

- On the other hand, COMP9024 has a steep learning curve.

**Please work hard in Week 1 and harder after that**.

## Algorithm Visualization

A picture is more than a thousand words.

To aid understanding, we have visualized most of the algorithms (e.g., [Trees/Ast2Dot](./Trees/Ast2Dot/README.md), [Trees/RedBlackTree](./Trees/RedBlackTree/README.md), and [Randomised/Maze](./Randomised/Maze/README.md)) discussed in COMP9024.

|[EvalExpression("3000 + (1000 + 2000) * 2 + 6 * 4")](./Trees/Ast2Dot/README.md)|
|:-------------:|
| <img src="./Trees/Ast2Dot/diagrams/main.gif" width="80%" height="80%"> |

| [Red-Black Tree](./Trees/RedBlackTree/README.md) |
|:-------------:|
|<img src="./Trees/RedBlackTree/diagrams/main.gif" width="80%" height="80%"> |

| [Maze](./Randomised/Maze/README.md) |
|:-------------:|
| <img src="./Randomised/Maze/diagrams/main.gif" width="80%" height="80%"> |

## [Algorithms + Data Structures = Programs](https://en.wikipedia.org/wiki/Algorithms_%2B_Data_Structures_%3D_Programs)


Data structures are about how data is stored inside a computer for effective and efficient use. 


An algorithm is a step-by-step process for solving a problem within a finite amount of space and time. 


|       | Examples      | In C |
| :----- | :----------: | :----------: |
| Data Structures (data)| arrays, stacks, queues, linked lists, trees, graphs, ...   |  pointer, array, struct, ... |
| Algorithms (code)     | tree traversal, sorting, searching, graph traversal, ...  | expression, statement, function |


## Week 01

<a href="https://sheisc.github.io/slides/COMP9024/24T3/week01/slides.html" target="_blank">Introduction</a>


[COMP9024-Java/C/HelloWorld](./C/HelloWorld/README.md)

[COMP9024-Java/Sorting/BubbleSort](./Sorting/BubbleSort/README.md)


## Week 02 - 10

[COMP9024-Java/Stacks/Recursion](./Stacks/Recursion/README.md)

[COMP9024-Java/Stacks/Stack_LL](./Stacks/Stack_LL/README.md)

[COMP9024-Java/Queues/Queue_LL](./Queues/Queue_LL/README.md)

[COMP9024-Java/C/AccessMemory](./C/AccessMemory/README.md)

[COMP9024-Java/C/HowToMake](./C/HowToMake/README.md)

[COMP9024-Java/Trees/BiTree](./Trees/BiTree/README.md)

[COMP9024-Java/Trees/Str2Ast](./Trees/Str2Ast/README.md)

[COMP9024-Java/Complexity/Counting](./Complexity/Counting/README.md)

[COMP9024-Java/Graphs/Dot2Png](./Graphs/Dot2Png/README.md)

[COMP9024-Java/Graphs/DirectedGraph](./Graphs/DirectedGraph/README.md)

[COMP9024-Java/Graphs/UndirectedGraph](./Graphs/UndirectedGraph/README.md)

[COMP9024-Java/Graphs/DepthFirstSearch](./Graphs/DepthFirstSearch/README.md)

[COMP9024-Java/Graphs/Dijkstra](./Graphs/Dijkstra/README.md)

[COMP9024-Java/Graphs/BreadthFirstSearch](./Graphs/BreadthFirstSearch/README.md)

[COMP9024-Java/Graphs/CycleDetection](./Graphs/CycleDetection/README.md)

[COMP9024-Java/LargeAssignment](./LargeAssignment/README.md)

[COMP9024-Java/HeapAllocator](./HeapAllocator/README.md)

[COMP9024-Java/Trees/Tree2Dot](./Trees/Tree2Dot/README.md)

[COMP9024-Java/Trees/TreeTraversal](./Trees/TreeTraversal/README.md)

[COMP9024-Java/Trees/BinarySearchTree](./Trees/BinarySearchTree/README.md)

[COMP9024-Java/Trees/SelfBalancingBST](./Trees/SelfBalancingBST/README.md)

[COMP9024-Java/Strings/HashMap](./Strings/HashMap/README.md)

[COMP9024-Java/Strings/Trie](./Strings/Trie/README.md)

[COMP9024-Java/Strings/FormatString](./Strings/FormatString/README.md)

[COMP9024-Java/Randomised/Maze](./Randomised/Maze/README.md)

[COMP9024-Java/Randomised/TopologicalSort](./Randomised/TopologicalSort/README.md)


