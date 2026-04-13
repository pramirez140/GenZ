package ast;

/**
 * DoWhileStmt — a do-while loop (post_once ... keep_it_going).
 *
 * GenZ:   post_once { ... } keep_it_going (x highkey 0);
 * C:      do        { ... } while         (x > 0);
 *
 * The body executes at least once before the condition is checked.
 */
public class DoWhileStmt extends Stmt {
    public final BlockStmt body;
    public final Expr condition;

    public DoWhileStmt(BlockStmt body, Expr condition, int line) {
        super(line);
        this.body      = body;
        this.condition = condition;
    }

    @Override
    public String nodeName() { return "DoWhileStmt"; }
}
