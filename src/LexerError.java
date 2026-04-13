/**
 * LexerError — represents an error detected during lexical analysis.
 *
 * CONCEPT: Error Recovery
 *   Instead of crashing on the first invalid character or unclosed string,
 *   the Lexer records errors here and continues scanning. This lets users
 *   see MULTIPLE errors in one compilation pass rather than fixing them
 *   one at a time. The Lexer emits UNKNOWN tokens for invalid sequences
 *   and stores the corresponding LexerError with a human-readable message.
 */
public class LexerError {
    public final String message;   // What went wrong (e.g., "Unclosed string literal")
    public final int line;         // Where in the source it happened

    public LexerError(String message, int line) {
        this.message = message;
        this.line    = line;
    }

    @Override
    public String toString() {
        return "LEXER ERROR at line " + line + ": " + message;
    }
}