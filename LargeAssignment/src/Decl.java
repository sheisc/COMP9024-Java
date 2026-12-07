/*************************************************************
 		Declaration
 				long id;

 (the Java counterpart of decl.h and decl.c)
 *************************************************************/
public class Decl {
    /*
        Declaration:
          long id;

        To declare a global variable or a local variable.
     */
    public static Expr.AstExprNode Declaration() {
        Expr.AstExprNode dec = null;
        Expr.Expect(TokenKind.TK_INT);
        if (Lex.curToken.kind() == TokenKind.TK_ID) {
            // FIXME: the default type is integer
            dec = Expr.CreateAstExprNode(TokenKind.TK_ID, Lex.curToken.value(), null, null);
            Lex.NEXT_TOKEN();
        } else {
            Expr.Expect(TokenKind.TK_ID);
        }
        return dec;
    }

    private static final String SYMBOL_TABLE_OUTPUT_FMT = "# %12s        %s";

    private static void OutputGlobalVarInfo(Expr.AstExprNode globalVar) {
        Emit.EmitComments("\n");
        Emit.EmitComments("# ----------------------------");
        Emit.EmitComments(SYMBOL_TABLE_OUTPUT_FMT, "AccessName", "Global Var");
        Emit.EmitComments("# ----------------------------");

        Emit.EmitComments(SYMBOL_TABLE_OUTPUT_FMT, Expr.GetNodeNameInAssembly(globalVar),
                          Expr.GetNodeNameInIR(globalVar));
        Emit.EmitComments("# ----------------------------");
        Emit.EmitComments("\n");
    }

    /*
        Generate assembly code for a global variable (only supporting long integers).


        Put it in the data section (global area) in the assembly file.

        Example:
            long year;

        Assembly:

        .data
          .comm	year, 8

        ------------------------------------------------------------------------------

        .comm
                Declares a common memory area for data that is not initialized.
                For a global variable.
        .lcomm
                Declares a local common memory area for data that is not initialized.
                For a static variable.
        Syntax

        .comm symbol, length

     */
    public static void EmitGlobalDeclarationNode(Expr.AstExprNode pNode) {
        if (pNode != null && pNode.op == TokenKind.TK_ID) {
            OutputGlobalVarInfo(pNode);
            Emit.EmitAssembly(".comm	%s, %d", Expr.GetNodeNameInAssembly(pNode),
                              Expr.CPU_WORD_SIZE_IN_BYTES);
        }
    }
}
