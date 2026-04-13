package ast;

import java.util.List;

/**
 * ASTProgram — the root node of the Abstract Syntax Tree.
 *
 * Contains the ordered list of top-level declarations:
 * functions, the main function, global variables, structs, enums, imports.
 *
 * This is the entry point for any AST traversal (printing, type checking,
 * code generation, etc.).
 */
public class ASTProgram extends ASTNode {
    public final List<Decl> declarations;

    public ASTProgram(List<Decl> declarations, int line) {
        super(line);
        this.declarations = declarations;
    }

    @Override
    public String nodeName() { return "Program"; }
}
