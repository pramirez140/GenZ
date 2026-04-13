/**
 * Token — a single classified unit produced by the Lexer.
 *
 * CONCEPT: Lexeme vs. Token
 *   A LEXEME is the raw character sequence from source code (e.g., "42", "hearmeout").
 *   A TOKEN is a lexeme paired with its classification (type) and location (line).
 *   Example: the lexeme "42" becomes Token(INT_LITERAL, "42", line=3).
 *
 * The Token is the interface between the Lexer and the Parser:
 *   Source text → [Lexer] → List<Token> → [Parser] → Parse Tree
 */
public class Token {
    public final TokenType type;   // The classification (what kind of token)
    public final String value;     // The original lexeme (raw text from source)
    public final int line;         // Source line number (used in error messages)

    public Token(TokenType type, String value, int line) {
        this.type  = type;
        this.value = value;
        this.line  = line;
    }

    @Override
    public String toString() {
        return "Token(" + type + ", \"" + value + "\", line=" + line + ")";
    }
}