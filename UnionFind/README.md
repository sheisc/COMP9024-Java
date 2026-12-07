> **Java port.** This is the Java (OpenJDK 25, standard library only) port of the C version.
> Build with `make` (runs `javac -d build src/*.java` and creates the wrapper script `./main`), run with `./main`, clean with `make clean`.
> The C code shown below lives in `src/*.java` (one class per C module, entry point `src/Main.java`).
> Pointer addresses (&parents[i]) used as dot node names are emulated with fake addresses (identityHashCode-based base + i*8). `make clean` also removes images/*.dot.

# Disjoint Sets

``` sh
/*******************************************************************
                    Disjoint Sets 

    1.  DisjointSetsUnion()

    2.  DisjointSetsFind()

                                             COMP9024

 *******************************************************************/
``` 

## Introduction

###  make view

**Ensure that you have executed 'make' and './main' before 'make view'.**


```sh
UnionFind$ make view
find ./images -name "*.png" | sort | xargs feh -g 1024x768 &
```

**Click on the window of 'feh' or use your mouse scroll wheel to view images**.

Here, **feh** is an image viewer available in [CSE VLAB](https://vlabgateway.cse.unsw.edu.au/).


| Initial | 
|:-------------:|
| <img src="images/DisjointSets_0000.png" width="50%" height="50%"> |  

| Union(0, 2) | 
|:-------------:|
| <img src="images/DisjointSets_0001.png" width="50%" height="50%"> | 


| Union(4, 2) | 
|:-------------:|
| <img src="images/DisjointSets_0002.png" width="50%" height="50%"> | 


| Union(3, 1) | 
|:-------------:|
| <img src="images/DisjointSets_0003.png" width="50%" height="50%"> | 

| Union(3, 4) | 
|:-------------:|
| <img src="images/DisjointSets_0004.png" width="50%" height="50%"> | 

| Find(3) with path compression | 
|:-------------:|
| <img src="images/DisjointSets_0005.png" width="50%" height="50%"> | 

### Data Structures

```C
struct DisjointSets {
    /*
        If parents[i] == i, 
            node i is the representative of a disjoint set.
        
        It points to an array; node parents[i] is the parent of node i
     */
    DJSET_INT_T *parents;
    /*
        When parents[i] == i,
            ranks[i] is approximately the height of the tree (representing a disjoint set).
        Due to path compression in find(), the height is not precise enough.
        That is why it is named as rank, rather than height.
     */
    DJSET_INT_T *ranks;
    // total number of nodes
    DJSET_INT_T n;
};
```
