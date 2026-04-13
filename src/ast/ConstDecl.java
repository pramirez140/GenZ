package ast;

/**
 * ConstDecl — a constant declaration (always has an initializer).
 *
 * GenZ:   solid number fr PI fr 3;
 * C:      const int PI = 3;
 */
public class ConstDecl extends Decl {
    public final TypeSpec type;
    public final String name;
    public final Expr initializer;   // Always non-null for constants

    public ConstDecl(TypeSpec type, String name, Expr initializer, int line) {
        super(line);
        this.type        = type;
        this.name        = name;
        this.initializer = initializer;
    }

    @Override
    public String nodeName() { return "ConstDecl"; }
}
