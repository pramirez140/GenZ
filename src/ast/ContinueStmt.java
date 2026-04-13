package ast;

/**
 * ContinueStmt — skips to the next loop iteration (sayless).
 *
 * GenZ: sayless;
 * C:    continue;
 */
public class ContinueStmt extends Stmt {
    public ContinueStmt(int line) {
        super(line);
    }

    @Override
    public String nodeName() { return "ContinueStmt"; }
}
