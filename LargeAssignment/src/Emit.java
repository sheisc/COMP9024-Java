/*
    Emitting assembly code (the Java counterpart of emit.h and emit.c).
 */
public class Emit {
    /*******************************************************
        .data
        .input_fmtstr:	.string	"%ld"
        .output_fmtstr:	.string	"%ld\012"
     *******************************************************/
    public static final String INPUT_FORMAT_STR_NAME = ".input_fmtstr";
    public static final String OUTPUT_FORMAT_STR_NAME = ".output_fmtstr";

    /******************************************************************
        In C, EmitAssembly(), EmitComments(), EmitLabel(), EmitIntroduction() and EmitIR()
        are variadic macros which call DoEmitAssembly() with different indents.
        For example, given a macro invocation

            EmitAssembly("subq $%d, %%rsp", STACK_SIZE_ALIGNED(frameSize))

        We have this expansion

            do {
                DoEmitAssembly(1, "subq $%d, %%rsp", STACK_SIZE_ALIGNED(frameSize));
            } while(0)

        In Java, they are simply variadic methods (Object... args).
     ******************************************************************/
    public static void EmitAssembly(String fmt, Object... args) {
        DoEmitAssembly(1, fmt, args);
    }

    public static void EmitComments(String fmt, Object... args) {
        DoEmitAssembly(9, fmt, args);
    }

    public static void EmitLabel(String fmt, Object... args) {
        DoEmitAssembly(0, fmt, args);
    }

    public static void EmitIntroduction(String fmt, Object... args) {
        DoEmitAssembly(0, fmt, args);
    }

    public static void EmitIR(String fmt, Object... args) {
        DoEmitAssembly(5, fmt, args);
    }

    /*
        16-byte aligned

        For example, when ALIGN is 4,
            16 = 2 * 2 * 2 * 2 = pow(2, 4) = 2**4 (python style)
               = (1 << 4)

        we will have

            STACK_SIZE_ALIGNED(6)  ---> 16
            STACK_SIZE_ALIGNED(16) ---> 16
            STACK_SIZE_ALIGNED(18) ---> 32
            STACK_SIZE_ALIGNED(20) ---> 32

        Low-level bit operations, you can skip the following detail.

        To keep it simple, let us assume an integer is only 8-bit long here.

        For example, when s is 6,

        1.
            s =  00000110

        2. (1 << ALIGN) - 1)  when ALIGN is 4

            (1 << ALIGN) - 1) = 15 = 00001111

        3. ~(1 << ALIGN) - 1)

            ~(1 << ALIGN) - 1) = 11110000

        4. ((1 << ALIGN) - 1) + (s)

               00000110
             + 00001111
             ------------------
               00010101

        5. (((1 << ALIGN) - 1) + (s)) & (~((1 << ALIGN) - 1))

               00010101
            &  11110000
            ----------------
               00010000      =  16

        So, we have
            STACK_SIZE_ALIGNED(6)  ---> 16
     */
    private static final int ALIGN = 4;

    private static int STACK_SIZE_ALIGNED(int s) {
        return (((1 << ALIGN) - 1) + (s)) & (~((1 << ALIGN) - 1));
    }

    public static void EmitPrologue(Func.AstFuncDefNode func) {
        /***********************************************************
            Generating the following assembly code at the entry of a function:

            Two physical registers in x86_64 are used to access the call stack.
            See the stack layout in Func.java for more about rbp.

            rbp
                  the frame pointer
            rsp
                  the stack pointer

            Example:

              pushq %rbp
              movq %rsp, %rbp
              subq $80, %rsp
            ----------------------------------------------------------------
            The layout of a call stack when we are just entering a function.
            The return address (an address in the code section) on the above call stack
            is pushed implicitly by the call instruction,
            such that when the callee returns, the control flow can go back to caller's code.

            High
                        |             |  <----- caller's frame pointer rbp (active rbp)
                        |  caller's   |
                        |   frame     |
                        |             |
                        |__ret_addr___|  <----- rsp
                        |             |
            Low

                          Call Stack       (The unseen but maybe the most important stack)

            (1) pushq %rbp

                Save the caller's rbp (frame pointer)

                        |             |  <----- caller's frame pointer rbp (active)
                        |  caller's   |
                        |   frame     |
                        |             |
                        |__ret_addr___|
                        |caller's rbp |  <----- rsp
                        |             |

            (2) movq %rsp, %rbp

                Set callee's frame pointer by copying rsp to rbp

                        |             |  <----- caller's frame pointer rbp  (inactive)
                        |  caller's   |
                        |   frame     |
                        |             |
                        |__ret_addr___|
                        |caller's rbp |  <----- rsp | callee's frame pointer rbp (active rbp)
                        |             |


            (3) subq $80, %rsp

                Allocate enough stack space for local variables, temporary variables, ....
                The x86_64 call stack grows from high to low.
                So a subq instruction (subtraction) will allocate stack space for the callee.

                High
                        |             |  <----- caller's frame pointer rbp (inactive)
                        |  caller's   |
                        |   frame     |
                        |             |
                        |__ret_addr___|
                        |caller's rbp |  <----- callee's frame pointer rbp (active rbp)
                        |             |
                        |  callee's   |
                        |   frame     |
                        |             |
                        |             |  <-----  rsp
                Low
            -----------------------------------------------------------
          ************************************************************/
        EmitComments("# Function Prologue");
        EmitAssembly("pushq %%rbp");
        EmitAssembly("movq %%rsp, %%rbp");
        if (func.frameSize != 0) {
            EmitComments("# Frame size = %d", func.frameSize);
            EmitComments(
                "# Number of Parameters/Locals/Temps = %d(%d registers), %d, %d",
                func.para_cnt, Expr.NUM_OF_ARGS_IN_REGS, func.local_vars_cnt,
                func.tmpVarNum);
            // See the stack memory layout in Func.java
            int result =
                (Expr.NUM_OF_ARGS_IN_REGS + func.local_vars_cnt + func.tmpVarNum) *
                Expr.CPU_WORD_SIZE_IN_BYTES;
            EmitComments("# Frame size = (%d + %d + %d) * %d = %d",
                         Expr.NUM_OF_ARGS_IN_REGS, func.local_vars_cnt, func.tmpVarNum,
                         Expr.CPU_WORD_SIZE_IN_BYTES, result);
            //assert(func.frameSize == result);
            EmitComments("# 16-byte-aligned frame size = %d",
                         STACK_SIZE_ALIGNED(func.frameSize));
            EmitAssembly("subq $%d, %%rsp", STACK_SIZE_ALIGNED(func.frameSize));
        }
        EmitComments("\n");
    }

