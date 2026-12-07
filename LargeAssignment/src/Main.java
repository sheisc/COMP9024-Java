import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.FileDescriptor;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

/*
    The entry of scc (the Java counterpart of main.c).

    Bytes are read and written with ISO-8859-1, so that every input byte maps to one char (0..255),
    like fgetc() in C.
    Like C's stdio, stdout and the output file are fully buffered (when not a terminal) and
    flushed at exit; if scc crashes (e.g., NullPointerException/AssertionError, where C would
    segfault/abort), the buffered output is discarded.
 */
public class Main {
    // C's stdout and stderr
    public static final PrintStream stdout = new PrintStream(
        new BufferedOutputStream(new FileOutputStream(FileDescriptor.out), 4096), false,
        StandardCharsets.ISO_8859_1);
    public static final PrintStream stderr = new PrintStream(
        new FileOutputStream(FileDescriptor.err), true, StandardCharsets.ISO_8859_1);

    // scc source code in memory
    private static final String srcCode =
        "main() { long year; year = 2024; output(year); return 0;}";
    private static int srcCodeIndex = 0;

    // get the next char from memory
    @SuppressWarnings("unused")
    private static int NextCharFromMem() {
        int ch = srcCodeIndex < srcCode.length() ? (srcCode.charAt(srcCodeIndex) & 0xFF) : 0;
        srcCodeIndex++;
        if (ch == 0) {
            return Lex.SCC_EOF;
        } else {
            return ch;
        }
    }

    // get the next char from an input file
    private static int NextCharFromInputFile() {
        Lex.SccIOFileInfo fileInfo = Lex.GetSccIOFileInfo();
        try {
            int ch = fileInfo.sccSrcFile.read();
            if (ch == -1) {
                return Lex.SCC_EOF;
            } else {
                return ch;
            }
        } catch (IOException e) {
            return Lex.SCC_EOF;
        }
    }

    // Like exit() in C: flush the output streams and terminate scc.
    public static void exit(int status) {
        Lex.SccIOFileInfo fileInfo = Lex.GetSccIOFileInfo();
        if (fileInfo.sccAssemblyFile != null) {
            fileInfo.sccAssemblyFile.flush();
        }
        stdout.flush();
        System.exit(status);
    }

