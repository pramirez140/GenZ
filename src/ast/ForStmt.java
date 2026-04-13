package ast;

/**
 * ForStmt — a for loop (far).
 *
 * GenZ:   far (number fr i fr 0 | i lowkey 10 | i++) { ... }
 * C:      for (int i = 0;       i < 10;       i++)  { ... }
 *
 * Note: GenZ uses PIPE '|' as the separator (not ';' like C).
 * The pipes are stripped in the AST — only the three parts remain.
 *
 * The 'init' field can be a VarDecl (new variable) or an ExprStmt (assignment).
 * It's nullable for cases like: far ( | condition | update)
 */
public class ForStmt extends Stmt {
    public final Stmt init;          // Initializer: VarDecl or ExprStmt (nullable)
    public final Expr condition;     // Loop condition
    public final Expr update;        // Update expression, e.g., i++ (nullable)
    public final BlockStmt body;

    public ForStmt(Stmt init, Expr condition, Expr update, BlockStmt body, int line) {
        super(line);
        this.init      = init;
        this.condition  = condition;
        this.update     = update;
        this.body       = body;
    }

    @Override
    public String nodeName() { return "ForStmt"; }
}
