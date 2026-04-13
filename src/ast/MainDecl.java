package ast;

/**
 * MainDecl — the program entry point.
 *
 * GenZ:   maincharacter () { ... }
 * C:      int main() { ... }
 *
 * The "maincharacter" keyword and empty parentheses are stripped.
 * Only the body block remains.
 */
public class MainDecl extends Decl {
    public final BlockStmt body;

    public MainDecl(BlockStmt body, int line) {
        super(line);
        this.body = body;
    }

    @Override
    public String nodeName() { return "MainDecl"; }
}
