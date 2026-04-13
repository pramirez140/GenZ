package ast;

/**
 * IdentifierExpr — a reference to a named variable or parameter.
 *
 * Example: x, myVar, counter
 *
 * In later compiler phases (semantic analysis), this node would be
 * resolved to a symbol table entry to check: Does this variable exist?
 * What type does it have? Is it in scope?
 */
public class IdentifierExpr extends Expr {
    public final String name;

    public IdentifierExpr(String name, int line) {
        super(line);
        this.name = name;
    }

    @Override
    public String nodeName() { return "IdentifierExpr"; }
}
