package ast;

/**
 * Param — a function parameter.
 *
 * GenZ syntax: |number||x|  →  Param(type=NUMBER, name="x")
 *
 * In the CST, a param has 6 children: PIPE, type, PIPE, PIPE, ID, PIPE.
 * The AST strips all four pipes and keeps only type + name.
 */
public class Param {
    public final TypeSpec type;
    public final String name;

    public Param(TypeSpec type, String name) {
        this.type = type;
        this.name = name;
    }
}
