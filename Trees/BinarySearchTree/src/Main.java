public class Main {

    static void PrintNodeInfo(BiTree.BiTreeNode pNode) {
        System.out.printf("%s ", pNode.value.name);
        // For debugging
        System.out.flush();
        pNode.visited = true;
    }

    // C: static long cnt (a static local variable in main())
    static long cnt = 0;

    // C: "#if 0 ... #endif" around the BiTreeSearch() test; change it to true after Q1-Q5
    static final boolean TEST_BI_TREE_SEARCH = false;

    public static void main(String[] args) {
        // Create an empty binary tree.
        // 'root' is a pointer variable whose address (&root) is passed to BiTreeInsert()/BiTreeDelete()
        BiTree.BiTreeNodePtrVar root = new BiTree.BiTreeNodePtrVar(null);

        // create a sub-directory 'images' (if it is not present) in the current directory
        BiTree.system("mkdir -p images");

        // remove the *.dot and *.png files in the directory 'images'
        BiTree.system("rm -f images/*.dot images/*.png");

        /*
         'nums[]' contains the pre-order traversal of the following binary search tree.

                           50
                        /      \
                      20        70
                     /  \      /  \
                    10  30    60  100
                          \        /
                          40      90
                                 /
                                80
         */
        System.out.printf("*******************************  Testing BiTreeInsert() *******************************\n\n\n");
        long[] nums = {50, 20, 10, 30, 40, 70, 60, 100, 90, 80};
        for (int i = 0; i < nums.length; i++) {
            BiTree.BiTreeInsert(root, nums[i], null);

            //root.set(BiTree.BiTreeInsert2(root.get(), nums[i], null));

            System.out.printf("After inserting %d \n", nums[i]);

            System.out.printf("*****************  InOrderTraversal() **********************\n");
            BiTree.InOrderTraversal(root.get(), Main::PrintNodeInfo);
            System.out.printf("\n\n");

            cnt++;
            BiTree.GenOneImage(root.get(), "BiTreeBiTreeInsert", "images/BiTreeBiTreeInsert", cnt);
        }
        System.out.printf("\n");

        BiTree.BiTreeNode node = null;
        if (TEST_BI_TREE_SEARCH) {
            System.out.printf("\n\n\n*******************************  Testing BiTreeSearch() *******************************\n\n\n");
            long targetVal = 80;

            System.out.printf("After completing the code in Q1-Q5 (BiTree.java), please also uncomment line %d in %s:\n\n",
                              new Throwable().getStackTrace()[0].getLineNumber() + 2, "src/Main.java");
            //node = BiTree.BiTreeSearch(root.get(), targetVal);
            if (node != null) {
                System.out.printf("Found: BiTreeSearch(root, %d) == %d\n\n", node.value.numVal, targetVal);
            } else {
                System.out.printf("Not Found: BiTreeSearch(root, %d) == NULL\n\n", targetVal);
            }
        }

        //
        node = BiTree.BiTreeMinValueNode(root.get());

        if (node != null) {
            System.out.printf("BiTreeMinValueNode(root) == %d\n\n", node.value.numVal);
        }

        System.out.printf("\n\n\n*******************************  Testing BiTreeDelete() *******************************\n\n\n");
        cnt = 0;
        BiTree.GenOneImage(root.get(), "BiTreeDelete", "images/BiTreeDelete", cnt);
        for (int i = 0; i < nums.length; i++) {
            BiTree.BiTreeDelete(root, root, nums[i]);

            //root.set(BiTree.BiTreeDelete2(root.get(), nums[i]));

            System.out.printf("After deleting %d \n", nums[i]);
            System.out.printf("*****************  InOrderTraversal() **********************\n");
            BiTree.InOrderTraversal(root.get(), Main::PrintNodeInfo);
            System.out.printf("\n\n");

            //cnt++;
            //BiTree.GenOneImage(root.get(), "BiTreeDelete", "images/BiTreeDelete", cnt);
        }
        System.out.printf("\n");

        // Free the heap memory
        BiTree.ReleaseBinaryTree(root.get());
    }
}
