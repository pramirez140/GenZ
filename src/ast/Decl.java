package ast;

/**
 * Decl — abstract base class for all declaration nodes.
 *
 * Decl extends Stmt because declarations can appear where statements appear
 * (e.g., variable declarations inside a block). This is a common design in
 * compiler ASTs — it avoids needing a separate "statement-or-declaration" type.
 *
 * Declaration subclass hierarchy:
 *   Decl (extends Stmt)
 *   ├── VarDecl        — number fr x fr 42;
 *   ├── ConstDecl      — solid number fr PI fr 3;
 *   ├── FuncDecl       — sidequest number add(...) { ... }
 *   ├── MainDecl       — maincharacter () { ... }
 *   ├── StructDecl     — outfit Point { ... };
 *   ├── EnumDecl       — picks Color { RED, GREEN, BLUE };
 *   └── ImportDecl     — inject "math.genz";
 */
public abstract class Decl extends Stmt {
    protected Decl(int line) {
        super(line);
    }
}
