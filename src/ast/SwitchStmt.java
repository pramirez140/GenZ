package ast;

import java.util.List;

/**
 * SwitchStmt — a switch statement (consider).
 *
 * GenZ:   consider (day) { checkmeout 1: ... checkmeout 2: ... idc: ... }
 * C:      switch   (day) { case 1:       ... case 2:       ... default: ... }
 *
 * Each case is represented by a CaseClause inner class.
 * If matchValue is null, it's the default case (idc).
 */
public class SwitchStmt extends Stmt {
    public final Expr subject;              // The expression being switched on
    public final List<CaseClause> cases;    // All case/default clauses

    public SwitchStmt(Expr subject, List<CaseClause> cases, int line) {
        super(line);
        this.subject = subject;
        this.cases   = cases;
    }

    @Override
    public String nodeName() { return "SwitchStmt"; }

    // Inner helper class for individual case clauses
    public static class CaseClause {
        public final Expr matchValue;        // The literal to match (null for "idc"/default)
        public final List<Stmt> body;        // Statements in this case branch

        public CaseClause(Expr matchValue, List<Stmt> body) {
            this.matchValue = matchValue;
            this.body       = body;
        }

        public boolean isDefault() {
            return matchValue == null;
        }
    }
}
