import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Lexer (Scanner) — Phase 1 of the compiler pipeline.
 *
 * CONCEPT: Lexical Analysis / Finite Automaton
 *   The Lexer reads source code CHARACTER BY CHARACTER and groups characters
 *   into Tokens. Conceptually, it's a finite automaton (FA): the current
 *   character determines which state transition to follow (letter → readWord,
 *   digit → readNumber, quote → readString, etc.).
 *
 * CONCEPT: Maximal Munch
 *   Each read*() method consumes as many characters as possible that belong
 *   to the current token. For example, readWord() keeps going until it hits
 *   a non-alphanumeric character, ensuring "hearmeout" is ONE token, not
 *   "hear" + "me" + "out".
 *
 * Input:  String (raw source code)
 * Output: List<Token> (classified lexemes ready for the Parser)
 */
public class Lexer {

    private final String source;   // Complete source code as a single string
    private int pos;               // Current read position (the "scanner head")
    private int line;              // Current line number (for error reporting)
    private final List<Token> tokens;
    private final List<LexerError> errors = new ArrayList<>();

    // ── Reserved Words Table ────────────────────────────────
    //
    // CONCEPT: Keyword vs. Identifier
    //   When the lexer reads a word like "hearmeout", it could be a keyword
    //   or a user-defined name. This map resolves the ambiguity: if the word
    //   is in the map → it's a keyword; otherwise → it's an identifier (ID).
    //   This is how every language distinguishes "if" from "myVariable".
    private static final Map<String, TokenType> KEYWORDS = new HashMap<>();

    static {
        // Data types
        KEYWORDS.put("number",        TokenType.NUMBER);
        KEYWORDS.put("real",          TokenType.REAL);
        KEYWORDS.put("muchotexto",    TokenType.MUCHOTEXTO);
        KEYWORDS.put("maybe",         TokenType.MAYBE);
        KEYWORDS.put("letter",        TokenType.LETTER);
        KEYWORDS.put("sixseven",      TokenType.SIXSEVEN);
        KEYWORDS.put("solid",         TokenType.CONST);
        KEYWORDS.put("catalog",       TokenType.CATALOG);

        // Boolean literals
        KEYWORDS.put("nocap",         TokenType.TRUE);
        KEYWORDS.put("cap",           TokenType.FALSE);

        // Control flow
        KEYWORDS.put("hearmeout",     TokenType.HEARMEOUT);
        KEYWORDS.put("nvm",           TokenType.NVM);
        KEYWORDS.put("perhaps",       TokenType.PERHAPS);
        KEYWORDS.put("consider",      TokenType.CONSIDER);
        KEYWORDS.put("checkmeout",    TokenType.CHECKMEOUT);
        KEYWORDS.put("idc",           TokenType.IDC);

        // Loops
        KEYWORDS.put("far",           TokenType.FAR);
        KEYWORDS.put("takeas",        TokenType.TAKEAS);
        KEYWORDS.put("post_once",     TokenType.POST_ONCE);
        KEYWORDS.put("keep_it_going", TokenType.KEEP_IT_GOING);
        KEYWORDS.put("ragequit",      TokenType.RAGEQUIT);
        KEYWORDS.put("sayless",       TokenType.SAYLESS);

        // Functions
        KEYWORDS.put("sidequest",     TokenType.SIDEQUEST);
        KEYWORDS.put("micdrop",       TokenType.MICDROP);
        KEYWORDS.put("maincharacter", TokenType.MAINCHARACTER);

        // I/O
        KEYWORDS.put("yap",           TokenType.YAP);
        KEYWORDS.put("listenclosely", TokenType.LISTENCLOSELY);

        // Operators expressed as keywords (unique to GenZ!)
        // "fr" means assignment, "notfr" means !=, etc.
        KEYWORDS.put("fr",            TokenType.ASSIGN);
        KEYWORDS.put("notfr",         TokenType.NOTEQUAL);
        KEYWORDS.put("highkey",       TokenType.GREATER);
        KEYWORDS.put("lowkey",        TokenType.LESS);
        KEYWORDS.put("same",          TokenType.AND);
        KEYWORDS.put("or",            TokenType.OR);
        KEYWORDS.put("nahfam",        TokenType.NOT);

        // Advanced constructs
        KEYWORDS.put("inject",        TokenType.INJECT);
        KEYWORDS.put("outfit",        TokenType.OUTFIT);
        KEYWORDS.put("picks",         TokenType.PICKS);

        // Comments
        KEYWORDS.put("shortyap",      TokenType.SHORTYAP);
        KEYWORDS.put("longyap",       TokenType.LONGYAP);
    }

