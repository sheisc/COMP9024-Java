/*
    Different token kinds (the Java counterpart of tokens.txt in the C version).

    In C, tokens.txt is included twice with different TOKEN(kind, name) macros,
    once to define the enum TokenKind and once to define the array tokenNames[] in lex.c.
    In Java, an enum constant can carry its name directly.
 */
public enum TokenKind {
    // TK_NA,  Not Available,just place-holder
    TK_NA(""),
    TK_ADD("+"),
    TK_SUB("-"),
    TK_MUL("*"),
    TK_DIV("/"),
    TK_ID("id"),
    TK_COMMA(","),
    TK_NUM("num"),
    TK_INT("long"),
    TK_LPAREN("("),
    TK_RPAREN(")"),
    TK_LBRACKET("["),
    TK_RBRACKET("]"),
    TK_EOF("EOF"),
    TK_LBRACE("{"),
    TK_RBRACE("}"),
    TK_ASSIGN("="),
    TK_SEMICOLON(";"),
    TK_IF("if"),
    TK_ELSE("else"),
    TK_WHILE("while"),
    TK_RETURN("return"),
    TK_DO("do"),

    //	In fact, we need to define AstNodeKind for AstNode, not TokenKind here.
    //	But to keep it simple, we do use TokenKind for AstNode->op.
    TK_ARRAY("[]"),
    TK_FUNCTION("()"),
    TK_POINTER("*"),
    TK_COMPOUND("{}"),
    TK_GLOBAL_DECL_STMT("globalDeclStmt"),
    TK_LOCAL_DECL_STMT("localDeclStmt"),
    TK_LABEL("label"),
    TK_INPUT("input"),
    TK_OUTPUT("output"),
    TK_GLOBAL_DECL_STMTS("globalDeclStmts"),
    TK_CALL("call"),
    TK_FUNC("func");

    // the token name, e.g., "+" for TK_ADD
    final String tokenName;

    TokenKind(String tokenName) {
        this.tokenName = tokenName;
    }
}
