import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Main — the compiler driver that orchestrates the pipeline.
 *
 * The classic compiler pipeline:
 *   Source Code → [LEXER] → Tokens → [PARSER] → CST → [AST Builder] → AST → ...
 *                  Phase 1             Phase 2            Phase 3
 *
 * This driver runs Phase 1 (lexical analysis) and Phase 2 (syntactic analysis).
 * If the Lexer detects errors (unclosed strings, unknown characters, etc.),
 * we report them and stop — there's no point parsing invalid tokens.
 */
public class Main {
    public static void main(String[] args) throws IOException {
        // Read the entire source file into a single String
        String source = new String(Files.readAllBytes(Paths.get("test2.genz")));

        // ── Phase 1: Lexical Analysis ───────────────────────
        // Convert raw characters into a classified list of tokens.
        Lexer lexer = new Lexer(source);
        List<Token> tokens = lexer.tokenize();

        // Report lexer errors (if any) and stop — no point parsing bad tokens
        if (lexer.hasErrors()) {
            System.out.println("=== LEXER ERRORS ===");
            for (LexerError error : lexer.getErrors()) {
                System.out.println(error);
            }
            System.out.println("====================\n");
            return;
        }

        // Display the token stream (useful for debugging the lexer)
        System.out.println("=== TOKENS ===");
        for (Token token : tokens) {
            System.out.println(token);
        }

        // ── Phase 2: Syntactic Analysis ─────────────────────
        // Verify token sequence follows grammar rules; build the parse tree (CST).
        Parser parser = new Parser(tokens);
        ParseTree parseTree = parser.parse();
        parseTree.print();

        // ── Phase 3: CST → AST Transformation ──────────────
        // Strip punctuation and wrapper nodes, producing a clean AST.
        System.out.println();
        ASTBuilder builder = new ASTBuilder();
        ASTProgram ast = builder.build(parseTree);
        new ASTPrinter().print(ast);
    }
}
