package ast;

/**
 * ArrayAccessExpr — indexing into a catalog (array).
 *
 * Example: arr[i], data[0]
 *
 * The brackets are stripped in the AST; only the array name and
 * index expression remain.
 */
public class ArrayAccessExpr extends Expr {
    public final String arrayName;   // The array variable name
    public final Expr index;         // The index expression

    public ArrayAccessExpr(String arrayName, Expr index, int line) {
        super(line);
        this.arrayName = arrayName;
        this.index     = index;
    }

    @Override
    public String nodeName() { return "ArrayAccessExpr"; }
}
