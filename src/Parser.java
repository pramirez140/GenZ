import java.util.List;

/**
 * Parser — Phase 2 of the compiler pipeline (Syntactic Analysis).
 *
 * CONCEPT: Recursive Descent Parsing
 *   This is a RECURSIVE DESCENT parser: every grammar rule becomes a method,
 *   and the method name IS the non-terminal symbol. To parse a rule, the method
 *   calls match() for expected terminals and calls other parse methods for
 *   non-terminals. The call stack mirrors the grammar derivation.
 *
 * CONCEPT: LL(1) Parsing
 *   "Left-to-right scan, Leftmost derivation, 1 token of lookahead."
 *   The parser looks at the CURRENT token (via check()) to decide which
 *   grammar rule to apply. This is why each parseX method starts with a
 *   switch or if-chain — it's checking the FIRST set of each alternative.
 *
 * Input:  List<Token> (from the Lexer)
 * Output: ParseTree (Concrete Syntax Tree preserving all tokens)
 */
public class Parser {

    private final List<Token> tokens;
    private int pos;               // Index into the token list
    private Token currentToken;    // The token under the "read head"

    public Parser(List<Token> tokens) {
        this.tokens       = tokens;
        this.pos          = 0;
        this.currentToken = tokens.get(0);
    }

    // ── Utilities ─────────────────────────────────────────

    // Consume the current token and move to the next one.
    // Returns the token that was consumed (useful for building tree nodes).
    private Token advance() {
        Token t = currentToken;
        if (pos < tokens.size() - 1) pos++;
        currentToken = tokens.get(pos);
        return t;
    }

    // Consume the current token IF it matches the expected type.
    // If it doesn't match → syntax error. This is the parser's core assertion:
    // "I KNOW the next token must be X; if it's not, the program is invalid."
    private Token match(TokenType expected) {
        if (currentToken.type == expected) {
            return advance();
        }
        throw new RuntimeException(
                "Syntax error at line " + currentToken.line +
                        ": expected " + expected +
                        " but found " + currentToken.type +
                        " (\"" + currentToken.value + "\")"
        );
    }

    // Peek at the current token's type WITHOUT consuming it.
    // This is the parser's 1-token lookahead for deciding which rule to apply.
    private boolean check(TokenType type) {
        return currentToken.type == type;
    }

    // FIRST set check for type specifiers.
    // These are the tokens that can BEGIN a type declaration.
    // CONCEPT: FIRST Set — the set of terminals that can appear as the first
    // token of a string derived from a non-terminal.
    private boolean isTypeSpecifier() {
        switch (currentToken.type) {
            case NUMBER: case REAL: case MUCHOTEXTO:
            case MAYBE:  case LETTER: case SIXSEVEN:
            case CONST:  case CATALOG:
                return true;
            default: return false;
        }
    }

    // ── Entry Point ─────────────────────────────────────────

    public ParseTree parse() {
        TreeNode root = parseProgram();
        return new ParseTree(root);
    }

    // ── PROGRAM ─────────────────────────────────────────────
    // Grammar: <program> ::= <declaration_list> EOF

    private TreeNode parseProgram() {
        TreeNode node = new TreeNode("program");
        node.addChild(parseDeclarationList());
        match(TokenType.EOF);   // Every valid program ends with EOF
        return node;
    }

    // Grammar: <declaration_list> ::= <declaration>+
    // Iterative form of: <declaration_list> ::= <declaration> | <declaration_list> <declaration>
    private TreeNode parseDeclarationList() {
        TreeNode node = new TreeNode("declaration_list");
        while (!check(TokenType.EOF)) {
            node.addChild(parseDeclaration());
        }
        return node;
    }

