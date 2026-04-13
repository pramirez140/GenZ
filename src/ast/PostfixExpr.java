package ast;

/**
 * PostfixExpr — post-increment (x++) or post-decrement (x--).
 *
 * The operator is stored as a String ("++" or "--") rather than a TokenType
 * because the Lexer emits PLUS with value "++" — the token type alone
 * doesn't distinguish + from ++.
 */
public class PostfixExpr extends Expr {
    public final String varName;     // The variable being incremented/decremented
    public final String operator;    // "++" or "--"

    public PostfixExpr(String varName, String operator, int line) {
        super(line);
        this.varName  = varName;
        this.operator = operator;
    }

    @Override
    public String nodeName() { return "PostfixExpr"; }
}
