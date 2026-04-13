package ast;

/**
 * VarDecl — a variable declaration.
 *
 * GenZ:   number fr x fr 42;   (with initializer)
 *         number fr x;          (without initializer)
 * C:      int x = 42;
 *         int x;
 *
 * The two "fr" keywords and the semicolon are stripped in the AST.
 */
public class VarDecl extends Decl {
    public final TypeSpec type;
    public final String name;
    public final Expr initializer;   // The assigned value (null if uninitialized)

    public VarDecl(TypeSpec type, String name, Expr initializer, int line) {
        super(line);
        this.type        = type;
        this.name        = name;
        this.initializer = initializer;
    }

    @Override
    public String nodeName() { return "VarDecl"; }
}
