public class Main {

    public static void main(String[] args) {

        // Create a binary tree
        Expr.AstExprNode expr = Expr.Expression();

        // Perform a postorder traversal of the binary tree
        long result = Expr.EvalExpression(expr);

        // Output the result
        System.out.printf("\n9000 + (6 * 4) == %d\n", result);

        // Free the heap memory (a no-op in Java; kept to mirror the C version)
        Expr.ReleaseAstExpr(expr);
    }
}
