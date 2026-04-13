package ast;

import java.util.List;

/**
 * EnumDecl — an enumeration type declaration (picks).
 *
 * GenZ:   picks Color { RED, GREEN, BLUE };
 * C:      enum Color { RED, GREEN, BLUE };
 *
 * The braces, commas, "picks" keyword, and semicolon are stripped.
 * Only the enum name and value names remain.
 */
public class EnumDecl extends Decl {
    public final String name;
    public final List<String> values;

    public EnumDecl(String name, List<String> values, int line) {
        super(line);
        this.name   = name;
        this.values = values;
    }

    @Override
    public String nodeName() { return "EnumDecl"; }
}
