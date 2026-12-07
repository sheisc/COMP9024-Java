import java.util.function.IntSupplier;

/*
    Java port of lex.h / lex.c (and tokens.txt).
 */
public class Lex {

    // Max length of an identifier (e.g., a function or variable name)
    public static final int MAX_ID_LEN = 127;

    // end of file (C's EOF)
    public static final int EOF = -1;

    // token value
    public static class Value {
        // e.g, "year", "t0", "t1", "+", "-", "*", "/", "(", ")", ...
        public String name = "";
        // value of an integer, e.g., 2024
        public long numVal;

        public Value copy() {
            Value v = new Value();
            v.name = name;
            v.numVal = numVal;
            return v;
        }
    }

    /*
        An enum is a custom data type where users can assign names to constants.
        Using enums makes it easier for programmers to learn,
        understand, and maintain the program.

        In C, the token kinds and names are defined in tokens.txt and expanded
        with the TOKEN(kind, name) macro. In Java, each enum constant carries its name.

        //  Token Kind, Token Name
     */
    public enum TokenKind {
        // TK_NA,  Not Available,just place-holder
        TK_NA("NotAvailable"),
        TK_ADD("+"),
        TK_SUB("-"),
        TK_MUL("*"),
        TK_DIV("/"),
        // number
        TK_NUM("num"),
        // open/left parenthesis
        TK_LPAREN("("),
        // close/right parenthesis
        TK_RPAREN(")"),
        // end of file
        TK_EOF("EOF");

        final String tokenName;

        TokenKind(String name) {
            this.tokenName = name;
        }
    }

    // A token is like an English word.
    // But a token = (token kind, token value)
    // For example, 300 and 400 are of the same token kind (i.e., TK_NUM),
    // but with different values.
    public static class Token {
        public TokenKind kind = TokenKind.TK_NA;
        public Value value = new Value();
    }

    // C: typedef int (*NEXT_CHAR_FUNC)(void);  -> java.util.function.IntSupplier

    private static int curChar = ' ';

    // Default function for get next char.
    private static int defaultNextChar() {
        return EOF;
    }

    private static IntSupplier NextChar = Lex::defaultNextChar;

    // the global variable curToken in C
    public static Token curToken = new Token();

    // Read the next token from the input and save it in curToken.
    // (the NEXT_TOKEN macro in C)
    public static void NEXT_TOKEN() {
        curToken = GetToken();
    }

    ////////////////////////////////////////////////////////////////////////

    // Test whether ch is a white space character
    private static boolean IsWhiteSpace(int ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
    }

    private static boolean isdigit(int ch) {
        return ch >= '0' && ch <= '9';
    }

    // Get the token kind for a single character such as '+', '-' , '*', '/'
    private static TokenKind GetTokenKindOfChar(int ch) {
        for (TokenKind tk : TokenKind.values()) {
            if (tk.tokenName.length() == 1 && tk.tokenName.charAt(0) == ch) {
                return tk;
            }
        }
        return TokenKind.TK_NA;
    }

    // Get the token name of a token kind
    public static String GetTokenName(TokenKind tk) {
        return tk.tokenName;
    }

    public static void Expect(TokenKind tk) {
        if (curToken.kind == tk) {
            NEXT_TOKEN();
        } else {
            Error.Error("\"%s\" expected", GetTokenName(tk));
        }
    }

    // Get a token (like an English word, but a token consists of a kind and a
    // value.)
    public static Token GetToken() {
        Token token = new Token();

        // skip white space
        while (IsWhiteSpace(curChar)) {
            curChar = NextChar.getAsInt();
        }

        if (curChar == EOF) { // end of file
            token.kind = TokenKind.TK_EOF;
        } else if (isdigit(curChar)) { // number
            // FIXME:
            // checking integer overflow;
            long numVal = 0;
            token.kind = TokenKind.TK_NUM;
            do {
                numVal = numVal * 10 + (curChar - '0');
                curChar = NextChar.getAsInt();
            } while (isdigit(curChar));
            token.value.numVal = numVal;
            token.value.name = String.format("%d", numVal);
        } else { // '+','-','*','/'
            token.kind = GetTokenKindOfChar(curChar);
            if (token.kind != TokenKind.TK_NA) {
                token.value.name = String.valueOf((char) curChar);
                curChar = NextChar.getAsInt();
            } else {
                Error.Error("Out of our alphabet: char '%c' or '0x%x'", curChar, curChar);
            }
        }
        return token;
    }

    // Init our scanner
    public static void InitLexer(IntSupplier next) {
        if (next != null) {
            NextChar = next;
        }
    }
}
