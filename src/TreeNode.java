import java.util.ArrayList;
import java.util.List;

/**
 * TreeNode — a node in the Concrete Syntax Tree (CST).
 *
 * CONCEPT: Terminal vs. Non-Terminal
 *   - TERMINAL nodes (leaves) represent actual tokens from source code.
 *     They have token != null. Example: [INT_LITERAL = "42"]
 *   - NON-TERMINAL nodes (interior) represent grammar rules.
 *     They have token == null and a descriptive label. Example: <if_statement>
 *
 * CONCEPT: CST vs. AST
 *   A CST preserves EVERY token, including punctuation (semicolons, braces,
 *   parentheses, commas). An AST strips those away, keeping only semantically
 *   meaningful structure. This class builds CSTs; the AST layer transforms them.
 *
 * The tree structure mirrors the grammar's derivation:
 *   <program> → <declaration_list> → <declaration> → <variable_declaration> → ...
 *   Each grammar rule expansion becomes a parent-children relationship.
 */
public class TreeNode {
    public final String label;           // Non-terminal name (e.g., "if_statement") or token type name
    public final Token token;            // Non-null for terminals (leaves), null for non-terminals
    public final List<TreeNode> children;

    // Constructor for non-terminals (interior nodes representing grammar rules)
    public TreeNode(String label) {
        this.label    = label;
        this.token    = null;
        this.children = new ArrayList<>();
    }

    // Constructor for terminals (leaf nodes representing actual tokens)
    public TreeNode(Token token) {
        this.label    = token.type.name();
        this.token    = token;
        this.children = new ArrayList<>();  // Leaves have no children
    }

    public void addChild(TreeNode child) {
        children.add(child);
    }

    // Pretty-prints the tree with indentation to visualize the hierarchy.
    // Terminals show their value in brackets; non-terminals show their label in angle brackets.
    public void print(String indent) {
        if (token != null) {
            // Terminal: [TOKEN_TYPE = "lexeme"]
            System.out.println(indent + "[" + label + " = \"" + token.value + "\"]");
        } else {
            // Non-terminal: <rule_name> followed by indented children
            System.out.println(indent + "<" + label + ">");
            for (TreeNode child : children) {
                child.print(indent + "  ");
            }
        }
    }
}
