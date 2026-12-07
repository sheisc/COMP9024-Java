public class Main {

    public static void main(String[] args) {
        // create a sub-directory 'images' (if it is not present) in the current directory
        Array2Dot.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Array2Dot.system("rm -f images/*.dot images/*.png");


        String text = "acaadaaaababaaba";
        String pattern = "aaba";
        BoyerMooreBadChar.boyerMooreBadChar(pattern, text);

        text = "aaaabaaaa";
        pattern = "aaa";
        BoyerMooreBadChar.boyerMooreBadChar(pattern, text);


        BoyerMooreBadChar.boyerMooreBadChar("aabaabaab", "aaaabaaaabaabaabaa");

        BoyerMooreBadChar.boyerMooreBadChar("caba", "ddcabacc");
    }
}
