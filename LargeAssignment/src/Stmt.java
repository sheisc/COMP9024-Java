/*
    Statements (the Java counterpart of stmt.h and stmt.c).
 */
public class Stmt {
    /*
        AST node for different statements.
        We use the field op to distinguish different statements.
     */
    public static class AstStmtNode {
        // The kind of a statement.
        // To keep it simple, we reuse the TokenKind defined in TokenKind.java.
        public TokenKind op;
        // The value got from Lex.java
        //      name of id,  integer values, ...
        public Lex.Value value = Lex.Value.EMPTY;
        //---------------------------
        /*
        1. Used in IfStatement and WhileStatement for labels
            See the comments for IfStatement() in Stmt.java.
        2. Other statements might use these fields for other purposes.
            see ExpressionStatement()
        */
        public Expr.AstExprNode[] kids = new Expr.AstExprNode[2];
        /*
        1. See IfStatement() in Stmt.java
              if (expr)
                thenStmt
              else
                elseStmt

              nextStmt
         2. Other statements might reuse part of these fields.
            For example, WhileStatement only use expr, thenStmt, and next.
        */
        public Expr.AstExprNode expr;
        public AstStmtNode thenStmt;
        public AstStmtNode elseStmt;
        public AstStmtNode next;
    }

    private static boolean IS_PREFIX_OF_DECL(TokenKind tk) {
        return tk == TokenKind.TK_INT;
    }

    //-------------------------------------------------------------------
    // The first token of a statement
    private static final TokenKind[] prefixOfStmt = {
        TokenKind.TK_ID, TokenKind.TK_IF, TokenKind.TK_WHILE,
        TokenKind.TK_LBRACE, TokenKind.TK_INT, TokenKind.TK_INPUT,
        TokenKind.TK_OUTPUT, TokenKind.TK_RETURN, TokenKind.TK_DO};

    //-----------------------------------------------------------------------------
    private static int labelNo;

    private static int NewLabel() {
        return labelNo++;
    }

    private static Expr.AstExprNode CreateLabelNode() {
        Lex.Value value = new Lex.Value(String.format("Label_%d", NewLabel()), 0);
        return Expr.CreateAstExprNode(TokenKind.TK_LABEL, value, null, null);
    }

    public static AstStmtNode CreateStmtNode(TokenKind op) {
        AstStmtNode pNode = new AstStmtNode();
        pNode.op = op;
        return pNode;
    }

    // Test whether the token tk can be the first token of a statement in scc.
    private static boolean isPrefixOfStatement(TokenKind tk) {
        for (TokenKind t : prefixOfStmt) {
            if (tk == t) {
                return true;
            }
        }
        return false;
    }

    /*
      GlobalDeclStatement:
          Declaration ;
     */
    private static AstStmtNode GlobalDeclStatement() {
        if (IS_PREFIX_OF_DECL(Lex.curToken.kind())) {
            // declaration ;
            AstStmtNode decl = CreateStmtNode(TokenKind.TK_GLOBAL_DECL_STMT);
            decl.expr = Decl.Declaration();
            Expr.Expect(TokenKind.TK_SEMICOLON);
            return decl;
        } else {
            Error.Error("'long' expected");
            return null;
        }
    }

    /*
        GlobalDeclStatements:
            GlobalDeclStatement  GlobalDeclStatement  ...  GlobalDeclStatement

        (C uses a pointer to the 'next' field (AstStmtNodePtr *pStmt) to append a node;
         in Java, we remember the last node of the list instead.)
     */
    public static AstStmtNode GlobalDeclStatements() {
        AstStmtNode decls;
        AstStmtNode last;

        decls = CreateStmtNode(TokenKind.TK_GLOBAL_DECL_STMTS);
        last = decls;
        while (IS_PREFIX_OF_DECL(Lex.curToken.kind())) {
            last.next = GlobalDeclStatement();
            last = last.next;
        }
        return decls;
    }

    // Save the local declaration in current function definition (i.e., GetCurFuncDef())
    private static void HandleOneLocalDecl(Expr.AstExprNode pNode) {
        if (pNode != null && pNode.op == TokenKind.TK_ID) {
            /**********************************************************
                FIXME:
                    need to check whether there are redefinitions of local variables
             **********************************************************/
            Func.AstFuncDefNode func = Func.GetCurFuncDef();
            Expr.AstExprNode localVar = new Expr.AstExprNode();
            localVar.op = TokenKind.TK_ID;
            localVar.value = pNode.value; // curToken.value;
            // minus offset for local variables
            localVar.offset = Expr.AllocFrameOffset();
            func.local_vars.add(localVar);
            func.local_vars_cnt++;
        }
    }

