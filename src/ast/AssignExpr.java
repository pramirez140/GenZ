package ast;

/**
 * AssignExpr — assignment used as an expression (not a statement).
 *
 * Example: x fr 42 (inside a larger expression context)
 *
 * Assignment expressions are RIGHT-ASSOCIATIVE:
 *   a fr b fr 42 → AssignExpr("a", AssignExpr("b", Literal(42)))
 * This means "b gets 42, then a gets the result of that assignment."
 */
public class AssignExpr extends Expr {
    public final String target;   // The variable being assigned to
    public final Expr value;      // The value being assigned

    public AssignExpr(String target, Expr value, int line) {
        super(line);
        this.target = target;
        this.value  = value;
    }

    @Override
    public String nodeName() { return "AssignExpr"; }
}
