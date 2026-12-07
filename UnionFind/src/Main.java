/*
    Java port of main.c (UnionFind).
 */
public class Main {

    private static void TestDisjointSets() {
        DisjointSets djs = DisjointSets.CreateDisjointSets(5);

        DisjointSets.DisplayDisjointSets(djs);

        DisjointSets.DisjointSetsUnion(djs, 0, 2);
        DisjointSets.DisplayDisjointSets(djs);

        DisjointSets.DisjointSetsUnion(djs, 4, 2);
        DisjointSets.DisplayDisjointSets(djs);

        DisjointSets.DisjointSetsUnion(djs, 3, 1);
        DisjointSets.DisplayDisjointSets(djs);

        DisjointSets.DisjointSetsUnion(djs, 3, 4);
        DisjointSets.DisplayDisjointSets(djs);

        long rep = DisjointSets.DisjointSetsFind(djs, 3);
        DisjointSets.DisplayDisjointSets(djs);

        System.out.printf("DisjointSetsFind(djs, 3): %d\n", rep);

        DisjointSets.ReleaseDisjointSets(djs);
    }

    public static void main(String[] args) {
        System.out.printf("\n########################### TestDisjointSets() ######################\n\n\n");

        TestDisjointSets();
    }
}
