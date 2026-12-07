/**
 * Java port of main.c
 */
public class Main {

    private static long imgCount = 1;

    private static final String[] words = { "ear", "apply", "ape", "apes", "earth",
                                            "east", "app",  "ace", "early", "earl",
                                            "aces" };

    // The meaning of each word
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

        "the plural noun of the word ace"
    };

    static void testDictionary() {
        Trie t = Trie.createTrie();

        int n = words.length;
        for (int i = 0; i < n; i++) {
            t = Trie.trieInsert(t, words[i], meanings[i]);
            Trie.trieGenOneImage(t, "TrieInsert", "images/TrieInsert", imgCount);
            imgCount++;
        }

        System.out.printf("Our dictionary contains the following items:\n\n");
        // ValueType value = NULL;  (value[0] plays the role of 'value', value plays '&value')
        String[] value = { null };
        for (int i = 0; i < n; i++) {
            if (Trie.searchKey(t, words[i], value)) {
                System.out.printf("%s\n\t%s\n", words[i], value[0]);
            }
        }
        System.out.printf("\n");

        String newWord = "nullpointer";
        if (!Trie.searchKey(t, newWord, value)) {
            System.out.printf("Our dictionary does not contain the word \"%s\"\n\n", newWord);
        } else {
            System.out.printf("%s\n\t%s\n", newWord, value[0]);
        }
        Trie.releaseTrie(t);
    }

    /*
        IP Address Lookup Using Trie

        ------------------------------------------------------
            IP Address (binary)        Action
        ------------------------------------------------------
            1xxxxxxx                   Block
            0xxxxxxx                   Forward
            1111xxxx                   Block and alarm
            000xxxxx                   Forward and alarm
        ------------------------------------------------------
     */

    private static final String[] ipPrefix = { "1", "0", "1111", "000"};

    private static final String[] actions = {"Block", "Forward", "Block and alarm", "Forward and alarm"};

    static void testLongestPrefixMatch() {
        Trie t = Trie.createTrie();
        int n = ipPrefix.length;
        for (int i = 0; i < n; i++) {
            t = Trie.trieInsert(t, ipPrefix[i], actions[i]);
            Trie.trieGenOneImage(t, "TrieInsert", "images/TrieInsert", imgCount);
            imgCount++;
        }
        // To be simple, only 8 bits are used here, rather than 32 bits in IPv4
        String[] ipAddrs = {"10000011", "00111111", "11110100", "11111000", "00011111"};
        String[] value = { null };
        for (int i = 0; i < ipAddrs.length; i++) {
            if (Trie.longestPrefixMatch(t, ipAddrs[i], value)) {
                System.out.printf("%s ---> %s\n", ipAddrs[i], value[0]);
            } else {
                System.out.printf("%s ---> NO Action Specified\n", ipAddrs[i]);
            }
        }
        Trie.releaseTrie(t);
    }


    public static void main(String[] args) {

        // create a sub-directory 'images' (if it is not present) in the current directory
        Trie.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Trie.system("rm -f images/*.dot images/*.png");

        testDictionary();
        testLongestPrefixMatch();
    }
}
