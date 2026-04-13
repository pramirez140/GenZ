package ast;

/**
 * Stmt — abstract base class for all statement nodes in the AST.
 *
 * CONCEPT: Statements vs. Expressions
 *   Statements perform ACTIONS (control flow, I/O, declarations).
 *   They don't produce values — you can't write: x fr (hearmeout (y) {...})
 *
 * Statement subclass hierarchy:
 *   Stmt
 *   ├── BlockStmt         — { stmt1; stmt2; ... }
 *   ├── IfStmt            — hearmeout / perhaps / nvm
 *   ├── WhileStmt         — takeas (cond) { ... }
 *   ├── ForStmt           — far (init | cond | update) { ... }
 *   ├── DoWhileStmt       — post_once { ... } keep_it_going (cond);
 *   ├── SwitchStmt        — consider (expr) { checkmeout ... idc ... }
 *   ├── ReturnStmt        — micdrop expr;
 *   ├── BreakStmt         — ragequit;
 *   ├── ContinueStmt      — sayless;
 *   ├── PrintStmt         — yap("...", args);
 *   ├── InputStmt         — listenclosely(var);
 *   ├── ExprStmt          — expression used as statement
 *   └── Decl (subclass)   — declarations (variables, functions, etc.)
 */
public abstract class Stmt extends ASTNode {
    protected Stmt(int line) {
        super(line);
    }
}
