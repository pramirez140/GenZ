package ast;

/**
 * Expr — abstract base class for all expression nodes in the AST.
 *
 * CONCEPT: Expressions vs. Statements
 *   Expressions produce a VALUE:  2 + 3, x, f(a), arr[i]
 *   Statements perform an ACTION: if (...) {...}, while (...) {...}
 *
 * The expression subclass hierarchy:
 *   Expr
 *   ├── BinaryExpr        — a + b, a same b, x highkey y
 *   ├── UnaryExpr         — nahfam x, -x
 *   ├── LiteralExpr       — 42, 3.14, "hello", 'a', nocap, cap
 *   ├── IdentifierExpr    — variable reference: x, myVar
 *   ├── AssignExpr        — x fr 42 (as an expression)
 *   ├── CallExpr          — f(a, b)
 *   ├── ArrayAccessExpr   — arr[i]
 *   └── PostfixExpr       — x++, x--
 */
public abstract class Expr extends ASTNode {
    protected Expr(int line) {
        super(line);
    }
}
