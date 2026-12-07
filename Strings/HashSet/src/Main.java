/**
 * Java port of main.c
 */
public class Main {

    // keys
    private static final String[] words = {
        "ear", "apply", "ape", "apes", "earth",
        "east", "app", "ace", "early", "earl",
        "aces", "apple"
    };


    public static void main(String[] args) {
        long count = 0;
        HashSet pSet = HashSet.createHashSet();

        int n = words.length;

        // create a sub-directory 'images' (if it is not present) in the current directory
        HashSet.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        HashSet.system("rm -f images/*.dot images/*.png");

        for (int i = 0; i < n; i++) {
            HashSet.hashSetInsert(pSet, words[i]);
            HashSet.genOneImage(pSet, "OurHashSet", "images/OurHashSet", count);
            count++;
        }

        String key = "earl";

        if (HashSet.hashSetContains(pSet, key)) {
            System.out.printf("\tThe HashSet contains \"%s\"\n", key);
        }

        HashSet.hashSetDelete(pSet, key);
        HashSet.genOneImage(pSet, "OurHashSet", "images/OurHashSet", count);
        count++;

        System.out.printf("After HashSetDelete(pSet, key)\n");
        if (!HashSet.hashSetContains(pSet, key)) {
            System.out.printf("\tHashSet doesn't contain \"%s\"\n", key);
        }

        HashSet.releaseHashSet(pSet);
    }
}
