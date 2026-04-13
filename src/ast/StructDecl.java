package ast;

import java.util.List;

/**
 * StructDecl — a struct/record type declaration (outfit).
 *
 * GenZ:   outfit Point { number fr x; number fr y; };
 * C:      struct Point { int x; int y; };
 *
 * The braces, "outfit" keyword, and trailing semicolon are stripped.
 * Fields are represented as VarDecl nodes.
 */
public class StructDecl extends Decl {
    public final String name;
    public final List<VarDecl> fields;

    public StructDecl(String name, List<VarDecl> fields, int line) {
        super(line);
        this.name   = name;
        this.fields = fields;
    }

    @Override
    public String nodeName() { return "StructDecl"; }
}
