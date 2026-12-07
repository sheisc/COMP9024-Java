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

    // values
    private static final String[] meanings = {
        "the sense organ for hearing",
        "put into service",
        "a large primate that lacks a tail",
        "the plural noun of the word ape",
        "the planet on which we live",

        "the eastern part of the world",
        "an application, especially as downloaded by a user to a mobile device",
        "a playing card with a single spot on it",
        "happening or done before the usual or expected time",
        "a British nobleman",

        "the plural noun of the word ace",
        "a round fruit with firm, white flesh and a green, red, or yellow skin"
    };

    public static void main(String[] args) {
        long count = 0;
        HashMap pMap = HashMap.createHashMap();

        int n = words.length;
        if (n != meanings.length) {
            throw new AssertionError("n == meanings.length");
        }

        // create a sub-directory 'images' (if it is not present) in the current directory
        HashMap.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        HashMap.system("rm -f images/*.dot images/*.png");

        for (int i = 0; i < n; i++) {
            HashMap.hashMapPut(pMap, words[i], meanings[i]);
            //
            HashMap.genOneImage(pMap, "OurHashMap", "images/OurHashMap", count);
            count++;
        }

        // Demonstrate get and put
        String key = words[0];
        String value = HashMap.hashMapGet(pMap, key);
        if (value != null) {
            System.out.printf("\nThe meaning of \"%s\": %s\n", key, value);
        }

        System.out.printf("\nUpdating the meaning of \"%s\"", key);
        if (value != null) {
            HashMap.hashMapPut(pMap, key, "The sense organ for hearing");
        }

        value = HashMap.hashMapGet(pMap, key);
        if (value != null) {
            System.out.printf("\nThe meaning of \"%s\": %s\n", key, value);
        }

        key = "earl";
        System.out.printf("\nHashMapDelete(pMap, \"%s\")\n", key);
        HashMap.hashMapDelete(pMap, key);

        HashMap.genOneImage(pMap, "OurHashMap", "images/OurHashMap", count);
        count++;

        value = HashMap.hashMapGet(pMap, key);
        if (value == null) {
            System.out.printf("\nThe hash map does not contain the key \"%s\"\n\n", key);
        }

        for (int i = 0; i < n; i++) {
            value = HashMap.hashMapGet(pMap, words[i]);
            if (value == null) {
                System.out.printf("\t \"%s\" not found\n", words[i]);
            } else {
                System.out.printf("\t %s: %s\n", words[i], value);
            }
        }

        HashMap.releaseHashMap(pMap);
    }
}
