package ast;

/**
 * BreakStmt — exits the nearest enclosing loop or switch (ragequit).
 *
 * GenZ: ragequit;
 * C:    break;
 */
public class BreakStmt extends Stmt {
    public BreakStmt(int line) {
        super(line);
    }

    @Override
    public String nodeName() { return "BreakStmt"; }
}
