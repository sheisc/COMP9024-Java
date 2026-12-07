import java.io.IOException;

public class Main {

    public static void PrintNodeInfo(BiTree.BiTreeNode pNode) {
        System.out.printf("Visiting %s\n", pNode.value.name());
        pNode.visited = true;
    }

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

    public static void main(String[] args) {

        // Create a binary tree
        BiTree.BiTreeNode root = BiTree.CreateBinaryTree();

        // create a sub-directory 'images' (if it is not present) in the current directory
        system("mkdir -p images");

        // remove the *.dot and *.png files in the directory 'images'
        //system("rm -f images/*.dot images/*.png");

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

        System.out.printf("*****************  PostOrderTraversal2() **********************\n");
        BiTree.ResetNodeState(root);
        BiTree.PostOrderTraversal2(root, Main::PrintNodeInfo);
        System.out.printf("\n\n");

        System.out.printf("*****************  NonRecursiveTraversal(Preorder) **********************\n");
        BiTree.NonRecursiveTraversal(root, Main::PrintNodeInfo, BiTree.NodeState.NS_FROM_UP);
        System.out.printf("\n\n");

        System.out.printf("*****************  NonRecursiveTraversal(Inorder) **********************\n");
        BiTree.NonRecursiveTraversal(root, Main::PrintNodeInfo, BiTree.NodeState.NS_FROM_LEFT);
        System.out.printf("\n\n");


        System.out.printf("*****************  NonRecursiveTraversal(Postorder) **********************\n");
        BiTree.NonRecursiveTraversal(root, Main::PrintNodeInfo, BiTree.NodeState.NS_FROM_RIGHT);
        System.out.printf("\n\n");

        // Release the tree (the garbage collector frees the memory)
        BiTree.ReleaseBinaryTree(root);
    }
}
