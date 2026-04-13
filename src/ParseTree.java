/**
 * ParseTree — wrapper around the root TreeNode of a Concrete Syntax Tree.
 *
 * CONCEPT: Parse Tree in the Compiler Pipeline
 *   Source → [Lexer] → Tokens → [Parser] → ParseTree → [ASTBuilder] → AST → ...
 *
 *   The ParseTree is the output of Phase 2 (syntactic analysis). It proves
 *   that the token sequence is grammatically valid and captures the full
 *   hierarchical structure of the program, including all punctuation tokens.
 *   Later compiler phases (semantic analysis, code generation) typically
 *   work on the AST, which is a cleaned-up version of this tree.
 */
public class ParseTree {
    private TreeNode root;
    private int nodeCount;

    public ParseTree(TreeNode root) {
        this.root      = root;
        this.nodeCount = 0;
    }

    public TreeNode getRoot() { return root; }

    public void print() {
        System.out.println("=== PARSE TREE (CST) ===");
        root.print("");
    }
}