    // Dispatches to the correct declaration type based on the FIRST token.
    // This switch statement IS the FIRST set analysis:
    //   SIDEQUEST → function, MAINCHARACTER → main, OUTFIT → struct, etc.
    private TreeNode parseDeclaration() {
        TreeNode node = new TreeNode("declaration");
        switch (currentToken.type) {
            case SIDEQUEST:   node.addChild(parseFunctionDeclaration()); break;
            case MAINCHARACTER: node.addChild(parseMainFunction());      break;
            case OUTFIT:      node.addChild(parseStructDeclaration());   break;
            case PICKS:       node.addChild(parseEnumDeclaration());     break;
            case INJECT:      node.addChild(parseImportStatement());     break;
            case CONST:       node.addChild(parseConstantDeclaration()); break;
            default:
                if (isTypeSpecifier()) node.addChild(parseVariableDeclaration());
                else throw new RuntimeException(
                        "Syntax error at line " + currentToken.line +
                                ": unexpected token " + currentToken.type);
        }
        return node;
    }

    // ── DECLARATIONS ────────────────────────────────────────

    // Grammar: <variable_declaration> ::= <type> ASSIGN ID [ASSIGN <expr>] SEMICOLON
    // Example: number fr x fr 42;
    //          ^^^^^^ ^^ ^ ^^ ^^
    //          type   fr id fr value;
    // The "fr" keyword appears twice: once to introduce the name, once to assign.
    private TreeNode parseVariableDeclaration() {
        TreeNode node = new TreeNode("variable_declaration");
        node.addChild(parseTypeSpecifier());
        node.addChild(new TreeNode(match(TokenType.ASSIGN)));   // first "fr"
        node.addChild(new TreeNode(match(TokenType.ID)));       // variable name
        if (check(TokenType.ASSIGN)) {
            node.addChild(new TreeNode(match(TokenType.ASSIGN))); // second "fr" (initialization)
            node.addChild(parseExpression());
        }
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // Grammar: <constant_declaration> ::= CONST <type> ASSIGN ID ASSIGN <expr> SEMICOLON
    // Example: solid number fr PI fr 3;
    private TreeNode parseConstantDeclaration() {
        TreeNode node = new TreeNode("constant_declaration");
        node.addChild(new TreeNode(match(TokenType.CONST)));
        node.addChild(parseTypeSpecifier());
        node.addChild(new TreeNode(match(TokenType.ASSIGN)));
        node.addChild(new TreeNode(match(TokenType.ID)));
        node.addChild(new TreeNode(match(TokenType.ASSIGN)));
        node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // ── FUNCTIONS ───────────────────────────────────────────

    // Grammar: <function_declaration> ::= SIDEQUEST <type> ID LPAREN <params?> RPAREN <block>
    // Example: sidequest number add(|number||a|, |number||b|) { ... }
    private TreeNode parseFunctionDeclaration() {
        TreeNode node = new TreeNode("function_declaration");
        node.addChild(new TreeNode(match(TokenType.SIDEQUEST)));
        node.addChild(parseTypeSpecifier());
        node.addChild(new TreeNode(match(TokenType.ID)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(parseParamListOpt());
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(parseBlock());
        return node;
    }

    // Grammar: <main_function> ::= MAINCHARACTER LPAREN RPAREN <block>
    // Example: maincharacter () { ... }
    private TreeNode parseMainFunction() {
        TreeNode node = new TreeNode("main_function");
        node.addChild(new TreeNode(match(TokenType.MAINCHARACTER)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(parseBlock());
        return node;
    }

    // Grammar: <param_list_opt> ::= <param_list> | epsilon
    // Epsilon (empty) production: if we see ')' immediately, there are no params.
    private TreeNode parseParamListOpt() {
        TreeNode node = new TreeNode("param_list_opt");
        if (!check(TokenType.RPAREN)) {
            node.addChild(parseParamList());
        }
        return node;
    }

    private TreeNode parseParamList() {
        TreeNode node = new TreeNode("param_list");
        node.addChild(parseParam());
        while (check(TokenType.COMMA)) {
            node.addChild(new TreeNode(match(TokenType.COMMA)));
            node.addChild(parseParam());
        }
        return node;
    }

    // Grammar: <param> ::= PIPE <type> PIPE PIPE ID PIPE
    // Example: |number||a|  →  type=number, name=a
    // The pipes act as visual delimiters — a unique GenZ syntax choice.
    private TreeNode parseParam() {
        TreeNode node = new TreeNode("param");
        node.addChild(new TreeNode(match(TokenType.PIPE)));
        node.addChild(parseTypeSpecifier());
        node.addChild(new TreeNode(match(TokenType.PIPE)));
        node.addChild(new TreeNode(match(TokenType.PIPE)));
        node.addChild(new TreeNode(match(TokenType.ID)));
        node.addChild(new TreeNode(match(TokenType.PIPE)));
        return node;
    }

    // ── TYPES ───────────────────────────────────────────────

    // Parses type specifiers: plain types, "solid" (const) types, and "catalog<T>" (arrays).
    private TreeNode parseTypeSpecifier() {
        TreeNode node = new TreeNode("type_specifier");
        if (check(TokenType.CONST)) {
            node.addChild(new TreeNode(match(TokenType.CONST)));
            node.addChild(parseBaseType());
        } else if (check(TokenType.CATALOG)) {
            // catalog<number> → generic collection syntax
            node.addChild(new TreeNode(match(TokenType.CATALOG)));
            node.addChild(new TreeNode(match(TokenType.LANGLE)));
            node.addChild(parseBaseType());
            node.addChild(new TreeNode(match(TokenType.RANGLE)));
        } else {
            node.addChild(parseBaseType());
        }
        return node;
    }

    // The primitive types: number, real, muchotexto, maybe, letter, sixseven
    private TreeNode parseBaseType() {
        TreeNode node = new TreeNode("base_type");
        switch (currentToken.type) {
            case NUMBER: case REAL: case MUCHOTEXTO:
            case MAYBE:  case LETTER: case SIXSEVEN:
                node.addChild(new TreeNode(advance()));
                break;
            default:
                throw new RuntimeException(
                        "Syntax error at line " + currentToken.line +
                                ": expected base type but found " + currentToken.type);
        }
        return node;
    }

    // ── BLOCK & STATEMENTS ──────────────────────────────────

    // Grammar: <block> ::= LBRACE <statement>* RBRACE
    // A block is a sequence of statements enclosed in curly braces.
    private TreeNode parseBlock() {
        TreeNode node = new TreeNode("block");
        node.addChild(new TreeNode(match(TokenType.LBRACE)));
        while (!check(TokenType.RBRACE) && !check(TokenType.EOF)) {
            node.addChild(parseStatement());
        }
        node.addChild(new TreeNode(match(TokenType.RBRACE)));
        return node;
    }

    // Statement dispatcher — another FIRST set analysis.
    // Each case corresponds to one type of statement, identified by its first token.
    private TreeNode parseStatement() {
        TreeNode node = new TreeNode("statement");
        switch (currentToken.type) {
            case CONST:       node.addChild(parseConstantDeclaration()); break;
            case HEARMEOUT:   node.addChild(parseIfStatement());         break;
            case CONSIDER:    node.addChild(parseSwitchStatement());     break;
            case FAR:         node.addChild(parseForStatement());        break;
            case TAKEAS:      node.addChild(parseWhileStatement());      break;
            case POST_ONCE:   node.addChild(parseDoWhileStatement());    break;
            case MICDROP:     node.addChild(parseReturnStatement());     break;
            case RAGEQUIT:    node.addChild(parseBreakStatement());      break;
            case SAYLESS:     node.addChild(parseContinueStatement());   break;
            case YAP:         node.addChild(parsePrintStatement());      break;
            case LISTENCLOSELY: node.addChild(parseInputStatement());    break;
            case LBRACE:      node.addChild(parseBlock());               break;
            case ID:          node.addChild(parseAssignmentStatement()); break;
            default:
                if (isTypeSpecifier()) node.addChild(parseVariableDeclaration());
                else node.addChild(parseExpressionStatement());
        }
        return node;
    }

    // ── CONTROL FLOW ────────────────────────────────────────

    // Grammar: <if_stmt> ::= HEARMEOUT LPAREN <expr> RPAREN <block> [<else_clause>]
    // Example: hearmeout (x highkey 0) { ... } nvm { ... }
    private TreeNode parseIfStatement() {
        TreeNode node = new TreeNode("if_statement");
        node.addChild(new TreeNode(match(TokenType.HEARMEOUT)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(parseBlock());
        if (check(TokenType.NVM) || check(TokenType.PERHAPS)) {
            node.addChild(parseElseClause());
        }
        return node;
    }

    // Else clauses are RECURSIVE — an "perhaps" (else-if) can chain indefinitely.
    // "nvm" (else) is always the final branch and terminates the chain.
    private TreeNode parseElseClause() {
        TreeNode node = new TreeNode("else_clause");
        if (check(TokenType.NVM)) {
            // "nvm" = else (terminal case)
            node.addChild(new TreeNode(match(TokenType.NVM)));
            node.addChild(parseBlock());
        } else {
            // "perhaps" = else if (recursive case)
            node.addChild(new TreeNode(match(TokenType.PERHAPS)));
            node.addChild(new TreeNode(match(TokenType.LPAREN)));
            node.addChild(parseExpression());
            node.addChild(new TreeNode(match(TokenType.RPAREN)));
            node.addChild(parseBlock());
            if (check(TokenType.NVM) || check(TokenType.PERHAPS)) {
                node.addChild(parseElseClause());   // Recurse for chained else-ifs
            }
        }
        return node;
    }

    // Grammar: <switch_stmt> ::= CONSIDER LPAREN <expr> RPAREN LBRACE <case_clause>* RBRACE
    // Example: consider (day) { checkmeout 1: ... idc: ... }
    private TreeNode parseSwitchStatement() {
        TreeNode node = new TreeNode("switch_statement");
        node.addChild(new TreeNode(match(TokenType.CONSIDER)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(new TreeNode(match(TokenType.LBRACE)));
        while (check(TokenType.CHECKMEOUT) || check(TokenType.IDC)) {
            node.addChild(parseCaseClause());
        }
        node.addChild(new TreeNode(match(TokenType.RBRACE)));
        return node;
    }

    // "checkmeout <literal>:" = case, "idc:" = default
    private TreeNode parseCaseClause() {
        TreeNode node = new TreeNode("case_clause");
        if (check(TokenType.CHECKMEOUT)) {
            node.addChild(new TreeNode(match(TokenType.CHECKMEOUT)));
            node.addChild(parseLiteral());
        } else {
            node.addChild(new TreeNode(match(TokenType.IDC)));
        }
        node.addChild(new TreeNode(match(TokenType.COLON)));
        while (!check(TokenType.CHECKMEOUT) && !check(TokenType.IDC)
                && !check(TokenType.RBRACE) && !check(TokenType.EOF)) {
            node.addChild(parseStatement());
        }
        return node;
    }

    // ── LOOPS ───────────────────────────────────────────────

    // Grammar: <for_stmt> ::= FAR LPAREN <init> PIPE <expr> PIPE <update> RPAREN <block>
    // Example: far (number fr i fr 0 | i lowkey 10 | i++) { ... }
    // Note: uses PIPE '|' as separator instead of ';' like C does.
    private TreeNode parseForStatement() {
        TreeNode node = new TreeNode("for_statement");
        node.addChild(new TreeNode(match(TokenType.FAR)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(parseForInit());
        node.addChild(new TreeNode(match(TokenType.PIPE)));      // separator (not semicolon!)
        node.addChild(parseExpression());                         // condition
        node.addChild(new TreeNode(match(TokenType.PIPE)));      // separator
        node.addChild(parseForUpdate());
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(parseBlock());
        return node;
    }

    // For-loop initializer: can be a variable declaration or an assignment.
    private TreeNode parseForInit() {
        TreeNode node = new TreeNode("for_init");
        if (isTypeSpecifier()) {
            // Variable declaration: number fr i fr 0
            node.addChild(parseTypeSpecifier());
            node.addChild(new TreeNode(match(TokenType.ASSIGN)));
            node.addChild(new TreeNode(match(TokenType.ID)));
            node.addChild(new TreeNode(match(TokenType.ASSIGN)));
            node.addChild(parseExpression());
        } else if (check(TokenType.ID)) {
            // Assignment: i fr 0
            node.addChild(new TreeNode(match(TokenType.ID)));
            node.addChild(new TreeNode(match(TokenType.ASSIGN)));
            node.addChild(parseExpression());
        }
        return node;
    }

    private TreeNode parseForUpdate() {
        TreeNode node = new TreeNode("for_update");
        if (!check(TokenType.RPAREN)) {
            node.addChild(parseExpression());
        }
        return node;
    }

    // Grammar: <while_stmt> ::= TAKEAS LPAREN <expr> RPAREN <block>
    // Example: takeas (x highkey 0) { ... }
    private TreeNode parseWhileStatement() {
        TreeNode node = new TreeNode("while_statement");
        node.addChild(new TreeNode(match(TokenType.TAKEAS)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(parseBlock());
        return node;
    }

    // Grammar: <do_while> ::= POST_ONCE <block> KEEP_IT_GOING LPAREN <expr> RPAREN SEMICOLON
    // Example: post_once { ... } keep_it_going (x highkey 0);
    private TreeNode parseDoWhileStatement() {
        TreeNode node = new TreeNode("do_while_statement");
        node.addChild(new TreeNode(match(TokenType.POST_ONCE)));
        node.addChild(parseBlock());
        node.addChild(new TreeNode(match(TokenType.KEEP_IT_GOING)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // ── SIMPLE STATEMENTS ───────────────────────────────────

    // Example: x fr 42;
    private TreeNode parseAssignmentStatement() {
        TreeNode node = new TreeNode("assignment_statement");
        node.addChild(new TreeNode(match(TokenType.ID)));
        node.addChild(new TreeNode(match(TokenType.ASSIGN)));
        node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    private TreeNode parseExpressionStatement() {
        TreeNode node = new TreeNode("expression_statement");
        node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // Example: micdrop a + b;  (return with value) or micdrop;  (void return)
    private TreeNode parseReturnStatement() {
        TreeNode node = new TreeNode("return_statement");
        node.addChild(new TreeNode(match(TokenType.MICDROP)));
        if (!check(TokenType.SEMICOLON)) node.addChild(parseExpression());
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    private TreeNode parseBreakStatement() {
        TreeNode node = new TreeNode("break_statement");
        node.addChild(new TreeNode(match(TokenType.RAGEQUIT)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    private TreeNode parseContinueStatement() {
        TreeNode node = new TreeNode("continue_statement");
        node.addChild(new TreeNode(match(TokenType.SAYLESS)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // Grammar: <print_stmt> ::= YAP LPAREN (<string> [COMMA <arg_list>] | <expr>) RPAREN SEMICOLON
    // Example: yap("Hello %s", name);  or  yap(x + 1);
    private TreeNode parsePrintStatement() {
        TreeNode node = new TreeNode("print_statement");
        node.addChild(new TreeNode(match(TokenType.YAP)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        if (check(TokenType.STRING_LITERAL)) {
            Token strToken = advance();
            node.addChild(new TreeNode(strToken));
            if (check(TokenType.COMMA)) {
                node.addChild(new TreeNode(match(TokenType.COMMA)));
                node.addChild(parseArgumentList());
            }
        } else {
            node.addChild(parseExpression());
        }
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // Grammar: <input_stmt> ::= LISTENCLOSELY LPAREN ID RPAREN SEMICOLON
    // Example: listenclosely(x);  — reads input into variable x
    private TreeNode parseInputStatement() {
        TreeNode node = new TreeNode("input_statement");
        node.addChild(new TreeNode(match(TokenType.LISTENCLOSELY)));
        node.addChild(new TreeNode(match(TokenType.LPAREN)));
        node.addChild(new TreeNode(match(TokenType.ID)));
        node.addChild(new TreeNode(match(TokenType.RPAREN)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // ── EXPRESSIONS ─────────────────────────────────────────
    //
    // CONCEPT: Operator Precedence via Recursive Descent
    //   Each precedence level has its own method. Lower-precedence methods
    //   call higher-precedence methods, ensuring tighter operators bind first.
    //   The chain (lowest → highest):
    //     Assignment → LogicalOr → LogicalAnd → Equality → Relational
    //     → Additive → Multiplicative → Unary → Postfix → Primary
    //
    //   Example: 2 + 3 * 4
    //     parseAdditive calls parseMultiplicative for left operand → gets "2"
    //     sees '+', calls parseMultiplicative for right operand
    //     parseMultiplicative gets "3", sees '*', gets "4" → returns (3*4)
    //     parseAdditive returns (2 + (3*4)) — multiplication bound tighter!
    //
    // CONCEPT: Left-Associativity (while loop)
    //   "1 + 2 + 3" → ((1+2)+3). Achieved with a while loop that wraps
    //   the previous result as the left child of each new operator node.
    //
    // CONCEPT: Right-Associativity (recursion)
    //   "a fr b fr 42" → (a fr (b fr 42)). Achieved by recursively calling
    //   the SAME method for the right operand.

    private TreeNode parseExpression() {
        return parseAssignmentExpression();
    }

    // Assignment is RIGHT-ASSOCIATIVE: a fr b fr 42 → a fr (b fr 42)
    // Uses recursion (not a while loop) to achieve right-associativity.
    private TreeNode parseAssignmentExpression() {
        TreeNode left = parseLogicalOr();
        // Only allow assignment if left side is a simple identifier
        if (check(TokenType.ASSIGN) && left.label.equals("primary_expression")
                && left.children.size() == 1
                && left.children.get(0).token != null
                && left.children.get(0).token.type == TokenType.ID) {
            TreeNode node = new TreeNode("assignment_expression");
            node.addChild(left);
            node.addChild(new TreeNode(match(TokenType.ASSIGN)));
            node.addChild(parseAssignmentExpression());   // RECURSIVE → right-associative
            return node;
        }
        return left;
    }

    // "or" operator — LEFT-ASSOCIATIVE (while loop pattern)
    private TreeNode parseLogicalOr() {
        TreeNode left = parseLogicalAnd();
        while (check(TokenType.OR)) {
            TreeNode node = new TreeNode("logical_or_expression");
            node.addChild(left);
            node.addChild(new TreeNode(match(TokenType.OR)));
            node.addChild(parseLogicalAnd());
            left = node;   // Previous result becomes left child of new node
        }
        return left;
    }

    // "same" (&&) operator — LEFT-ASSOCIATIVE
    private TreeNode parseLogicalAnd() {
        TreeNode left = parseEquality();
        while (check(TokenType.AND)) {
            TreeNode node = new TreeNode("logical_and_expression");
            node.addChild(left);
            node.addChild(new TreeNode(match(TokenType.AND)));
            node.addChild(parseEquality());
            left = node;
        }
        return left;
    }

    // == and notfr (!=) — LEFT-ASSOCIATIVE
    private TreeNode parseEquality() {
        TreeNode left = parseRelational();
        while (check(TokenType.EQUALEQUAL) || check(TokenType.NOTEQUAL)) {
            TreeNode node = new TreeNode("equality_expression");
            node.addChild(left);
            node.addChild(new TreeNode(advance()));
            node.addChild(parseRelational());
            left = node;
        }
        return left;
    }

    // highkey (>), lowkey (<), >=, <= — LEFT-ASSOCIATIVE
    private TreeNode parseRelational() {
        TreeNode left = parseAdditive();
        while (check(TokenType.GREATER) || check(TokenType.LESS)
                || check(TokenType.GREATEREQUAL) || check(TokenType.LESSEQUAL)) {
            TreeNode node = new TreeNode("relational_expression");
            node.addChild(left);
            node.addChild(new TreeNode(advance()));
            node.addChild(parseAdditive());
            left = node;
        }
        return left;
    }

    // + and - — LEFT-ASSOCIATIVE
    // "1 + 2 + 3" builds as ((1+2)+3) thanks to the while loop.
    private TreeNode parseAdditive() {
        TreeNode left = parseMultiplicative();
        while (check(TokenType.PLUS) || check(TokenType.MINUS)) {
            TreeNode node = new TreeNode("additive_expression");
            node.addChild(left);
            node.addChild(new TreeNode(advance()));
            node.addChild(parseMultiplicative());
            left = node;
        }
        return left;
    }

    // * and / — LEFT-ASSOCIATIVE, higher precedence than + and -
    private TreeNode parseMultiplicative() {
        TreeNode left = parseUnary();
        while (check(TokenType.STAR) || check(TokenType.SLASH)) {
            TreeNode node = new TreeNode("multiplicative_expression");
            node.addChild(left);
            node.addChild(new TreeNode(advance()));
            node.addChild(parseUnary());
            left = node;
        }
        return left;
    }

    // Prefix unary operators: nahfam (!) and negation (-)
    // These are RIGHT-ASSOCIATIVE by nature (!!x = !(!x)), handled via recursion.
    private TreeNode parseUnary() {
        TreeNode node = new TreeNode("unary_expression");
        if (check(TokenType.NOT)) {
            node.addChild(new TreeNode(match(TokenType.NOT)));
            node.addChild(parseUnary());   // Recursive for chained unary: !!x
        } else if (check(TokenType.MINUS)) {
            node.addChild(new TreeNode(match(TokenType.MINUS)));
            node.addChild(parseUnary());   // Recursive for --x or -(expr)
        } else {
            node.addChild(parsePostfix());
        }
        return node;
    }

    // Postfix: function calls f(), array access a[i], increment x++, decrement x--
    // If the ID is followed by '(' → call; '[' → array; '++' → increment; else → plain ID.
    private TreeNode parsePostfix() {
        TreeNode node = new TreeNode("postfix_expression");
        if (check(TokenType.ID)) {
            Token id = advance();
            if (check(TokenType.LPAREN)) {
                // Function call: id(args)
                TreeNode call = new TreeNode("function_call");
                call.addChild(new TreeNode(id));
                call.addChild(new TreeNode(match(TokenType.LPAREN)));
                call.addChild(parseArgumentListOpt());
                call.addChild(new TreeNode(match(TokenType.RPAREN)));
                node.addChild(call);
            } else if (check(TokenType.LBRACKET)) {
                // Array access: id[index]
                TreeNode arr = new TreeNode("array_access");
                arr.addChild(new TreeNode(id));
                arr.addChild(new TreeNode(match(TokenType.LBRACKET)));
                arr.addChild(parseExpression());
                arr.addChild(new TreeNode(match(TokenType.RBRACKET)));
                node.addChild(arr);
            } else if (check(TokenType.PLUS) && tokens.get(pos).value.equals("++")) {
                // Post-increment: id++
                node.addChild(new TreeNode(id));
                node.addChild(new TreeNode(advance()));
            } else if (check(TokenType.MINUS) && tokens.get(pos).value.equals("--")) {
                // Post-decrement: id--
                node.addChild(new TreeNode(id));
                node.addChild(new TreeNode(advance()));
            } else {
                // Plain identifier — wrap in primary_expression for the
                // assignment expression check (it looks for this label).
                TreeNode primary = new TreeNode("primary_expression");
                primary.addChild(new TreeNode(id));
                node.addChild(primary);
            }
        } else {
            node.addChild(parsePrimary());
        }
        return node;
    }

    // Primary expressions: the atoms of the expression grammar.
    // Parenthesized expressions, identifiers, and literals.
    private TreeNode parsePrimary() {
        TreeNode node = new TreeNode("primary_expression");
        if (check(TokenType.LPAREN)) {
            // Parenthesized expression: (expr)
            // The parens enforce grouping but don't appear in the AST.
            node.addChild(new TreeNode(match(TokenType.LPAREN)));
            node.addChild(parseExpression());
            node.addChild(new TreeNode(match(TokenType.RPAREN)));
        } else if (check(TokenType.ID)) {
            node.addChild(new TreeNode(match(TokenType.ID)));
        } else {
            node.addChild(parseLiteral());
        }
        return node;
    }

    // Literal values: integers, floats, strings, chars, booleans.
    private TreeNode parseLiteral() {
        TreeNode node = new TreeNode("literal");
        switch (currentToken.type) {
            case INT_LITERAL: case FLOAT_LITERAL:
            case STRING_LITERAL: case CHAR_LITERAL:
            case TRUE: case FALSE:
                node.addChild(new TreeNode(advance()));
                break;
            default:
                throw new RuntimeException(
                        "Syntax error at line " + currentToken.line +
                                ": expected literal but found " + currentToken.type);
        }
        return node;
    }

    // ── FUNCTION CALL ARGS ──────────────────────────────────

    private TreeNode parseArgumentListOpt() {
        TreeNode node = new TreeNode("argument_list_opt");
        if (!check(TokenType.RPAREN)) {
            node.addChild(parseArgumentList());
        }
        return node;
    }

    private TreeNode parseArgumentList() {
        TreeNode node = new TreeNode("argument_list");
        node.addChild(parseExpression());
        while (check(TokenType.COMMA)) {
            node.addChild(new TreeNode(match(TokenType.COMMA)));
            node.addChild(parseExpression());
        }
        return node;
    }

    // ── STRUCTS / ENUMS / IMPORTS ───────────────────────────

    // Grammar: <struct> ::= OUTFIT ID LBRACE <var_decl>* RBRACE SEMICOLON
    // Example: outfit Point { number fr x; number fr y; };
    private TreeNode parseStructDeclaration() {
        TreeNode node = new TreeNode("struct_declaration");
        node.addChild(new TreeNode(match(TokenType.OUTFIT)));
        node.addChild(new TreeNode(match(TokenType.ID)));
        node.addChild(new TreeNode(match(TokenType.LBRACE)));
        while (!check(TokenType.RBRACE) && !check(TokenType.EOF)) {
            node.addChild(parseVariableDeclaration());
        }
        node.addChild(new TreeNode(match(TokenType.RBRACE)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // Grammar: <enum> ::= PICKS ID LBRACE ID (COMMA ID)* RBRACE SEMICOLON
    // Example: picks Color { RED, GREEN, BLUE };
    private TreeNode parseEnumDeclaration() {
        TreeNode node = new TreeNode("enum_declaration");
        node.addChild(new TreeNode(match(TokenType.PICKS)));
        node.addChild(new TreeNode(match(TokenType.ID)));
        node.addChild(new TreeNode(match(TokenType.LBRACE)));
        node.addChild(new TreeNode(match(TokenType.ID)));
        while (check(TokenType.COMMA)) {
            node.addChild(new TreeNode(match(TokenType.COMMA)));
            node.addChild(new TreeNode(match(TokenType.ID)));
        }
        node.addChild(new TreeNode(match(TokenType.RBRACE)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }

    // Grammar: <import> ::= INJECT STRING_LITERAL SEMICOLON
    // Example: inject "math.genz";
    private TreeNode parseImportStatement() {
        TreeNode node = new TreeNode("import_statement");
        node.addChild(new TreeNode(match(TokenType.INJECT)));
        node.addChild(new TreeNode(match(TokenType.STRING_LITERAL)));
        node.addChild(new TreeNode(match(TokenType.SEMICOLON)));
        return node;
    }
}