    /*
        ExpressionStatement:
              ID = Expression;
              ID (Expression, Expression, ..., Expression);
              Declaration;
      */
    private static AstStmtNode ExpressionStatement() {
        if (Lex.curToken.kind() == TokenKind.TK_ID) {
            AstStmtNode res_stmt = null;
            Lex.Token savedToken = Lex.curToken;
            Lex.NEXT_TOKEN();
            if (Lex.curToken.kind() == TokenKind.TK_ASSIGN) {
                //	id = expression;
                AstStmtNode assign = CreateStmtNode(TokenKind.TK_ASSIGN);
                assign.kids[0] =
                    Expr.CreateAstExprNode(TokenKind.TK_ID, savedToken.value(), null, null);
                Lex.NEXT_TOKEN();
                assign.expr = Expr.Expression();
                res_stmt = assign;
            } else if (Lex.curToken.kind() == TokenKind.TK_LPAREN) {
                // FUNCTION CALL
                // id (expr, expr, ...)
                AstStmtNode call = CreateStmtNode(TokenKind.TK_CALL);
                call.expr = Expr.FunctionCallExpression(savedToken);
                res_stmt = call;
            } else {
                Error.Error("'=' expected");
            }
            Expr.Expect(TokenKind.TK_SEMICOLON);
            return res_stmt;
        }
        // 	allow local variables.
        else if (IS_PREFIX_OF_DECL(Lex.curToken.kind())) { // long var;
            // declaration ;
            AstStmtNode decl = CreateStmtNode(TokenKind.TK_LOCAL_DECL_STMT);
            decl.expr = Decl.Declaration();
            Expr.Expect(TokenKind.TK_SEMICOLON);
            HandleOneLocalDecl(decl.expr);
            return decl;
        } else {
            Error.Error("'id' or 'long' expected");
            return null;
        }
    }

    /**************************************************
        IfStatement:
           if (Expression) Statement
           if (Expression) Statement else Statement

        Semantics:

           (1)  if(Expression) Statement_1 else Statement_2

                   if(!Expression)
                       goto label_false

                   Statement_1
                   goto label_next

           label_false:  //  this label is saved in IfStatement.kids[0]
                   Statement_2

           label_next:   //  this label is saved in IfStatement.kids[1]
                   ...

           (2)  if(Expression) Statement

                   if(!Expression)
                       goto label_next
                   Statement
           label_next:   // this label is saved in IfStatement.kids[0]
                   ...
     **************************************************/
    private static AstStmtNode IfStatement() {
        AstStmtNode ifStmt = null;

        ifStmt = CreateStmtNode(TokenKind.TK_IF);
        Expr.Expect(TokenKind.TK_IF);
        Expr.Expect(TokenKind.TK_LPAREN);
        ifStmt.expr = Expr.Expression();
        Expr.Expect(TokenKind.TK_RPAREN);

        ifStmt.thenStmt = Statement();
        ifStmt.kids[0] = CreateLabelNode();
        if (Lex.curToken.kind() == TokenKind.TK_ELSE) {
            Lex.NEXT_TOKEN();
            ifStmt.elseStmt = Statement();
            // label for the statement after if-statement
            ifStmt.kids[1] = CreateLabelNode();
        }

        return ifStmt;
    }

    /**********************************************
        WhileStatement:
            while (Expression) Statement

        Semantics:

              label_begin:         // saved in WhileStatement.kids[0]

                    if(!Expression)
                        goto	label_next

                    Statement

                    goto label_begin

              label_next:         //  saved in WhileStatement.kids[1]
                    ...
     **********************************************/
    private static AstStmtNode WhileStatement() {
        AstStmtNode whileStmt = null;
        whileStmt = CreateStmtNode(TokenKind.TK_WHILE);

        whileStmt.kids[0] = CreateLabelNode();
        Expr.Expect(TokenKind.TK_WHILE);
        Expr.Expect(TokenKind.TK_LPAREN);
        whileStmt.expr = Expr.Expression();
        Expr.Expect(TokenKind.TK_RPAREN);
        whileStmt.thenStmt = Statement();
        // label for the statement after while
        whileStmt.kids[1] = CreateLabelNode();
        return whileStmt;
    }

