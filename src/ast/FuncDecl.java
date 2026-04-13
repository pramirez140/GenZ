package ast;

import java.util.List;

/**
 * FuncDecl — a function declaration.
 *
 * GenZ:   sidequest number add(|number||a|, |number||b|) { micdrop a + b; }
 * C:      int add(int a, int b) { return a + b; }
 *
 * The "sidequest" keyword, parentheses, pipe delimiters, and commas
 * are all stripped. The AST keeps: return type, name, parameters, body.
 */
public class FuncDecl extends Decl {
    public final TypeSpec returnType;
    public final String name;
    public final List<Param> params;
    public final BlockStmt body;

    public FuncDecl(TypeSpec returnType, String name,
                    List<Param> params, BlockStmt body, int line) {
        super(line);
        this.returnType = returnType;
        this.name       = name;
        this.params     = params;
        this.body       = body;
    }

    @Override
    public String nodeName() { return "FuncDecl"; }
}
