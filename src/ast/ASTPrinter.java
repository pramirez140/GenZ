import java.util.List;

/**
 * ASTPrinter — prints the AST in a human-readable indented format.
 *
 * CONCEPT: Tree Traversal for Debugging
 *   This uses a simple recursive depth-first traversal with instanceof
 *   checks to dispatch to the appropriate print logic for each node type.
 *
 *   A more sophisticated approach would use the VISITOR PATTERN (an interface
 *   with visit(XxxNode) for each type), but instanceof chains are perfectly
 *   fine for a learning project and easier to follow.
 *
 * Output example:
 *   Program
 *     MainDecl
 *       Block
 *         VarDecl: number x
 *           Literal(INT): 42
 *         VarDecl: muchotexto msg
 *           Literal(STRING): "hello"
 */
public class ASTPrinter {

    public void print(ASTNode node) {
        System.out.println("=== ABSTRACT SYNTAX TREE (AST) ===");
        print(node, "");
    }

    private void print(ASTNode node, String indent) {
        if (node == null) return;

        // ── Program ─────────────────────────────────────────
        if (node instanceof ASTProgram) {
            ASTProgram prog = (ASTProgram) node;
            System.out.println(indent + "Program");
            for (Decl d : prog.declarations) {
                print(d, indent + "  ");
            }
        }

        // ── Declarations ────────────────────────────────────
        else if (node instanceof MainDecl) {
            MainDecl m = (MainDecl) node;
            System.out.println(indent + "MainDecl");
            print(m.body, indent + "  ");
        }
        else if (node instanceof FuncDecl) {
            FuncDecl f = (FuncDecl) node;
            System.out.println(indent + "FuncDecl: " + f.returnType + " " + f.name
                    + "(" + formatParams(f.params) + ")");
            print(f.body, indent + "  ");
        }
        else if (node instanceof VarDecl) {
            VarDecl v = (VarDecl) node;
            System.out.println(indent + "VarDecl: " + v.type + " " + v.name);
            if (v.initializer != null) print(v.initializer, indent + "  ");
        }
        else if (node instanceof ConstDecl) {
            ConstDecl c = (ConstDecl) node;
            System.out.println(indent + "ConstDecl: " + c.type + " " + c.name);
            print(c.initializer, indent + "  ");
        }
        else if (node instanceof StructDecl) {
            StructDecl s = (StructDecl) node;
            System.out.println(indent + "StructDecl: " + s.name);
            for (VarDecl field : s.fields) print(field, indent + "  ");
        }
        else if (node instanceof EnumDecl) {
            EnumDecl e = (EnumDecl) node;
            System.out.println(indent + "EnumDecl: " + e.name + " {" + String.join(", ", e.values) + "}");
        }
        else if (node instanceof ImportDecl) {
            ImportDecl i = (ImportDecl) node;
            System.out.println(indent + "ImportDecl: \"" + i.path + "\"");
        }

        // ── Statements ──────────────────────────────────────
        else if (node instanceof BlockStmt) {
            BlockStmt b = (BlockStmt) node;
            System.out.println(indent + "Block");
            for (Stmt s : b.statements) print(s, indent + "  ");
        }
        else if (node instanceof IfStmt) {
            IfStmt i = (IfStmt) node;
            System.out.println(indent + "IfStmt");
            System.out.println(indent + "  condition:");
            print(i.condition, indent + "    ");
            System.out.println(indent + "  then:");
            print(i.thenBlock, indent + "    ");
            if (i.elseIfBranch != null) {
                System.out.println(indent + "  elseIf:");
                print(i.elseIfBranch, indent + "    ");
            }
            if (i.elseBlock != null) {
                System.out.println(indent + "  else:");
                print(i.elseBlock, indent + "    ");
            }
        }
        else if (node instanceof WhileStmt) {
            WhileStmt w = (WhileStmt) node;
            System.out.println(indent + "WhileStmt");
            System.out.println(indent + "  condition:");
            print(w.condition, indent + "    ");
            print(w.body, indent + "  ");
        }
        else if (node instanceof ForStmt) {
            ForStmt f = (ForStmt) node;
            System.out.println(indent + "ForStmt");
            if (f.init != null) { System.out.println(indent + "  init:"); print(f.init, indent + "    "); }
            if (f.condition != null) { System.out.println(indent + "  condition:"); print(f.condition, indent + "    "); }
            if (f.update != null) { System.out.println(indent + "  update:"); print(f.update, indent + "    "); }
            print(f.body, indent + "  ");
        }
        else if (node instanceof DoWhileStmt) {
            DoWhileStmt d = (DoWhileStmt) node;
            System.out.println(indent + "DoWhileStmt");
            print(d.body, indent + "  ");
            System.out.println(indent + "  condition:");
            print(d.condition, indent + "    ");
        }
        else if (node instanceof SwitchStmt) {
            SwitchStmt s = (SwitchStmt) node;
            System.out.println(indent + "SwitchStmt");
            System.out.println(indent + "  subject:");
            print(s.subject, indent + "    ");
            for (SwitchStmt.CaseClause c : s.cases) {
                if (c.isDefault()) {
                    System.out.println(indent + "  default:");
                } else {
                    System.out.println(indent + "  case:");
                    print(c.matchValue, indent + "    ");
                }
                for (Stmt stmt : c.body) print(stmt, indent + "    ");
            }
        }
        else if (node instanceof ReturnStmt) {
            ReturnStmt r = (ReturnStmt) node;
            System.out.println(indent + "ReturnStmt");
            if (r.value != null) print(r.value, indent + "  ");
        }
        else if (node instanceof BreakStmt) {
            System.out.println(indent + "BreakStmt");
        }
        else if (node instanceof ContinueStmt) {
            System.out.println(indent + "ContinueStmt");
        }
        else if (node instanceof PrintStmt) {
            PrintStmt p = (PrintStmt) node;
            if (p.formatString != null) {
                System.out.println(indent + "PrintStmt: \"" + p.formatString + "\"");
            } else {
                System.out.println(indent + "PrintStmt");
            }
            for (Expr arg : p.args) print(arg, indent + "  ");
        }
        else if (node instanceof InputStmt) {
            InputStmt i = (InputStmt) node;
            System.out.println(indent + "InputStmt: " + i.targetVar);
        }
        else if (node instanceof ExprStmt) {
            ExprStmt e = (ExprStmt) node;
            System.out.println(indent + "ExprStmt");
            print(e.expression, indent + "  ");
        }

        // ── Expressions ─────────────────────────────────────
        else if (node instanceof BinaryExpr) {
            BinaryExpr b = (BinaryExpr) node;
            System.out.println(indent + "BinaryExpr: " + b.operator);
            print(b.left, indent + "  ");
            print(b.right, indent + "  ");
        }
        else if (node instanceof UnaryExpr) {
            UnaryExpr u = (UnaryExpr) node;
            System.out.println(indent + "UnaryExpr: " + u.operator);
            print(u.operand, indent + "  ");
        }
        else if (node instanceof LiteralExpr) {
            LiteralExpr l = (LiteralExpr) node;
            String display = l.kind.equals("STRING") ? "\"" + l.value + "\"" : String.valueOf(l.value);
            System.out.println(indent + "Literal(" + l.kind + "): " + display);
        }
        else if (node instanceof IdentifierExpr) {
            IdentifierExpr i = (IdentifierExpr) node;
            System.out.println(indent + "Identifier: " + i.name);
        }
        else if (node instanceof AssignExpr) {
            AssignExpr a = (AssignExpr) node;
            System.out.println(indent + "AssignExpr: " + a.target + " fr");
            print(a.value, indent + "  ");
        }
        else if (node instanceof CallExpr) {
            CallExpr c = (CallExpr) node;
            System.out.println(indent + "CallExpr: " + c.funcName);
            for (Expr arg : c.args) print(arg, indent + "  ");
        }
        else if (node instanceof ArrayAccessExpr) {
            ArrayAccessExpr a = (ArrayAccessExpr) node;
            System.out.println(indent + "ArrayAccess: " + a.arrayName);
            print(a.index, indent + "  ");
        }
        else if (node instanceof PostfixExpr) {
            PostfixExpr p = (PostfixExpr) node;
            System.out.println(indent + "PostfixExpr: " + p.varName + p.operator);
        }
        else {
            System.out.println(indent + "??? " + node.getClass().getSimpleName());
        }
    }

    // Format parameter list for function declarations
    private String formatParams(List<Param> params) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < params.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(params.get(i).type).append(" ").append(params.get(i).name);
        }
        return sb.toString();
    }
}
