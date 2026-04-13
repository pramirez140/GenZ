package ast;

/**
 * WhileStmt — a while loop (takeas).
 *
 * GenZ:   takeas (x highkey 0) { ... }
 * C:      while  (x > 0)      { ... }
 */
public class WhileStmt extends Stmt {
    public final Expr condition;
    public final BlockStmt body;

    public WhileStmt(Expr condition, BlockStmt body, int line) {
        super(line);
        this.condition = condition;
        this.body      = body;
    }

    @Override
    public String nodeName() { return "WhileStmt"; }
}
