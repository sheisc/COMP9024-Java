public class Main {

    static void PrintNodeInfo(BiTree.BiTreeNode pNode) {
        System.out.printf("%s ", pNode.value.name);
        // For debugging
        System.out.flush();
        pNode.visited = 1;
    }

    // 'static long cnt' inside main() in C
    static long cnt = 0;

    public static void main(String[] args) {
        // Create an empty binary tree
        // (BiTreeNodePtr root = NULL in C; NodePtrVar emulates a variable whose address &root can be taken)
        BiTree.NodePtrVar root = new BiTree.NodePtrVar();

            // create a sub-directory 'images' (if it is not present) in the current directory
        Sys.system("mkdir -p images");

        // remove the *.dot and *.png files in the directory 'images'
        Sys.system("rm -f images/*.dot images/*.png");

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

            System.out.printf("After inserting %d \n", nums[i]);

            System.out.printf("*****************  InOrderTraversal() **********************\n");
            BiTree.InOrderTraversal(root.ptr, Main::PrintNodeInfo);
            System.out.printf("\n\n");

            cnt++;
            BiTree.GenOneImage(root.ptr, "BiTreeBiTreeInsert", "images/BiTreeBiTreeInsert", cnt);
        }
        System.out.printf("\n");


        System.out.printf("\n\n\n*******************************  Testing BiTreeSearch() *******************************\n\n\n");
        long targetVal = 80;

        BiTree.BiTreeNode node = null;
        // (__LINE__ + 1) and __FILE__ in C: the current line number + 1 and the source file name
        System.out.printf("After completing the code in Q1-Q5 (BiTree.java), please also uncomment line %d in %s:\n\n", (new Throwable().getStackTrace()[0].getLineNumber() + 1), "src/" + new Throwable().getStackTrace()[0].getFileName());
        //node = BiTree.BiTreeSearch(root.ptr, targetVal);
        if (node != null) {
            System.out.printf("Found: BiTreeSearch(root, %d) == %d\n\n", node.value.numVal, targetVal);
        } else {
            System.out.printf("Not Found: BiTreeSearch(root, %d) == NULL\n\n", targetVal);
        }

        //
        node = BiTree.BiTreeMinValueNode(root.ptr);

        if (node != null) {
            System.out.printf("BiTreeMinValueNode(root) == %d\n\n", node.value.numVal);
        }

        System.out.printf("\n\n\n*******************************  Testing BiTreeDelete() *******************************\n\n\n");
        cnt = 0;
        BiTree.GenOneImage(root.ptr, "BiTreeDelete", "images/BiTreeDelete", cnt);
        for (int i = 0; i < nums.length; i++) {
            BiTree.BiTreeDelete(root, root, nums[i]);
            System.out.printf("After deleting %d \n", nums[i]);
            System.out.printf("*****************  InOrderTraversal() **********************\n");
            BiTree.InOrderTraversal(root.ptr, Main::PrintNodeInfo);
            System.out.printf("\n\n");

            //cnt++;
            //BiTree.GenOneImage(root.ptr, "BiTreeDelete", "images/BiTreeDelete", cnt);
        }
        System.out.printf("\n");

        // Free the heap memory
        BiTree.ReleaseBinaryTree(root.ptr);
    }
}
