package ast;

/**
 * IfStmt — conditional branching (hearmeout / perhaps / nvm).
 *
 * GenZ:   hearmeout (x highkey 0) { ... } perhaps (x == 0) { ... } nvm { ... }
 * C:      if       (x > 0)       { ... } else if (x == 0) { ... } else { ... }
 *
 * CONCEPT: Recursive Else-If Representation
 *   Rather than storing a flat list of else-if branches, the AST uses a
 *   recursive structure: the "elseIfBranch" field is itself an IfStmt.
 *   This naturally models the chain:
 *     IfStmt(cond1, block1, elseIf=IfStmt(cond2, block2, elseBlock=block3))
 *
 *   Only one of elseIfBranch or elseBlock is non-null at a time:
 *   - elseIfBranch != null → there's a "perhaps" (else-if) following
 *   - elseBlock != null    → there's a final "nvm" (else)
 *   - both null            → no else clause
 */
public class IfStmt extends Stmt {
    public final Expr condition;
    public final BlockStmt thenBlock;
    public final IfStmt elseIfBranch;     // "perhaps" → another IfStmt (nullable)
    public final BlockStmt elseBlock;     // "nvm" → final else block (nullable)

    public IfStmt(Expr condition, BlockStmt thenBlock,
                  IfStmt elseIfBranch, BlockStmt elseBlock, int line) {
        super(line);
        this.condition     = condition;
        this.thenBlock     = thenBlock;
        this.elseIfBranch  = elseIfBranch;
        this.elseBlock     = elseBlock;
    }

    @Override
    public String nodeName() { return "IfStmt"; }
}
