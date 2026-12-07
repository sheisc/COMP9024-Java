public class Main {
    public static void main(String[] args) {
        // create a sub-directory 'images' (if it is not present) in the current directory
        system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        system("rm -f images/*.dot images/*.png");

        SelectionSort.TestSelectionSort();
    }

    /*
        A stand-in for C's system(): run the command via /bin/sh and wait for it.
     */
    static int system(String command) {
        try {
            Process p = new ProcessBuilder("sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (java.io.IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }
}
