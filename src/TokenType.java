/**
 * TokenType — the complete set of TERMINAL SYMBOLS in the GenZ grammar.
 *
 * In compiler theory, a terminal symbol is an atomic element of the language
 * that cannot be broken down further. Every valid program is a sequence of
 * terminals. This enum defines ALL possible terminals; if a character sequence
 * doesn't map to one of these, it's a lexer error.
 *
 * The categories below mirror a typical language design:
 *   - Keywords (reserved words that have special meaning)
 *   - Operators (symbols that perform operations)
 *   - Punctuation (structural delimiters)
 *   - Literals (constant values written directly in code)
 *   - Special tokens (EOF marks end-of-input; UNKNOWN flags errors)
 */
public enum TokenType {

    // ── Data type keywords ──────────────────────────────────
    // These are the FIRST set tokens that begin a type specifier.
    // GenZ equivalent:  number=int, real=float, muchotexto=string,
    //                   maybe=bool, letter=char, sixseven=void
    NUMBER, REAL, MUCHOTEXTO, MAYBE, LETTER, SIXSEVEN,
    CONST,      // "solid" — marks a variable as immutable
    CATALOG,    // Generic collection type: catalog<number> ≈ int[]

    // ── Boolean literals ────────────────────────────────────
    // "nocap" = true (not lying), "cap" = false (lying)
    TRUE, FALSE,

    // ── Control flow keywords ───────────────────────────────
    // hearmeout=if, nvm=else, perhaps=else if
    // consider=switch, checkmeout=case, idc=default
    HEARMEOUT, NVM, PERHAPS, CONSIDER, CHECKMEOUT, IDC,

    // ── Loop keywords ───────────────────────────────────────
    // far=for, takeas=while, post_once/keep_it_going=do/while
    // ragequit=break, sayless=continue
    FAR, TAKEAS, POST_ONCE, KEEP_IT_GOING, RAGEQUIT, SAYLESS,

    // ── Function keywords ───────────────────────────────────
    // sidequest=function, micdrop=return, maincharacter=main
    SIDEQUEST, MICDROP, MAINCHARACTER,

    // ── I/O keywords ────────────────────────────────────────
    // yap=print, listenclosely=scanf/input
    YAP, LISTENCLOSELY,

    // ── Comparison & logical operators ──────────────────────
    // "fr" is the assignment operator (≈ "="),
    // "same"=&&, "or"=||, "nahfam"=!
    // "highkey"=>, "lowkey"=<, "notfr"=!=
    ASSIGN, EQUALEQUAL, NOTEQUAL, GREATER, LESS, GREATEREQUAL, LESSEQUAL,
    AND, OR, NOT,

    // ── Arithmetic operators ────────────────────────────────
    PLUS, MINUS, STAR, SLASH, MOD,

    // ── Punctuation / delimiters ────────────────────────────
    // These carry no semantic meaning on their own — they structure
    // the syntax. The AST will strip most of these away.
    LPAREN, RPAREN, LBRACE, RBRACE, LBRACKET, RBRACKET,
    LANGLE, RANGLE, SEMICOLON, COMMA, COLON, DOT, PIPE, AMPERSAND,

    // ── Advanced constructs ─────────────────────────────────
    // inject=import, outfit=struct, picks=enum
    INJECT, OUTFIT, PICKS,

    // ── Comment markers ─────────────────────────────────────
    SHORTYAP, LONGYAP,

    // ── Literals & identifiers ──────────────────────────────
    // ID = user-defined name (variable, function, etc.)
    // Literals = constant values written directly in source code
    ID, INT_LITERAL, FLOAT_LITERAL, STRING_LITERAL, CHAR_LITERAL,

    // ── Special tokens ──────────────────────────────────────
    // EOF = sentinel marking end-of-input (every token stream ends with this)
    // UNKNOWN = catch-all for unrecognized characters (lexer error recovery)
    EOF, UNKNOWN
}