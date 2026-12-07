import java.io.IOException;
import java.io.PrintWriter;

/**
 * Java port of Trie.c/Trie.h
 *
 * In C, "typedef struct TrieNode *Trie;", so a Trie is a reference to its root TrieNode.
 * Here, class Trie plays the role of struct TrieNode (and of the pointer type Trie).
 *
 * C's "ValueType *pVal" output parameter is emulated by a one-element array (String[] pVal).
 *
 * In the generated *.dot files, C prints node addresses with "%p".
 * Java has no pointers, so each node gets a fake address when it is created
 * (0x5555555596b0 + k * 0x270 for the k-th created node, 0x270 being the malloc'ed size of a TrieNode).
 */
public final class Trie {

    // typedef char *ValueType;  ===> String

    // from '0' to 'z'
    // (from 48  to  122)
    private static final int ALPHABET_SIZE = 75;
    private static final char FIRST_CHAR = '0';

    // Test whether it represents the last char in a key?
    private boolean wordEnd;
    // value for a key when wordEnd == true
    private String value;
    // from '0' to 'z' in ASCII table
    private final Trie[] kids = new Trie[ALPHABET_SIZE];

    // fake address, used in place of C's "%p"
    private final long fakeAddr;
    private static long nodeCount = 0;
    private static final long FAKE_HEAP_ADDR = 0x5555555596b0L;
    private static final long SIZEOF_MALLOCED_NODE = 0x270;

    private Trie() {
        fakeAddr = FAKE_HEAP_ADDR + nodeCount * SIZEOF_MALLOCED_NODE;
        nodeCount++;
    }

    // C's assert() (always checked here, unlike Java's 'assert' which is disabled by default)
    private static void check(boolean cond) {
        if (!cond) {
            throw new AssertionError();
        }
    }

    //////////////////////////////////// Java String ////////////////////////////////////////////////

    /*
        Java strings are immutable, so "copying" a string just shares it;
        "releasing" is done by the garbage collector.
     */
    private static String copyString(String str) {
        return str;
    }

    private static void releaseString(String str) {
        // nothing to do: garbage collected
    }

    private static String copyValue(String value) {
        return copyString(value);
    }

    private static void releaseValue(String value) {
        releaseString(value);
    }


    ////////////////////////////////////   Trie //////////////////////////////////////////////////


    // free memory associated with Trie
    public static void releaseTrie(Trie t) {
        if (t != null) {
            for (int i = 0; i < ALPHABET_SIZE; i++) {
                releaseTrie(t.kids[i]);
                t.kids[i] = null;
            }
            if (t.value != null) {
                releaseValue(t.value);
                t.value = null;
            }
        }
    }

    /*
        Create a Trie node
     */
    private static Trie createTrieNode() {
        Trie pNode = new Trie();
        pNode.wordEnd = false;
        pNode.value = null;
        for (int i = 0; i < ALPHABET_SIZE; i++) {
            pNode.kids[i] = null;
        }
        return pNode;
    }

    // #if 0
    // public static Trie createTrie() {
    //     return null;
    // }
    //
    // /*
    //     Insert
    //  */
    // public static Trie trieInsert(Trie t, String key, String value) {
    //     if (t == null) {
    //         t = createTrieNode();
    //     }
    //     if (key.isEmpty()) {
    //         t.wordEnd = true;
    //         t.value = copyValue(value);
    //     } else {
    //         int i = key.charAt(0) - FIRST_CHAR;
    //         check((i >= 0) && (i < ALPHABET_SIZE));
    //         t.kids[i] = trieInsert(t.kids[i], key.substring(1), value);
    //     }
    //     return t;
    // }
    // #endif

    // create an empty Trie
    public static Trie createTrie() {
        // Create a trie node, representing the special string prefix "", an empty string
        return createTrieNode();
    }

    /*
        Insert
     */
    public static Trie trieInsert(Trie t, String key, String value) {
        check(t != null);
        Trie curNode = t;
        int ptr = 0;
        /*
            ptr ---> "ear"

            "ear" can be seen as:

                    "" + "a" + "b" + "c"

            We use four nodes to represent "ear" in a Trie.
         */
        while (true) {
            if (ptr < key.length()) {
                int i = key.charAt(ptr) - FIRST_CHAR;
                check((i >= 0) && (i < ALPHABET_SIZE));
                if (curNode.kids[i] == null) {
                    curNode.kids[i] = createTrieNode();
                }
                curNode = curNode.kids[i];
                ptr++;
            } else { // the end of the string
                curNode.wordEnd = true;
                curNode.value = copyValue(value);
                break;
            }
        }
        return t;
    }

