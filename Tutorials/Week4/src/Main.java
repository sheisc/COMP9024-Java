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
    // static final String srcCode = "3000 + (1000 + 2000) * 2 + 6 * 4";
    static final String srcCode = "9000 + (6 * 4)";

    // 'static int i' inside NextCharFromMem() in C
    static int i = 0;

    // get the next char from memory
    static int NextCharFromMem() {
        /*
            A valid C string requires the presence of a terminating "null character";
            a Java String knows its length, so we return EOF at the end of the string.
         */
        if (i >= srcCode.length()) {
            return Lex.EOF;
        }
        int ch = srcCode.charAt(i);
        i++;
        return ch;
    }

// #if 0
/*
    // get the next char from an input file
    static int NextCharFromInputFile() {
        // Java's System.in.read() is similar to C's fgetc(stdin):
        // it returns the next byte (0-255), or -1 (EOF) on end of file.
        try {
            return System.in.read();
        } catch (java.io.IOException e) {
            return Lex.EOF;
        }
    }
*/
// #endif

    public static void main(String[] args) {
        // The source code to be parsed
        System.out.printf("\"%s\" \n\n", srcCode);
        // Initialize the lexical analysis
        Lex.InitLexer(Main::NextCharFromMem);
        // Get the first token
        Lex.NEXT_TOKEN();
        // Create a tree by parsing the arithmetic expression
        Expr.AstExprNode expr = Expr.Expression();
        Lex.Expect(TokenKind.TK_EOF);
        // Perform a postorder traversal of the tree
        long result = Expr.EvalExpression(expr);
        // Output the result
        System.out.printf("\neval(\"%s\") == %d\n", srcCode, result);
        // Free the heap memory
        Expr.ReleaseAstExpr(expr);
    }
}
