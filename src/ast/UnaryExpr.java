package ast;

/**
 * UnaryExpr — a prefix unary operation.
 *
 * Examples: nahfam x (logical NOT), -x (arithmetic negation)
 *
 * Unary operators are naturally right-associative:
 *   nahfam nahfam x → UnaryExpr("nahfam", UnaryExpr("nahfam", Identifier(x)))
 */
public class UnaryExpr extends Expr {
    public final String operator;   // "nahfam" (NOT) or "-" (negation)
    public final Expr operand;

    public UnaryExpr(String operator, Expr operand, int line) {
        super(line);
        this.operator = operator;
        this.operand  = operand;
    }

    @Override
    public String nodeName() { return "UnaryExpr"; }
}