    /*
       searchKey() returns true when it finds the key in the Trie.
               It will also stores the value in pVal[0].

       searchKey() returns false when the key doesn't exist.
     */
    public static boolean searchKey(Trie t, String key, String[] pVal) {
        // if (t == null) {
        //     return false;
        // }

        check(t != null);
        Trie curNode = t;
        int ptr = 0;
        //
        while (ptr < key.length()) {
            int i = key.charAt(ptr) - FIRST_CHAR;
            check((i >= 0) && (i < ALPHABET_SIZE));
            if (curNode.kids[i] == null) {
                return false;
            }
            curNode = curNode.kids[i];
            ptr++;
        }
        //
        if (curNode.wordEnd) {
            if (pVal != null) {
                pVal[0] = curNode.value;
            }
            return true;
        } else {
            return false;
        }
    }

    /*
       longestPrefixMatch() returns true when it finds the longest prefix match in the Trie.
               It will also stores the value in pVal[0].

       longestPrefixMatch() returns false when the key doesn't exist.
     */
    public static boolean longestPrefixMatch(Trie t, String key, String[] pVal) {
        // if (t == null) {
        //     return false;
        // }
        check(t != null);
        Trie curNode = t;
        int ptr = 0;

        String valueFound = null;
        if (t.wordEnd) {
            valueFound = t.value;
        }
        // Try to find the longest prefix match
        while (ptr < key.length()) {
            int i = key.charAt(ptr) - FIRST_CHAR;
            check((i >= 0) && (i < ALPHABET_SIZE));
            //
            if (curNode.kids[i] == null) {
                break;
            } else if (curNode.kids[i].wordEnd) {
                valueFound = curNode.kids[i].value;
            }
            curNode = curNode.kids[i];
            ptr++;
        }
        //
        if (valueFound != null) {
            if (pVal != null) {
                pVal[0] = valueFound;
            }
            return true;
        } else {
            return false;
        }
    }

    //////////////////////////// Trie2Dot ////////////////////////////////////////

    public static void trieGenOneImage(Trie root, String graphName, String fileName, long seqNo) {
        String dotFileName = String.format("%s_%04d.dot", fileName, seqNo);
        String pngFileName = String.format("%s_%04d.png", fileName, seqNo);

        trie2Dot(root, dotFileName, graphName);

        String command = String.format("dot -T png %s -o %s", dotFileName, pngFileName);

        //System.out.printf("%s\n", command);

        // Execute the command in a child process (fork() + exec() on Linux)
        system(command);
    }

    // fake "%p"
    private static String addr(Trie node) {
        return String.format("0x%x", node.fakeAddr);
    }

    private static void printOneNode(PrintWriter dotFile, Trie curNode, char ch) {
        String wordEndStr = "";
        if (curNode.wordEnd) {
            wordEndStr = "[color=red]";
        }
        //
        dotFile.printf("\"%s\" [label=\"%c\"] %s\n", addr(curNode), ch, wordEndStr);
    }

    private static void printTrieInDot(PrintWriter dotFile, Trie curNode, Trie parent) {

        if (curNode != null) {
            if (parent == null) {
                printOneNode(dotFile, curNode, ' ');
            }
            for (int i = 0; i < ALPHABET_SIZE; i++) {
                if (curNode.kids[i] != null) {
                    printOneNode(dotFile, curNode.kids[i], (char) (FIRST_CHAR + i));
                    // Print one edge
                    dotFile.printf("\"%s\" -> {\"%s\"}\n",
                                   addr(curNode),
                                   addr(curNode.kids[i]));
                    printTrieInDot(dotFile, curNode.kids[i], curNode);
                }
            }
        }
    }

    /*
        digraph TrieInsert {
        "0x587a961a42a0" -> {"0x587a961a4390"}
        "0x587a961a4390" -> {"0x587a961a4480"}
        "0x587a961a4480" -> {"0x587a961a4570"}
        ...
        "0x587a961a4570" [label="r"] [color=red]
        }
     */
    public static void trie2Dot(Trie root, String filePath, String graphName) {
        /*
            FIXME:  check sanity of the parameters.
         */
        try (PrintWriter dotFile = new PrintWriter(filePath, "UTF-8")) {
            dotFile.printf("digraph %s {\n", graphName);

            printTrieInDot(dotFile, root, null);
            dotFile.printf("}\n");
        } catch (IOException e) {
            // like C's "if (dotFile)": silently skip when the file cannot be opened
        }
    }

    /**
     * Emulates C's system(): runs the command with /bin/sh -c and waits for it.
     */
    public static int system(String command) {
        System.out.flush();
        try {
            Process p = new ProcessBuilder("/bin/sh", "-c", command).inheritIO().start();
            return p.waitFor();
        } catch (IOException e) {
            return -1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }
}
