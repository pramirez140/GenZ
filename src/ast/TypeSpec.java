package ast;

/**
 * TypeSpec — represents a type specifier in the GenZ language.
 *
 * Handles three forms:
 *   - Plain type:     number, real, muchotexto, maybe, letter, sixseven
 *   - Const type:     solid number  (immutable)
 *   - Array type:     catalog<number>  (generic collection)
 *
 * In the CST these are nested nodes with angle brackets and keywords.
 * The AST collapses them into a single object with boolean flags.
 */
public class TypeSpec {

    // The six primitive types in GenZ
    public enum BaseType {
        NUMBER,      // int
        REAL,        // float
        MUCHOTEXTO,  // string
        MAYBE,       // bool
        LETTER,      // char
        SIXSEVEN     // void
    }

    public final BaseType base;     // The underlying primitive type
    public final boolean isArray;   // true if catalog<T>
    public final boolean isConst;   // true if solid (immutable)

    public TypeSpec(BaseType base, boolean isArray, boolean isConst) {
        this.base    = base;
        this.isArray = isArray;
        this.isConst = isConst;
    }

    @Override
    public String toString() {
        String s = "";
        if (isConst) s += "solid ";
        if (isArray) s += "catalog<";
        s += base.name().toLowerCase();
        if (isArray) s += ">";
        return s;
    }
}
