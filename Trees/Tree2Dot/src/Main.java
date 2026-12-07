public class Main {

    public static void main(String[] args) {
        // Create a binary tree
        BiTree.BiTreeNode root = BiTree.CreateBinaryTree();

        // create a sub-directory 'images' (if it is not present) in the current directory
        BiTree.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        BiTree.system("rm -f images/*.dot images/*.png");
        // generate one image
        BiTree.GenOneImage(root, "OurBiTree", "images/OurBiTree", 0);

        // Free the heap memory
        BiTree.ReleaseBinaryTree(root);
    }
}
