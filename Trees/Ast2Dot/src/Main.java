/*
                    How to use

    $ make

    $ ./main

    "3000 + (1000 + 2000) * 2 + 6 * 4"

    t1 = 1000 + 2000
    t2 = t1 * 2
    t0 = 3000 + t2
    t4 = 6 * 4
    t3 = t0 + t4

    eval("3000 + (1000 + 2000) * 2 + 6 * 4") == 9024

 */
public class Main {

    // scc source code in memory
    private static final String srcCode = "3000 + (1000 + 2000) * 2 + 6 * 4";
    //private static final String srcCode = "9000 + (6 * 4)";

    // C: static int i (a static local variable in NextCharFromMem())
    private static int i = 0;

    // get the next char from memory
    private static int NextCharFromMem() {
        /*
            A valid C string requires the presence of a terminating "null character"
            (a character with ASCII value 0, usually represented by the character
           literal '\0' ). In Java, we check the end of the String instead.
         */
        if (i >= srcCode.length()) {
            i++;
            return Lex.EOF;
        }
        int ch = srcCode.charAt(i);
        i++;
        return ch;
    }

    /*
    // get the next char from an input file (disabled with "#if 0" in C)
    private static int NextCharFromInputFile() {
        // C: int ch = fgetc(stdin);
        try {
            return System.in.read();   // -1 (EOF) on end of file
        } catch (java.io.IOException e) {
            return Lex.EOF;
        }
    }
    */

    public static void main(String[] args) {
        // create a sub-directory 'images' (if it is not present) in the current directory
        Expr.system("mkdir -p images");
        // remove the *.dot and *.png files in the directory 'images'
        Expr.system("rm -f images/*.dot images/*.png");

        // The source code to be parsed
        System.out.printf("\"%s\" \n\n", srcCode);
        // Initialize the lexical analysis
        Lex.InitLexer(Main::NextCharFromMem);
        // Get the first token
        Lex.NEXT_TOKEN();
        // Create a tree by parsing the arithmetic expression
        Expr.AstExprNode expr = Expr.Expression();
        Lex.Expect(Lex.TokenKind.TK_EOF);

        Expr.BiTreeGenOneImage(expr, "BiTree", "images/BiTree", 0);

        // Perform a postorder traversal of the tree
        long result = Expr.EvalExpression(expr, expr);
        // Output the result
        System.out.printf("\neval(\"%s\") == %d\n", srcCode, result);
        // Free the heap memory
        Expr.ReleaseAstExpr(expr);
    }
}
