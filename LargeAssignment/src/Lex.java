import java.io.InputStream;
import java.io.PrintStream;
import java.util.function.IntSupplier;

/*
    Lexical analysis (the Java counterpart of lex.h and lex.c).
 */
public class Lex {
    // Max length of an identifier (e.g., a function or variable name)
    public static final int MAX_ID_LEN = 127;

    // end of file
    public static final int SCC_EOF = -1;

    /*
        token value
            name:   name for id, e.g, "year"
            numVal: value of an integer, e.g., 2024
     */
    public record Value(String name, long numVal) {
        public static final Value EMPTY = new Value("", 0);
    }

    // A token is like an English word.
    // But a token = (token kind, token value)
    // For example, 300 and 400 are of the same token kind (i.e., TK_NUM),
    // but with different values.
    public record Token(TokenKind kind, Value value) {
    }

    // A structure for describing the input/output file information.
    public static class SccIOFileInfo {
        // e.g., "./tests/Factorial.scc"
        public String inputFileName;
        // current line in the open sccSrcFile (e.g., "./tests/Factorial.scc")
        public int curLine;
        // e.g., sccSrcFile = fopen("./tests/Factorial.scc", "r")
        public InputStream sccSrcFile;
        // sccAssemblyFile = fopen("./tests/Factorial.scc.s", "w")
        public PrintStream sccAssemblyFile;
    }

    private record KeywordInfo(TokenKind kind, String name) {
    }

    private static final SccIOFileInfo sccIOFileInfo = new SccIOFileInfo();
    private static int curChar = ' ';
    // The function used to get the next char (a function pointer NEXT_CHAR_FUNC in C)
    private static IntSupplier NextChar = Lex::defaultNextChar;
    // FIXME: consistency with TokenKind.java
    private static final KeywordInfo[] keywords = {
        new KeywordInfo(TokenKind.TK_INT, "long"), new KeywordInfo(TokenKind.TK_IF, "if"),
        new KeywordInfo(TokenKind.TK_ELSE, "else"), new KeywordInfo(TokenKind.TK_WHILE, "while"),
        new KeywordInfo(TokenKind.TK_INPUT, "input"), new KeywordInfo(TokenKind.TK_OUTPUT, "output"),
        new KeywordInfo(TokenKind.TK_RETURN, "return"), new KeywordInfo(TokenKind.TK_DO, "do")};

    // a global variable in C
    public static Token curToken;

    //----------------------------------------------------------------------

    // Read the next token from the input file and save it in the global variable curToken.
    // (the macro NEXT_TOKEN in C)
    public static void NEXT_TOKEN() {
        curToken = GetToken();
    }

    /*
      If @id is a keyword in scc (see the keywords[] in Lex.java)
        return its kind (such as TK_INT, TK_IF, TI_WHILE, ...)
      else
        @id is a TK_ID.
     */
    private static TokenKind GetKeywordKind(String id) {
        for (KeywordInfo keyword : keywords) {
            if (id.equals(keyword.name())) {
                return keyword.kind();
            }
        }
        return TokenKind.TK_ID;
    }

    // Test whether ch is a white space character
    private static boolean IsWhiteSpace(int ch) {
        return ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r';
    }

    // isalpha(), isdigit(), isalnum() in the "C" locale (ASCII only)
    private static boolean isalpha(int ch) {
        return (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
    }

    private static boolean isdigit(int ch) {
        return ch >= '0' && ch <= '9';
    }

    private static boolean isalnum(int ch) {
        return isalpha(ch) || isdigit(ch);
    }

    // Default function for get next char.
    private static int defaultNextChar() {
        return SCC_EOF;
    }

    // Get the token kind for a single character such as '+', '-' , ...
    // See TokenKind.java
    private static TokenKind GetTokenKindOfChar(int ch) {
        for (TokenKind tk : TokenKind.values()) {
            if (tk.tokenName.length() == 1 && tk.tokenName.charAt(0) == ch) {
                return tk;
            }
        }
        return TokenKind.TK_NA;
    }

    public static SccIOFileInfo GetSccIOFileInfo() {
        return sccIOFileInfo;
    }

    // Get the token name of a token kind
    public static String GetTokenName(TokenKind tk) {
        return tk.tokenName;
    }

    // Get a token (like an English word, but a token consists of a kind and a value.)
    public static Token GetToken() {
        TokenKind kind;
        String name = "";
        long numVal = 0;
        while (true) { // TryAgain:
            // skip white space
            while (IsWhiteSpace(curChar)) {
                if (curChar == '\n') {
                    sccIOFileInfo.curLine++;
                }
                curChar = NextChar.getAsInt();
            }
            if (curChar == SCC_EOF) {
                kind = TokenKind.TK_EOF;
            } else if (isalpha(curChar) || curChar == '_') { // id or keyword
                StringBuilder sb = new StringBuilder();
                do {
                    sb.append((char) curChar);
                    curChar = NextChar.getAsInt();
                } while ((isalnum(curChar) || curChar == '_') && sb.length() < MAX_ID_LEN);
                name = sb.toString();
                // check whether it is a keyword or not
                kind = GetKeywordKind(name);
            } else if (isdigit(curChar)) { // number
                // FIXME:
                //  checking integer overflow;
                //  no "unary plus or minus" yet;
                //  decimal only.
                kind = TokenKind.TK_NUM;
                do {
                    numVal = numVal * 10 + (curChar - '0');
                    curChar = NextChar.getAsInt();
                } while (isdigit(curChar));
                name = Long.toString(numVal);
            } else { // '+','-','*','/',...
                kind = GetTokenKindOfChar(curChar);
                if (kind != TokenKind.TK_NA) {
                    name = String.valueOf((char) curChar);
                    curChar = NextChar.getAsInt();
                    // It is a line comment "//" when two '/' found.
                    if (kind == TokenKind.TK_DIV && curChar == '/') {
                        // skip the comments between "//" and '\n' (or the end of file)
                        do {
                            curChar = NextChar.getAsInt();
                        } while (curChar != '\n' && curChar != SCC_EOF);
                        name = "";
                        continue; // goto TryAgain
                    }
                } else {
                    Error.Error("Out of scc's alphabet: char '%c' or '0x%x'", curChar, curChar);
                    curChar = NextChar.getAsInt();
                    continue; // goto TryAgain
                }
            }
            return new Token(kind, new Value(name, numVal));
        }
    }

    // Init our scanner
    public static void InitLexer(IntSupplier next) {
        if (next != null) {
            NextChar = next;
        }
        sccIOFileInfo.curLine = 1;
    }
}
