package ast;

import java.util.List;

/**
 * BlockStmt — a sequence of statements enclosed in braces.
 *
 * CST: { [LBRACE] <stmt> <stmt> ... [RBRACE] }
 * AST: BlockStmt(statements=[stmt1, stmt2, ...])
 *
 * The braces are purely syntactic — the AST just keeps the statement list.
 * Blocks also define a new SCOPE in languages with lexical scoping.
 */
public class BlockStmt extends Stmt {
    public final List<Stmt> statements;

    public BlockStmt(List<Stmt> statements, int line) {
        super(line);
        this.statements = statements;
    }

    @Override
    public String nodeName() { return "BlockStmt"; }
}