    /**********************************************
        DoWhileStatement:
              do Statement while (Expression);

        Semantics:
             label_begin:     // saved in DoWhileStatement.kids[0]

                 Statement

                 if(Expression)
                     goto label_begin

             label_next:     //  saved in DoWhileStatement.kids[1]
                 ....
     **********************************************/
    private static AstStmtNode DoWhileStatement() {
        AstStmtNode doWhileStmt = null;

        /*
          Create a sub-tree for the do-while statement.
          It is similar with the code in WhileStatement().

          Q11. call CreateStmtNode(TokenKind.TK_DO) to create an AST node and save the return value in doWhileStmt
          Q12. call Expr.Expect() to match TK_DO in the input file
          Q13. call CreateLabelNode() to create an AST node for label_begin, and save the return value in doWhileStmt.kids[0]
          Q14. call Statement() to create an AST node for the Statement, and save the return value in doWhileStmt.thenStmt
          Q15. call Expr.Expect() to match TK_WHILE in the input file
          Q16. call Expr.Expect() to match TK_LPAREN in the input file
          Q17. call Expr.Expression() to create an AST node for the Expression in do-while, and save the return value in doWhileStmt.expr.
          Q18. call Expr.Expect() to match TK_RPAREN in the input file
          Q19. call Expr.Expect() to match TK_SEMICOLON in the input file
          Q20. call CreateLabelNode() to create an AST node for label_next, and save the return value in doWhileStmt.kids[1]
         */
        //----------------------------------------------------------------------------------
        //
        //    Please read the above comments first and then complete the following code (Q11-Q20).
        //
        //----------------------------------------------------------------------------------

        // Q11. ___________________
        // Q12. ___________________
        // Q13. ___________________
        // Q14. ___________________
        // Q15. ___________________
        // Q16. ___________________
        // Q17. ___________________
        // Q18. ___________________
        // Q19. ___________________
        // Q20. ___________________

        return doWhileStmt;
    }

    /*
        CompoundStatement:
            {Statement  Statement   ...  Statement}

        Semantics:
            The list of statements is saved in CompoundStatement.next.

        (C uses a pointer to the 'next' field (AstStmtNodePtr *pStmt) to append a node;
         in Java, we remember the last node of the list instead.
         Like the C version, a null statement (e.g., from an unfinished DoWhileStatement())
         makes the next iteration crash, here with a NullPointerException.)
     */
    public static AstStmtNode CompoundStatement() {
        AstStmtNode comStmt;
        AstStmtNode last;

        comStmt = CreateStmtNode(TokenKind.TK_COMPOUND);
        last = comStmt;

        Expr.Expect(TokenKind.TK_LBRACE);
        while (isPrefixOfStatement(Lex.curToken.kind())) {
            last.next = Statement();
            last = last.next;
        }
        Expr.Expect(TokenKind.TK_RBRACE);
        return comStmt;
    }

    /*
        IOStatement:

            output(ID);
            input(ID);
      */
    public static AstStmtNode IOStatement(TokenKind tk) {
        AstStmtNode ioStmt;
        ioStmt = CreateStmtNode(tk);
        Expr.Expect(tk);
        Expr.Expect(TokenKind.TK_LPAREN);
        if (Lex.curToken.kind() == TokenKind.TK_ID) {
            ioStmt.expr =
                Expr.CreateAstExprNode(Lex.curToken.kind(), Lex.curToken.value(), null, null);
            Lex.NEXT_TOKEN();
        } else {
            Error.Error("'id' expected");
        }
        Expr.Expect(TokenKind.TK_RPAREN);
        Expr.Expect(TokenKind.TK_SEMICOLON);
        return ioStmt;
    }

    /*
        ReturnStatement:
            return Expresion;
     */
    public static AstStmtNode ReturnStatement() {
        AstStmtNode returnStmt = null;
        returnStmt = CreateStmtNode(TokenKind.TK_RETURN);
        Expr.Expect(TokenKind.TK_RETURN);
        returnStmt.expr = Expr.Expression();
        // FIXME: allocate a temporary for the return value
        // returnStmt.expr.offset = Expr.AllocFrameOffset();
        Expr.Expect(TokenKind.TK_SEMICOLON);
        return returnStmt;
    }