    public static void EmitEpilogue() {
        /********************************
          Generating the following assembly code at the exit of a function:

          Example:

            movq %rbp, %rsp
            popq %rbp
            ret

          The stack layout before the function returns.

              High
                    |             |  <----- caller's frame pointer rbp (inactive)
                    |  caller's   |
                    |   frame     |
                    |             |
                    |__ret_addr___|
                    |caller's rbp |  <----- callee's frame pointer rbp (active rbp)
                    |             |
                    |  callee's   |
                    |   frame     |
                    |             |
                    |             |  <-----  rsp
              Low
                        Call Stack

          (1) movq %rbp, %rsp

              Release the stack space allocated to callee, by copying %rbp to %rsp

              High
                    |             |  <----- caller's frame pointer rbp (inactive)
                    |  caller's   |
                    |   frame     |
                    |             |
                    |__ret_addr___|
                    |caller's rbp |  <----- callee's frame pointer rbp (active rbp) | rsp
                    |             |
                    |  callee's   |
                    |   frame     |
                    |             |
                    |             |  <-----
              Low

          (2) popq %rbp

              Restore the caller's frame pointer.
              Implicitly, rsp is increased by 8.
              Now, all the local variables in the callee function are released.

              High
                    |             |  <----- caller's frame pointer rbp (active rbp)
                    |  caller's   |
                    |   frame     |
                    |             |
                    |__ret_addr___|  <----- rsp
                    |caller's rbp |
                    |             |
                    |             |
              Low

          (3) ret

              The return value has been saved in the %rax register by the callee before it returns.
              The ret instruction will pop the return address to the instruction pointer register %rip.
              Then the control flow will go back to the caller function.
              Again, rsp += 8


              High
                    |             |  <----- caller's frame pointer rbp (active rbp)
                    |  caller's   |
                    |   frame     |
                    |             |  <----- rsp
                    |__ret_addr___|
                    |caller's rbp |
                    |             |
                    |             |
              Low

          -------------------------------------------------------------

          Sidetrack:


          C Example:
                    long f() {
                      ...
                      return 9024;
                    }

                    void g() {
                      ...
                      n = f();          // we are here in C
                    }
        --------------------------------------------------------------
          Assembly code in code section

              g:
                      ...
                      call f            # we are here in assembly
          ret_addr:
                      movq %rax, n      # move the return value to n
                      ....
          ---------------------------------
              f:
                      pushq %rbp        # Prologue
                      movq %rsp, %rbp
                      subq $80, %rsp
                      ...
                      movq $9024, %rax

                      movq %rbp, %rsp   # Epilogue
                      popq %rbp
                      ret
          ----------------------------------------------------------------


        *********************************/
        EmitComments("# Function Epilogue");
        EmitAssembly("movq %%rbp, %%rsp");
        EmitAssembly("popq %%rbp");
        EmitAssembly("ret");
        EmitComments("\n");
    }

    private static final String WHILE_SPACE_STRING = "        ";

    /*
        void DoEmitAssembly(int indents, String fmt, Object... args);

        DoEmitAssembly() is a variadic method.
        It can be called with a variable number of arguments, which are collected in the array args.
        (In C, the unnamed arguments of a variadic function are accessed via va_list/va_start/va_arg.
         If you want to know it inside out, start with 32-bit variadic functions
         (see COMP9024/Stacks/CallStack/OurPrintf32.c),
         where all the arguments are pushed on the call stack.)

        Java's String.format() is used instead of vfprintf(); the format strings are the same,
        except that C's "%ld" is written as "%d".
     */
    public static void DoEmitAssembly(int indents, String fmt, Object... args) {
        Lex.SccIOFileInfo fileInfo = Lex.GetSccIOFileInfo();
        String line = WHILE_SPACE_STRING.repeat(indents) + String.format(fmt, args) + "\n";
        fileInfo.sccAssemblyFile.print(line);

        // Write output to stdout for debugging scc
        if (fileInfo.sccAssemblyFile != Main.stdout) {
            Main.stdout.print(line);
        }
    }
}
