package ast;

/**
 * LiteralExpr — a constant value written directly in source code.
 *
 * Examples: 42, 3.14, "hello", 'a', nocap, cap
 *
 * The 'value' field stores the parsed Java object:
 *   INT_LITERAL    → Integer
 *   FLOAT_LITERAL  → Double
 *   STRING_LITERAL → String
 *   CHAR_LITERAL   → Character
 *   TRUE/FALSE     → Boolean
 *
 * The 'kind' field preserves the original literal type as a String
 * ("INT", "FLOAT", "STRING", "CHAR", "BOOL") so later phases (type
 * checking) know what type the literal represents.
 */
public class LiteralExpr extends Expr {
    public final Object value;      // The parsed value (Integer, Double, String, etc.)
    public final String kind;       // "INT", "FLOAT", "STRING", "CHAR", "BOOL"

    public LiteralExpr(Object value, String kind, int line) {
        super(line);
        this.value = value;
        this.kind  = kind;
    }

    @Override
    public String nodeName() { return "LiteralExpr"; }
}