    private static void ReleaseResources(Stmt.AstStmtNode decls, Func.AstFuncDefNode funcs) {
        Lex.SccIOFileInfo fileInfo = Lex.GetSccIOFileInfo();
        // close files
        try {
            if (fileInfo.sccSrcFile != null) {
                fileInfo.sccSrcFile.close();
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        if (fileInfo.sccAssemblyFile != null) {
            fileInfo.sccAssemblyFile.close();
        }
        // The garbage collector releases the AST nodes for us :)
    }

    /*
        1. When the number of command-line arguments is 1 (argc == 2 in C),
         e.g.,

            ./scc ./tests/Factorial.scc

         scc will open the input file specified in args[0] ("./tests/Factorial.scc")
         and
         creat/open an output file ("./tests/Factorial.scc.s") for saving the assembly code generated.


        2. In other cases,
         scc will read the source code from the standard input (from the keyboard),
         and write the assembly code generated to the standard output (to the screen).

         But SHELL allows us to do I/O redirection.
         In the following command, the standard input will be redirected to "./tests/Factorial.scc"
         and the standard output will be "./tests/Factorial.scc.s".

            ./scc < ./tests/Factorial.scc > ./tests/Factorial.scc.s

         So, scc will read from "./tests/Factorial.scc" and write to "./tests/Factorial.scc.s".

        3.
         System.in/System.out/System.err in Java stand for Standard Input/Output/Error,
         like stdin/stdout/stderr in C.
     */
    public static void InitSccIOFileInfo(String[] args) {
        Lex.SccIOFileInfo fileInfo = Lex.GetSccIOFileInfo();
        if (args.length == 1) {
            fileInfo.inputFileName = args[0];
            try {
                fileInfo.sccSrcFile = new BufferedInputStream(new FileInputStream(args[0]));
            } catch (IOException e) {
                Error.Error("Can't open the input file '%s'\n", args[0]);
            }
            final int MAX_INPUT_LEN = 1020;
            // Demo.scc  ---> Demo.scc.s
            String outputFileName =
                args[0].substring(0, Math.min(args[0].length(), MAX_INPUT_LEN)) + ".s";
            try {
                fileInfo.sccAssemblyFile = new PrintStream(
                    new BufferedOutputStream(new FileOutputStream(outputFileName), 4096), false,
                    StandardCharsets.ISO_8859_1);
            } catch (IOException e) {
                Error.Error("Can't open the output file'%s'\n", outputFileName);
            }
            Lex.InitLexer(Main::NextCharFromInputFile);
        } else {
            // Use the default stand input/output
            fileInfo.sccSrcFile = new BufferedInputStream(System.in);
            fileInfo.sccAssemblyFile = stdout;
            fileInfo.inputFileName = "stdin";

            Lex.InitLexer(Main::NextCharFromInputFile);
            /***************************************************
              If you want to get the next char from memory, rather than stdin,
              just call:
                  Lex.InitLexer(Main::NextCharFromMem);

              Note:
                  No command-line arguments provided for scc.
             ***************************************************/
            //Lex.InitLexer(Main::NextCharFromMem);
        }
    }

    public static void main(String[] args) {
        Stmt.AstStmtNode decls = null;
        Func.AstFuncDefNode funcs = null;

        InitSccIOFileInfo(args);

        /**************************************************************************
         1. Create an AST tree
         **************************************************************************/
        Lex.NEXT_TOKEN();
        decls = Stmt.GlobalDeclStatements();
        funcs = Func.FunctionDefinitions();
        Expr.Expect(TokenKind.TK_EOF);

        Emit.EmitIntroduction("# **************************** Auto-Generated by scc  "
                              + "*******************************#");
        Emit.EmitIntroduction("#                                                        "
                              + "                            #");
        Emit.EmitIntroduction("# 1. For better understanding of C, recursion, call "
                              + "stack, tree and linked list.     #");
        Emit.EmitIntroduction("#                                                        "
                              + "                            #");
        Emit.EmitIntroduction("# 2. No code optimization.                               "
                              + "                            #");
        Emit.EmitIntroduction("#                                                        "
                              + "                            #");
        Emit.EmitIntroduction("# 3. Three columns in the assembly file: assembly code, "
                              + "IR, and comments             #");
        Emit.EmitIntroduction("#                                                        "
                              + "                            #");
        Emit.EmitIntroduction("#                                                        "
                              + "   COMP9024                 #");
        Emit.EmitIntroduction("# "
                              + "*********************************************************"
                              + "**************************#\n\n\n");

        Emit.EmitComments("# Data Section");
        /*******************************************************
            .data
            .input_fmtstr:	.string	"%ld"
            .output_fmtstr:	.string	"%ld\012"
         ********************************************************/
        Emit.EmitLabel(".data");
        Emit.EmitAssembly("%s: .string \"%%ld\"", Emit.INPUT_FORMAT_STR_NAME);
        Emit.EmitAssembly("%s: .string \"%%ld\\012\"", Emit.OUTPUT_FORMAT_STR_NAME);

        /**************************************************************************
            2. Traverse the created AST tree
         **************************************************************************/
        Stmt.EmitStatementNode(decls);
        /*********************************
            .text
            .globl	main
            main:
        **********************************/
        Func.EmitFuncDefNode(funcs);
        /*
            Make the CSE vx19 machine happy.
            	  .section	.note.GNU-stack,"",@progbits
            Otherwise, it complains:
               /usr/bin/ld: warning: /tmp/ccbrczqL.o: missing .note.GNU-stack section implies executable stack
               /usr/bin/ld: NOTE: This behaviour is deprecated and will be removed in a future version of the linker
         */
        Emit.EmitAssembly("\n\n   .section .note.GNU-stack,\"\",@progbits\n");
        // Close opened files
        ReleaseResources(decls, funcs);
        stdout.flush();
    }
}
