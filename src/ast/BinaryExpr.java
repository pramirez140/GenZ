package ast;

/**
 * BinaryExpr — an expression with two operands and an operator.
 *
 * Examples: a + b, x highkey 0, flag same nocap
 *
 * CONCEPT: Operator Precedence is Encoded in the Tree
 *   The parser already handled precedence during construction.
 *   "2 + 3 * 4" becomes: BinaryExpr("+", Literal(2), BinaryExpr("*", Literal(3), Literal(4)))
 *   The deeper nesting of "*" means it binds tighter — no precedence table needed here.
 *
 * NOTE: The operator is stored as a String ("+", "-", "*", "/", "%", "==", "notfr",
 *   "highkey", "lowkey", ">=", "<=", "same", "or") because the AST lives in a named
 *   package and the TokenType enum is in the default package (Java doesn't allow
 *   importing from the default package into a named package).
 */
public class BinaryExpr extends Expr {
    public final Expr left;
    public final String operator;   // "+", "-", "*", "/", "==", "same", "or", etc.
    public final Expr right;

    public BinaryExpr(Expr left, String operator, Expr right, int line) {
        super(line);
        this.left     = left;
        this.operator = operator;
        this.right    = right;
    }

    @Override
    public String nodeName() { return "BinaryExpr"; }
}
