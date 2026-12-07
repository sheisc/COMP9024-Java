import java.util.function.IntSupplier;

/*
    Java port of lex.c / lex.h
 */
public class Lex {
    // Max length of an identifier (e.g., a function or variable name)
    static final int MAX_ID_LEN = 127;

    // end of file (EOF in <stdio.h>)
    static final int EOF = -1;

    // token value
    static class Value {
        // e.g, "year", "t0", "t1", "+", "-", "*", "/", "(", ")", ...
        String name = "";
        // value of an integer, e.g., 2024
        long numVal;
    }

    /*
        A token is like an English word.
        But a token = (token kind, token value)
        For example, 300 and 400 are of the same token kind (i.e., TK_NUM),
        but with different values.
     */
    record Token(TokenKind kind, Value value) {
    }

    // Define a function pointer type (NEXT_CHAR_FUNC in C): IntSupplier, i.e., int (*)(void)

    static int curChar = ' ';

    static IntSupplier NextChar = Lex::defaultNextChar;

    // the global variable curToken in C
    static Token curToken;

    ////////////////////////////////////////////////////////////////////////

    // Test whether ch is a white space character
    static boolean IsWhiteSpace(int ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
    }

    // Default function for get next char.
    static int defaultNextChar() { return EOF; }

    // Get the token kind for a single character such as '+', '-' , '*', '/'
    // See TokenKind.java (tokens.txt in C)
    static TokenKind GetTokenKindOfChar(int ch) {
        for (TokenKind tk : TokenKind.values()) {
            if ((tk.tokenName.length() == 1) && (tk.tokenName.charAt(0) == ch)) {
                return tk;
            }
        }
        return TokenKind.TK_NA;
    }

    // Get the token name of a token kind
    static String GetTokenName(TokenKind tk) { return tk.tokenName; }

    // Read the next token from the input and save it in curToken (the NEXT_TOKEN macro in C)
    static void NEXT_TOKEN() {
        curToken = GetToken();
    }

    static void Expect(TokenKind tk) {
        if (curToken.kind() == tk) {
            NEXT_TOKEN();
        } else {
            Error.Error("\"%s\" expected", GetTokenName(tk));
        }
    }

    static boolean isdigit(int ch) {
        return ch >= '0' && ch <= '9';
    }

    // Get a token (like an English word, but a token consists of a kind and a
    // value.)
    static Token GetToken() {
        TokenKind kind = TokenKind.TK_NA;
        Value value = new Value();

        // skip white space
        while (IsWhiteSpace(curChar)) {
            curChar = NextChar.getAsInt();
        }

        if (curChar == EOF) { // end of file
            kind = TokenKind.TK_EOF;
        } else if (isdigit(curChar)) { // number
            // FIXME:
            // checking integer overflow;
            long numVal = 0;
            kind = TokenKind.TK_NUM;
            do {
                numVal = numVal * 10 + (curChar - '0');
                curChar = NextChar.getAsInt();
            } while (isdigit(curChar));
            value.numVal = numVal;
            value.name = String.format("%d", numVal);
        } else { // '+','-','*','/'
            kind = GetTokenKindOfChar(curChar);
            if (kind != TokenKind.TK_NA) {
                value.name = String.valueOf((char) curChar);
                curChar = NextChar.getAsInt();
            } else {
                Error.Error("Out of our alphabet: char '%c' or '0x%x'", curChar, curChar);
            }
        }
        return new Token(kind, value);
    }

    // Init our scanner
    static void InitLexer(IntSupplier next) {
        if (next != null) {
            NextChar = next;
        }
    }
}