    public Lexer(String source) {
        this.source = source;
        this.pos    = 0;
        this.line   = 1;
        this.tokens = new ArrayList<>();
    }

    // ── Character Navigation ────────────────────────────────
    //
    // These three methods form the scanner's "read head":
    //   current() — look at the character under the head (no movement)
    //   peek()    — look one character AHEAD (1-char lookahead, LA(1))
    //   advance() — consume current character and move forward
    //
    // CONCEPT: Lookahead
    //   peek() is what lets us distinguish '<' from '<=' or '=' from '=='.
    //   We look ahead before committing to a token type. This makes the
    //   lexer an LA(1) scanner — at most 1 character of lookahead.

    private char current() {
        return pos < source.length() ? source.charAt(pos) : '\0';
    }

    private char peek() {
        return (pos + 1) < source.length() ? source.charAt(pos + 1) : '\0';
    }

    private char advance() {
        char c = source.charAt(pos++);
        if (c == '\n') line++;   // Track line numbers for error reporting
        return c;
    }

    // ── Main Scanning Loop ──────────────────────────────────
    //
    // CONCEPT: Dispatch on First Character
    //   The first character of each token tells us which category it belongs to:
    //     letter/_  → keyword or identifier
    //     digit     → integer or float literal
    //     "         → string literal
    //     '         → char literal
    //     otherwise → operator or punctuation symbol
    //   This is the core "routing" logic of the finite automaton.

    public List<Token> tokenize() {
        while (pos < source.length()) {
            skipWhitespace();
            if (pos >= source.length()) break;

            char c = current();

            if (Character.isLetter(c) || c == '_') {
                readWord();        // Keywords & identifiers
            } else if (Character.isDigit(c)) {
                readNumber();      // Integer & float literals
            } else if (c == '"') {
                readString();      // String literals "..."
            } else if (c == '\'') {
                readChar();        // Char literals '.'
            } else {
                readSymbol();      // Operators & punctuation
            }
        }
        // Every token stream ends with EOF — the Parser relies on this sentinel
        tokens.add(new Token(TokenType.EOF, "", line));
        return tokens;
    }

    private void skipWhitespace() {
        while (pos < source.length() && Character.isWhitespace(current())) {
            advance();
        }
    }

    // ── Word Scanner ────────────────────────────────────────
    //
    // Reads letters, digits, and underscores (maximal munch), then checks
    // the KEYWORDS table. If found → keyword token; if not → ID token.

    private void readWord() {
        int start = pos;
        while (pos < source.length() &&
                (Character.isLetterOrDigit(current()) || current() == '_')) {
            advance();
        }
        String word = source.substring(start, pos);
        TokenType type = KEYWORDS.getOrDefault(word, TokenType.ID);
        tokens.add(new Token(type, word, line));
    }

    // ── Number Scanner ──────────────────────────────────────
    //
    // Mini finite automaton with two accepting states:
    //   [digits]           → INT_LITERAL
    //   [digits].[digits]  → FLOAT_LITERAL
    //
    // The peek() after '.' prevents "42.hello" from being parsed as a float.
    // The dot only starts a decimal part if the next char is a digit.

    private void readNumber() {
        int start = pos;
        while (pos < source.length() && Character.isDigit(current())) advance();

        if (current() == '.' && Character.isDigit(peek())) {
            advance(); // consume '.'
            while (pos < source.length() && Character.isDigit(current())) advance();
            tokens.add(new Token(TokenType.FLOAT_LITERAL, source.substring(start, pos), line));
        } else {
            tokens.add(new Token(TokenType.INT_LITERAL, source.substring(start, pos), line));
        }
    }

    // ── String Scanner ──────────────────────────────────────
    //
    // Reads everything between matching double quotes.
    // If the closing quote is missing → records a LexerError and emits UNKNOWN.
    // This is ERROR RECOVERY: we don't crash, we report and continue.

    private void readString() {
        int startLine = line;
        advance(); // consume opening '"'
        int start = pos;
        while (pos < source.length() && current() != '"' && current() != '\n') {
            advance();
        }
        if (pos >= source.length() || current() == '\n') {
            errors.add(new LexerError("Unclosed string literal", startLine));
            tokens.add(new Token(TokenType.UNKNOWN, source.substring(start, pos), startLine));
            return;
        }
        String value = source.substring(start, pos);
        advance(); // consume closing '"'
        tokens.add(new Token(TokenType.STRING_LITERAL, value, startLine));
    }

