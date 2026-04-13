package ast;

/**
 * ImportDecl — an import statement (inject).
 *
 * GenZ:   inject "math.genz";
 * C:      #include "math.h"
 *
 * The "inject" keyword and semicolon are stripped. Only the path remains.
 */
public class ImportDecl extends Decl {
    public final String path;

    public ImportDecl(String path, int line) {
        super(line);
        this.path = path;
    }

    @Override
    public String nodeName() { return "ImportDecl"; }
}
