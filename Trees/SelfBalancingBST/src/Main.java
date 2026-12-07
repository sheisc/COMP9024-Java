import java.io.IOException;

public class Main {

    /*
        system() in C: execute a command in a child process (fork() + exec() on Linux) via /bin/sh
     */
    public static int system(String command) {
        System.out.flush();
        try {
            Process p = new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException | InterruptedException e) {
            return -1;
        }
    }

    public static void PrintNodeInfo(BiTree.BiTreeNode pNode) {
        System.out.printf("%s ", pNode.value.name());
        // For debugging
        System.out.flush();
        //pNode.visited = true;
    }

    public static void TestAVLTree(long[] nums, int n, long[] pCnt) {
        // Create an empty binary tree
        BiTree.RootPtr root = new BiTree.RootPtr();
        assert pCnt != null;

        System.out.printf("*******************************  Testing BiTreeInsert() *******************************\n\n\n");
        for (int i = 0; i < n; i++) {
            BiTree.BiTreeInsert(root, root, nums[i], null, pCnt);

            System.out.printf("After inserting %d \n", nums[i]);

            System.out.printf("----------------  InOrderTraversal() ----------------\n");
            BiTree.InOrderTraversal(root.get(), Main::PrintNodeInfo);
            System.out.printf("\n-----------------------------------------------------\n\n");

            pCnt[0]++;
            BiTree.GenOneImage(root.get(), "BiTreeBiTreeInsert", "images/BiTreeBiTreeInsert", pCnt[0]);
        }

        System.out.printf("\n\n\n*******************************  Testing BiTreeDelete() *******************************\n\n\n");

        BiTree.GenOneImage(root.get(), "BiTreeDelete", "images/BiTreeDelete", pCnt[0]);
        for (int i = 0; i < n; i++) {
            BiTree.BiTreeDelete(root, root, nums[i], pCnt);
            System.out.printf("After deleting %d \n", nums[i]);
            System.out.printf("----------------  InOrderTraversal() ----------------\n");
            BiTree.InOrderTraversal(root.get(), Main::PrintNodeInfo);
            System.out.printf("\n-----------------------------------------------------\n\n");

            pCnt[0]++;
            BiTree.GenOneImage(root.get(), "BiTreeDelete", "images/BiTreeDelete", pCnt[0]);
        }
        System.out.printf("\n");

        // Release the tree (the garbage collector frees the memory)
        BiTree.ReleaseBinaryTree(root.get());
    }

    public static void main(String[] args) {
        long[] cnt = {0};

        // create a sub-directory 'images' (if it is not present) in the current directory
        system("mkdir -p images");

        // remove the *.dot and *.png files in the directory 'images'
        system("rm -f images/*.dot images/*.png");


        long[] nums = {50, 20, 10, 30, 40, 70, 60, 100, 90, 80};
        //long[] nums = {10, 20, 30, 40, 50, 60, 70, 80, 90, 100};
        TestAVLTree(nums, nums.length, cnt);

        long[] LLnums = {30, 20, 10};
        TestAVLTree(LLnums, LLnums.length, cnt);

        long[] RRnums = {10, 20, 30};
        TestAVLTree(RRnums, RRnums.length, cnt);

        long[] LRnums = {30, 10, 20};
        TestAVLTree(LRnums, LRnums.length, cnt);

        long[] RLnums = {10, 30, 20};
        TestAVLTree(RLnums, RLnums.length, cnt);

        long[] nums201030 = {20, 10, 30};
        TestAVLTree(nums201030, nums201030.length, cnt);

        long[] nums203010 = {20, 30, 10};
        TestAVLTree(nums203010, nums203010.length, cnt);
    }
}
