/*
    Java port of tokens.txt (and the TokenKind enum in lex.h).

    In C, tokens.txt is included twice with different definitions of the TOKEN() macro
    (once in lex.h to define the enum, once in lex.c to define tokenNames[]).
    In Java, an enum constant can carry its token name directly.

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

    TokenKind(String tokenName) {
        this.tokenName = tokenName;
    }
}
