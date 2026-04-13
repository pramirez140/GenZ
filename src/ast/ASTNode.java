package ast;

/**
 * ASTNode — abstract base class for all Abstract Syntax Tree nodes.
 *
 * CONCEPT: AST vs. CST
 *   The CST (Concrete Syntax Tree) preserves every token: semicolons, braces,
 *   parentheses, commas, keywords used purely for syntax. The AST strips all of
 *   that away and keeps only the SEMANTICALLY MEANINGFUL structure.
 *
 *   CST: <variable_declaration>
 *          <type_specifier>...[NUMBER]
 *          [ASSIGN = "fr"]
 *          [ID = "x"]
 *          [ASSIGN = "fr"]
 *          <expression>...[INT_LITERAL = "42"]
 *          [SEMICOLON = ";"]
 *
 *   AST: VarDecl(type=NUMBER, name="x", init=Literal(42))
 *
 * Every AST node stores the source line number for error reporting in later
 * compiler phases (type checking, code generation, etc.).
 */
public abstract class ASTNode {
    public final int line;  // Source line number for error messages

    protected ASTNode(int line) {
        this.line = line;
    }

    // Returns a human-readable name like "VarDecl", "BinaryExpr", etc.
    // Used by the ASTPrinter for debugging output.
    public abstract String nodeName();
}
