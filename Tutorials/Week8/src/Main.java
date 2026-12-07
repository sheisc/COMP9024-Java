public class Main {

    static void PrintNodeInfo(BiTree.BiTreeNode pNode) {
        System.out.printf("Visiting %s\n", pNode.value.name);
        pNode.visited = 1;
    }

    public static void main(String[] args) {

        // Create a binary tree
        BiTree.BiTreeNode root = BiTree.CreateBinaryTree();

        // create a sub-directory 'images' (if it is not present) in the current directory
        Sys.system("mkdir -p images");

        // remove the *.dot and *.png files in the directory 'images'
        //Sys.system("rm -f images/*.dot images/*.png");

        //BiTree.GenOneImage(root, "OurBiTree", "images/OurBiTree", 0);

        System.out.printf("*****************  PreOrderTraversal() **********************\n");
        BiTree.PreOrderTraversal(root, Main::PrintNodeInfo);
        System.out.printf("\n\n");

        System.out.printf("*****************  InOrderTraversal() **********************\n");
        BiTree.InOrderTraversal(root, Main::PrintNodeInfo);
        System.out.printf("\n\n");


        System.out.printf("*****************  PostOrderTraversal() **********************\n");
        BiTree.PostOrderTraversal(root, Main::PrintNodeInfo);
        System.out.printf("\n\n");

        System.out.printf("*****************  PreOrderTraversal2() **********************\n");
        BiTree.ResetNodeState(root);
        BiTree.PreOrderTraversal2(root, Main::PrintNodeInfo);
        System.out.printf("\n\n");

        System.out.printf("*****************  InOrderTraversal2() **********************\n");
        BiTree.ResetNodeState(root);
        // (__LINE__ + 1) and __FILE__ in C: the current line number + 1 and the source file name
        System.out.printf("After completing the code in Q1-Q5 (BiTree.java), please also uncomment line %d in %s:\n\n", (new Throwable().getStackTrace()[0].getLineNumber() + 1), "src/" + new Throwable().getStackTrace()[0].getFileName());
        //BiTree.InOrderTraversal2(root, Main::PrintNodeInfo);
        System.out.printf("\n\n");

        System.out.printf("*****************  PostOrderTraversal2() **********************\n");
        BiTree.ResetNodeState(root);
        BiTree.PostOrderTraversal2(root, Main::PrintNodeInfo);
        System.out.printf("\n\n");

        // Free the heap memory
        BiTree.ReleaseBinaryTree(root);
    }
}