    /*
        Statement:
              IfStatement
              WhileStatement
              DoWhileStatement
              CompoundStatement
              ExpressionStatement
              IOStatement
              ReturnStatement
     */
    public static AstStmtNode Statement() {
        switch (Lex.curToken.kind()) {
        case TK_IF:
            return IfStatement();
        case TK_WHILE:
            return WhileStatement();
        case TK_DO:
            return DoWhileStatement();
        case TK_LBRACE:
            return CompoundStatement();
        case TK_ID:
        case TK_INT:
            return ExpressionStatement();
        case TK_INPUT:
        case TK_OUTPUT:
            return IOStatement(Lex.curToken.kind());
        case TK_RETURN:
            return ReturnStatement();
        default:
            break;
        }

        // assert(0) in C
        throw new AssertionError("Statement(): unexpected token");
    }

    /*
        Generate assembly code for a statement
     */
    public static void EmitStatementNode(AstStmtNode stmt) {
        if (stmt == null) {
            return;
        }
        switch (stmt.op) {
        case TK_IF:
            /*****************************************************
                     Refer to comments for IfStatement()
             ******************************************************/
            if (stmt.kids[0] != null && stmt.kids[1] != null) {

                Expr.EmitAstExprNode(stmt.expr);
                Emit.EmitComments("\n");
                Emit.EmitIR("# start of if(%s) {} else {}", Expr.GetNodeNameInIR(stmt.expr));
                Emit.EmitIR("# if(!%s) goto %s", Expr.GetNodeNameInIR(stmt.expr),
                            stmt.kids[0].value.name());
                Emit.EmitAssembly("cmpq $0, %s", Expr.GetNodeNameInAssembly(stmt.expr));
                Emit.EmitAssembly("je %s", stmt.kids[0].value.name());
                EmitStatementNode(stmt.thenStmt);
                Emit.EmitIR("# goto %s", stmt.kids[1].value.name());
                Emit.EmitAssembly("jmp %s", stmt.kids[1].value.name());
                Emit.EmitComments("\n");
                Emit.EmitIR("# else");
                Emit.EmitLabel("%s:", stmt.kids[0].value.name());
                EmitStatementNode(stmt.elseStmt);
                Emit.EmitIR("# end of if(%s) {} else {}", Expr.GetNodeNameInIR(stmt.expr));
                Emit.EmitLabel("%s:", stmt.kids[1].value.name());
            } else {
                Emit.EmitComments("\n");
                Emit.EmitIR("# start of if(%s) {}", Expr.GetNodeNameInIR(stmt.expr));
                Emit.EmitIR("# if(!%s) goto %s", Expr.GetNodeNameInIR(stmt.expr),
                            stmt.kids[0].value.name());
                Expr.EmitAstExprNode(stmt.expr);
                Emit.EmitAssembly("cmpq $0, %s", Expr.GetNodeNameInAssembly(stmt.expr));
                Emit.EmitAssembly("je %s", stmt.kids[0].value.name());
                EmitStatementNode(stmt.thenStmt);
                Emit.EmitIR("# end of if(%s) {}", Expr.GetNodeNameInIR(stmt.expr));
                Emit.EmitLabel("%s:", stmt.kids[0].value.name());
            }
            break;
        case TK_DO:
            /*****************************************************
                    Refer to comments for DoWhileStatement()
             *****************************************************/
            Emit.EmitComments("\n");
            Emit.EmitIR("# start of do {} while (%s);", Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitLabel("%s:", stmt.kids[0].value.name());
            EmitStatementNode(stmt.thenStmt);
            Expr.EmitAstExprNode(stmt.expr);
            Emit.EmitComments("\n");
            Emit.EmitIR("# if(%s) goto %s", Expr.GetNodeNameInIR(stmt.expr),
                        stmt.kids[0].value.name());
            Emit.EmitAssembly("cmpq $0, %s", Expr.GetNodeNameInAssembly(stmt.expr));
            Emit.EmitAssembly("jne %s", stmt.kids[0].value.name());
            Emit.EmitComments("\n");
            Emit.EmitIR("# end of do {} while(%s)", Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitLabel("%s:", stmt.kids[1].value.name());
            break;
        case TK_WHILE:
            /*****************************************************
                Refer to comments for WhileStatement()
             ******************************************************/
            Emit.EmitComments("\n");
            Emit.EmitIR("# start of while (%s) {}", Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitLabel("%s:", stmt.kids[0].value.name());
            Expr.EmitAstExprNode(stmt.expr);
            Emit.EmitIR("# if(!%s) goto %s", Expr.GetNodeNameInIR(stmt.expr),
                        stmt.kids[1].value.name());
            Emit.EmitAssembly("cmpq $0, %s", Expr.GetNodeNameInAssembly(stmt.expr));
            Emit.EmitAssembly("je %s", stmt.kids[1].value.name());
            Emit.EmitComments("\n");
            EmitStatementNode(stmt.thenStmt);
            Emit.EmitComments("\n");
            Emit.EmitIR("# goto %s", stmt.kids[0].value.name());
            Emit.EmitAssembly("jmp %s", stmt.kids[0].value.name());
            Emit.EmitComments("\n");
            Emit.EmitIR("# end of while(%s) do {}", Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitLabel("%s:", stmt.kids[1].value.name());

            break;
        case TK_COMPOUND:
            /*****************************************************
                {Statement Statement ... Statement}
             ******************************************************/
            while (stmt.next != null) {
                EmitStatementNode(stmt.next);
                stmt = stmt.next;
            }
            break;
        case TK_GLOBAL_DECL_STMTS: // global variables
            while (stmt.next != null) {
                Decl.EmitGlobalDeclarationNode(stmt.next.expr);
                stmt = stmt.next;
            }
            break;
        case TK_ASSIGN: // id = expression;
            Expr.EmitAstExprNode(stmt.expr);
            if (stmt.kids[0] != null && stmt.expr != null) {
                Emit.EmitIR("# %s = %s;", Expr.GetNodeNameInIR(stmt.kids[0]),
                            Expr.GetNodeNameInIR(stmt.expr));
                Emit.EmitAssembly("movq %s, %%rax", Expr.GetNodeNameInAssembly(stmt.expr));
                Emit.EmitAssembly("movq %%rax, %s",
                                  Expr.GetNodeNameInAssembly(stmt.kids[0]));
            }
            break;
        case TK_INPUT: // input(id);
            /****************************************************
              Example:

                leaq .input_fmtstr, %rdi
                leaq a, %rsi
                movq $0, %rax
                call scanf
             *****************************************************/
            Emit.EmitIR("# input(%s);", Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitAssembly("leaq %s, %%rdi", Emit.INPUT_FORMAT_STR_NAME);
            Emit.EmitAssembly("leaq %s, %%rsi", Expr.GetNodeNameInAssembly(stmt.expr));
            Emit.EmitAssembly("movq $0, %%rax");
            Emit.EmitAssembly("call scanf");
            break;
        case TK_OUTPUT: // output(id);
            /*****************************************************
             Example:

                leaq .output_fmtstr, %rdi
                movq a, %rsi
                movq $0, %rax      // No floating point numbers in SCC
                call printf
             *****************************************************/
            Emit.EmitIR("# output(%s);", Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitAssembly("leaq %s, %%rdi", Emit.OUTPUT_FORMAT_STR_NAME);
            Emit.EmitAssembly("movq %s, %%rsi", Expr.GetNodeNameInAssembly(stmt.expr));
            Emit.EmitAssembly("movq $0, %%rax");
            Emit.EmitAssembly("call printf");
            break;
        case TK_CALL: // function call:  f(expr, expr, ...);
            /*****************************************************
             Refer to
                  FunctionCallExpression() in Expr.java
                  ExpressionStatement() in Stmt.java
            *****************************************************/
            Expr.EmitAstExprNode(stmt.expr);
            break;
        case TK_RETURN: // return expression;
            Expr.EmitAstExprNode(stmt.expr);
            Emit.EmitIR("# return %s;", Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitComments(
                "# Save current function's return value %s in register rax",
                Expr.GetNodeNameInIR(stmt.expr));
            Emit.EmitAssembly("movq %s, %%rax", Expr.GetNodeNameInAssembly(stmt.expr));
            break;
        default:
            break;
        }
    }
}
