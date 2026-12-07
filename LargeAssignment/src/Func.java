import java.util.ArrayList;
import java.util.List;

/*
    Function definitions (the Java counterpart of func.h and func.c).
 */
public class Func {
    public static final int MAX_PARAMETERS_CNT = 10;
    public static final int MAX_LOCAL_VARS_CNT = 64;

    /*
        Abstract syntax tree node for a function definition.
     */
    public static class AstFuncDefNode {
        // TK_FUNC
        public TokenKind op;
        // Function's name
        public Lex.Value value;

        //---------------------------------------------
        // The local symbol table of the function:
        //
        //     paras and local_vars
        //
        //---------------------------------------------

        // for function parameters
        public List<Expr.AstExprNode> paras = new ArrayList<>();
        // number of parameters defined
        public int para_cnt;
        // for local variables
        public List<Expr.AstExprNode> local_vars = new ArrayList<>();
        // number of local variables defined in the function body
        public int local_vars_cnt;

        // number of temporary variables
        public int tmpVarNum;
        // the frame size (including stack space needed for local and temporary variables)
        public int frameSize;

        // funcBody
        public Stmt.AstStmtNode funcBody;
        // next function
        public AstFuncDefNode next;
    }

    //#define START_OFFSET_OF_PARAS 16
    /*
        https://en.wikipedia.org/wiki/X86_calling_conventions
        See "System V AMD64 ABI"

        funcName (parameter1, parameter2, parameter3, parameter4, parameter5, parameter6,
                  parameter7, parameter8, ...) {

        }

        --------------------------------------------------------------------

                 The Stack Layout in SCC When A Function Is Called

       The offset of the 7th parameter, counting from 1

        ....
        parameter 8       --------  offset 24,  pushed by caller                 24(%rbp)
        parameter 7       --------  offset 16,  pushed by caller                 16(%rbp)
        return address    --------  offset 8                                     8 (%rbp)
        caller's rbp      --------  offset 0    <-------------------------------------------  callee's rbp
        parameter 1       --------  offset -8,        for rdi, saved by SCC,     -8(%rbp)
        parameter 2       --------  offset -16,       for rsi, saved by SCC,     -16(%rbp)
        parameter 3       --------  offset -24,       for rdx, saved by SCC,     -24(%rbp)
        parameter 4       --------  offset -32,       for rcx, saved by SCC,     -32(%rbp)
        parameter 5       --------  offset -40,       for r8,  saved by SCC,     -40(%rbp)
        parameter 6       --------  offset -48,       for r9,  saved by SCC,     -48(%rbp)
        ....
        local variables/temps

     */
    private static final int OFFSET_OF_PARAMETER_7 = 16;

    private static AstFuncDefNode curFuncDef;

    /*
       Create an AST node for one function definition.
     */
    private static AstFuncDefNode CreateFuncDefNode(Lex.Token funcId) {
        AstFuncDefNode pNode = new AstFuncDefNode();
        pNode.op = TokenKind.TK_FUNC;
        pNode.value = funcId.value();
        return pNode;
    }

    private static void sanity_check(AstFuncDefNode func) {
        // FIXME
        // check whether there are redefinitions of local variables and parameters.
    }

    /*
        FunctionDefinition:
          id(id, id, id, ..., id) {

          }
     */
    private static AstFuncDefNode FunctionDefinition() {
        assert Lex.curToken.kind() == TokenKind.TK_ID;
        // curToken contains the function's name.
        AstFuncDefNode func = CreateFuncDefNode(Lex.curToken);
        Lex.NEXT_TOKEN();
        Expr.Expect(TokenKind.TK_LPAREN);
        int para_cnt = 0;
        Expr.ResetFrameSize();
        // This loop handles the parameters.
        while (Lex.curToken.kind() == TokenKind.TK_ID) {
            Expr.AstExprNode para = new Expr.AstExprNode();
            para.op = TokenKind.TK_ID;
            para.value = Lex.curToken.value();
            /*
                https://en.wikipedia.org/wiki/X86_calling_conventions

                 See "System V AMD64 ABI"

                 Also have a look at the comments for OFFSET_OF_PARAMETER_7 in Func.java.
                 To keep it simple, we save this information in the AST.
             */
            if (para_cnt < Expr.NUM_OF_ARGS_IN_REGS) {
                para.offset = -((para_cnt + 1) * Expr.CPU_WORD_SIZE_IN_BYTES);
            } else {
                para.offset = OFFSET_OF_PARAMETER_7
                    + (para_cnt - Expr.NUM_OF_ARGS_IN_REGS) * Expr.CPU_WORD_SIZE_IN_BYTES;
            }
            func.paras.add(para);
            para_cnt++;
            if (para_cnt > Expr.MAX_PARAMETER_CNT) {
                Error.Error("only %d parameters allowed", Expr.MAX_PARAMETER_CNT);
            }
            Lex.NEXT_TOKEN();
            if (Lex.curToken.kind() == TokenKind.TK_COMMA) {
                Lex.NEXT_TOKEN();
                if (Lex.curToken.kind() != TokenKind.TK_ID) {
                    Error.Error("',' redundant");
                }
            } else if (Lex.curToken.kind() == TokenKind.TK_RPAREN) {
                break;
            } else {
                Error.Error("',' or ')' expected");
            }
        }
        Expr.Expect(TokenKind.TK_RPAREN);
        func.para_cnt = para_cnt;
        // To be used by calling GetCurFuncDef()
        SetCurFuncDef(func);
        // Parse the function body
        func.funcBody = Stmt.CompoundStatement();
        // To be simple,
        // after parsing a function definition, we also get its frame size in scc.
        func.frameSize = Expr.GetFrameSize();
        func.tmpVarNum = Expr.GetTmpVarNum();
        sanity_check(func);
        return func;
    }

