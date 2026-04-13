package ast;

/**
 * InputStmt — input statement (listenclosely).
 *
 * GenZ:   listenclosely(x);
 * C:      scanf("%d", &x);
 *
 * Reads input from the user and stores it in the named variable.
 */
public class InputStmt extends Stmt {
    public final String targetVar;   // The variable to read into

    public InputStmt(String targetVar, int line) {
        super(line);
        this.targetVar = targetVar;
    }

    @Override
    public String nodeName() { return "InputStmt"; }
}