    // ── Char Scanner ────────────────────────────────────────
    //
    // Expects exactly ONE character between single quotes: 'a'
    // More than one character (like 'ab') is an error.

    private void readChar() {
        int startLine = line;
        advance(); // consume opening '\''
        if (pos >= source.length()) {
            errors.add(new LexerError("Unclosed char literal", startLine));
            return;
        }
        char value = advance();
        if (pos >= source.length() || current() != '\'') {
            errors.add(new LexerError(
                    "Invalid char literal: expected closing ' after '" + value + "'", startLine));
            while (pos < source.length() && current() != '\'' && current() != '\n') advance();
            if (check('\'')) advance();
            tokens.add(new Token(TokenType.UNKNOWN, String.valueOf(value), startLine));
            return;
        }
        advance(); // consume closing '\''
        tokens.add(new Token(TokenType.CHAR_LITERAL, String.valueOf(value), startLine));
    }

    private boolean check(char c) {
        return pos < source.length() && source.charAt(pos) == c;
    }

    // ── Symbol Scanner ──────────────────────────────────────
    //
    // Handles operators and punctuation. Uses 1-char LOOKAHEAD to
    // distinguish single-char tokens from multi-char ones:
    //   '<' vs '<='    (peek at next char)
    //   '+' vs '++'    (peek at next char)
    //   '=' vs '=='    (peek at next char)
    //
    // Note: bare '=' produces UNKNOWN because GenZ uses "fr" for assignment.

    private void readSymbol() {
        char c = advance();
        switch (c) {
            case '+':
                if (current() == '+') { advance(); tokens.add(new Token(TokenType.PLUS,  "++", line)); }
                else tokens.add(new Token(TokenType.PLUS,  "+", line));
                break;
            case '-':
                if (current() == '-') { advance(); tokens.add(new Token(TokenType.MINUS, "--", line)); }
                else tokens.add(new Token(TokenType.MINUS, "-", line));
                break;
            case '*': tokens.add(new Token(TokenType.STAR,      "*",  line)); break;
            case '/': tokens.add(new Token(TokenType.SLASH,     "/",  line)); break;
            case '%': tokens.add(new Token(TokenType.MOD,       "%",  line)); break;
            case '(': tokens.add(new Token(TokenType.LPAREN,    "(",  line)); break;
            case ')': tokens.add(new Token(TokenType.RPAREN,    ")",  line)); break;
            case '{': tokens.add(new Token(TokenType.LBRACE,    "{",  line)); break;
            case '}': tokens.add(new Token(TokenType.RBRACE,    "}",  line)); break;
            case '[': tokens.add(new Token(TokenType.LBRACKET,  "[",  line)); break;
            case ']': tokens.add(new Token(TokenType.RBRACKET,  "]",  line)); break;
            case ';': tokens.add(new Token(TokenType.SEMICOLON, ";",  line)); break;
            case ',': tokens.add(new Token(TokenType.COMMA,     ",",  line)); break;
            case ':': tokens.add(new Token(TokenType.COLON,     ":",  line)); break;
            case '.': tokens.add(new Token(TokenType.DOT,       ".",  line)); break;
            case '|': tokens.add(new Token(TokenType.PIPE,      "|",  line)); break;
            case '&': tokens.add(new Token(TokenType.AMPERSAND, "&",  line)); break;
            // Multi-char operators: lookahead decides between 1-char and 2-char variants
            case '<':
                if (current() == '=') { advance(); tokens.add(new Token(TokenType.LESSEQUAL,    "<=", line)); }
                else tokens.add(new Token(TokenType.LANGLE, "<", line));
                break;
            case '>':
                if (current() == '=') { advance(); tokens.add(new Token(TokenType.GREATEREQUAL, ">=", line)); }
                else tokens.add(new Token(TokenType.RANGLE, ">", line));
                break;
            case '=':
                if (current() == '=') { advance(); tokens.add(new Token(TokenType.EQUALEQUAL,   "==", line)); }
                else tokens.add(new Token(TokenType.UNKNOWN, "=", line)); // bare '=' is invalid in GenZ
                break;
            default:
                // Unknown character → error recovery: record and continue
                errors.add(new LexerError(
                        "Unknown character '" + c + "'", line));
                tokens.add(new Token(TokenType.UNKNOWN, String.valueOf(c), line));
        }
    }

    public boolean hasErrors() {
        return !errors.isEmpty();
    }

    public LexerError[] getErrors() {
        return errors.toArray(new LexerError[0]);
    }
}
