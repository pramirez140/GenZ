package ast;

import java.util.List;

/**
 * CallExpr — a function call expression.
 *
 * Example: add(1, 2), print("hello")
 *
 * The AST strips away the parentheses and commas from the CST.
 * Only the function name and argument expressions remain.
 */
public class CallExpr extends Expr {
    public final String funcName;     // Name of the function being called
    public final List<Expr> args;     // Evaluated argument expressions

    public CallExpr(String funcName, List<Expr> args, int line) {
        super(line);
        this.funcName = funcName;
        this.args     = args;
    }

    @Override
    public String nodeName() { return "CallExpr"; }
}