    /*
        FunctionDefinitions:
          FunctionDefinition  FunctionDefinition ...  FunctionDefinition

        One FunctionDefintion is as follows:

          id(id, id, id, ..., id) {

          }

        (Method 2 in C uses a pointer to the 'next' field (AstFuncDefNodePtr *);
         Java has no pointers to fields, so we use Method 1: remember the previous node.)
     */
    public static AstFuncDefNode FunctionDefinitions() {
        AstFuncDefNode first = null, cur = null, pre = null;
        // traverse each function defintion
        while (Lex.curToken.kind() == TokenKind.TK_ID) {
            cur = FunctionDefinition();
            if (pre == null) {
                first = cur;
            } else {
                pre.next = cur;
            }
            pre = cur;
        }
        return first;
    }

    /*
      Get the AST node of the current function we are parsing
     */
    public static AstFuncDefNode GetCurFuncDef() {
        return curFuncDef;
    }

    /*
      Save the AST node of the current function into a static variable.
     */
    public static void SetCurFuncDef(AstFuncDefNode func) {
        curFuncDef = func;
    }

    private static final String SYMBOL_TABLE_OUTPUT_FMT = "# %12s        %s";

    public static void OutputFrameInfo(AstFuncDefNode func) {
        Emit.EmitComments("\n");
        Emit.EmitComments("# Table of Function Parameters");
        Emit.EmitComments("# ----------------------------");
        Emit.EmitComments(SYMBOL_TABLE_OUTPUT_FMT, "AccessName", "Name");
        Emit.EmitComments("# ----------------------------");
        for (int i = 0; i < func.para_cnt; i++) {
            Emit.EmitComments(SYMBOL_TABLE_OUTPUT_FMT,
                              Expr.GetNodeNameInAssembly(func.paras.get(i)),
                              Expr.GetNodeNameInIR(func.paras.get(i)));
        }
        Emit.EmitComments("# ----------------------------");
        Emit.EmitComments("\n");

        Emit.EmitComments("# Table of Local Variables");
        Emit.EmitComments("# ----------------------------");
        Emit.EmitComments(SYMBOL_TABLE_OUTPUT_FMT, "AccessName", "Name");
        Emit.EmitComments("# ----------------------------");
        Emit.EmitComments("#");
        for (int i = 0; i < func.local_vars_cnt; i++) {
            Emit.EmitComments(SYMBOL_TABLE_OUTPUT_FMT,
                              Expr.GetNodeNameInAssembly(func.local_vars.get(i)),
                              Expr.GetNodeNameInIR(func.local_vars.get(i)));
        }
        Emit.EmitComments("# ----------------------------");
        Emit.EmitComments("\n");
    }

    /*
        The six physical registers specified in "System V AMD64 ABI"

            https://en.wikipedia.org/wiki/X86_calling_conventions
     */
    private static final String[] x64ArgRegs = {"rdi", "rsi", "rdx", "rcx", "r8", "r9"};

    /*
        Generate x86_64 assembly code for a function definition.
     */
    public static void EmitFuncDefNode(AstFuncDefNode func) {
        while (func != null) {
            SetCurFuncDef(func);
            /*********************************
             The following 'paraNames' is used to save the parameter names in a function defintion.

             e.g.,
              "argc,argv,env" in main(argc,argv,env)
            **********************************/
            StringBuilder paraNames = new StringBuilder();
            for (int i = 0; i < func.para_cnt; i++) {
                paraNames.append(Expr.GetNodeNameInIR(func.paras.get(i)));
                if (i < func.para_cnt - 1) {
                    paraNames.append(",");
                }
            }
            Emit.EmitComments("\n\n\n\n\n# *****************************  %s(%s)  "
                              + "*****************************",
                              func.value.name(), paraNames);
            Emit.EmitComments("# Code Section");

            /*********************************
              .text
              .globl	funcName
              funcName:
             **********************************/
            Emit.EmitLabel(".text");
            Emit.EmitLabel(".globl %s", func.value.name());
            Emit.EmitLabel("%s:", func.value.name());
            Emit.EmitPrologue(func);
            OutputFrameInfo(func);
            /****************************************************************************************
             Simple policy:
                Save the contents of the six register onto the call stack.
                Take a look at the comments for OFFSET_OF_PARAMETER_7 in Func.java

                It is a simple policy, but not performant.
                We have to reload these arguments from stack when they are needed (not performant).
             ****************************************************************************************/
            Emit.EmitComments(
                "# Simple policy for saving arguments passed in registers");
            for (int i = 0; (i < func.para_cnt) && (i < Expr.NUM_OF_ARGS_IN_REGS); i++) {
                Emit.EmitAssembly("movq %%%s, %d(%%rbp)", x64ArgRegs[i],
                                  -(i + 1) * Expr.CPU_WORD_SIZE_IN_BYTES);
            }
            Emit.EmitComments("\n");
            Stmt.EmitStatementNode(func.funcBody);
            Emit.EmitEpilogue();
            func = func.next;
        }
    }
}
