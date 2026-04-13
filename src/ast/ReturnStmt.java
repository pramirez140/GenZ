package ast;

/**
 * ReturnStmt — a return statement (micdrop).
 *
 * GenZ:   micdrop a + b;   (return with value)
 *         micdrop;          (void return)
 * C:      return a + b;
 *         return;
 */
public class ReturnStmt extends Stmt {
    public final Expr value;   // The return value (null for void returns)

    public ReturnStmt(Expr value, int line) {
        super(line);
        this.value = value;
    }

    @Override
    public String nodeName() { return "ReturnStmt"; }
}
