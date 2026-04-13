package ast;

/**
 * ExprStmt — an expression used as a statement.
 *
 * Example: f(x);  or  x fr 42;  (when parsed as expression-statement)
 *
 * The expression is evaluated for its side effects; its value (if any)
 * is discarded. The semicolon from the CST is stripped in the AST.
 */
public class ExprStmt extends Stmt {
    public final Expr expression;

    public ExprStmt(Expr expression, int line) {
        super(line);
        this.expression = expression;
    }

    @Override
    public String nodeName() { return "ExprStmt"; }
}
