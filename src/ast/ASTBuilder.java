
import java.util.ArrayList;
import java.util.List;

/**
 * ASTBuilder — transforms a Concrete Syntax Tree (CST) into an Abstract Syntax Tree (AST).
 *
 * CONCEPT: Tree-to-Tree Transformation
 *   This is a classic compiler pattern: walk the CST recursively, and for each
 *   node type, extract only the semantically meaningful parts. Punctuation
 *   (semicolons, braces, commas, pipes) and wrapper nodes are discarded.
 *
 * CONCEPT: CST Wrapper Unwrapping
 *   The parser creates many wrapper nodes like "declaration" → "variable_declaration"
 *   or "statement" → "if_statement". The builder follows these chains by dispatching
 *   on the node's label string.
 *
 * CONCEPT: Expression Passthrough
 *   A simple literal like "42" passes through every expression precedence level
 *   in the CST (logical_or → logical_and → ... → primary → literal). When a
 *   precedence-level node has exactly one child, the builder just recurses into
 *   it without creating a new AST node.
 *
 * Input:  ParseTree (the CST from the Parser)
 * Output: ASTProgram (the cleaned-up AST)
 */
public class ASTBuilder {

    // ── Entry Point ─────────────────────────────────────────

    public ASTProgram build(ParseTree cst) {
        return visitProgram(cst.getRoot());
    }

    // ── Program & Declarations ──────────────────────────────

    // CST: <program> → <declaration_list>
    private ASTProgram visitProgram(TreeNode node) {
        TreeNode declList = findChild(node, "declaration_list");
        List<Decl> decls = new ArrayList<>();
        for (TreeNode child : declList.children) {
            decls.add(visitDeclaration(child));
        }
        return new ASTProgram(decls, lineOf(node));
    }

    // CST: <declaration> wraps one of: function_declaration, main_function, etc.
    // We unwrap and dispatch to the specific visitor.
    private Decl visitDeclaration(TreeNode node) {
        TreeNode inner = node.children.get(0);  // The wrapped declaration
        switch (inner.label) {
            case "function_declaration":   return visitFunctionDeclaration(inner);
            case "main_function":          return visitMainFunction(inner);
            case "variable_declaration":   return visitVariableDeclaration(inner);
            case "constant_declaration":   return visitConstantDeclaration(inner);
            case "struct_declaration":     return visitStructDeclaration(inner);
            case "enum_declaration":       return visitEnumDeclaration(inner);
            case "import_statement":       return visitImportStatement(inner);
            default:
                throw new RuntimeException("Unknown declaration type: " + inner.label);
        }
    }

    // CST: <variable_declaration> → [type_specifier, ASSIGN, ID, (ASSIGN, expr)?, SEMICOLON]
    //                                 ^type          ^fr     ^name ^fr     ^value  ^;
    private VarDecl visitVariableDeclaration(TreeNode node) {
        TypeSpec type = visitTypeSpecifier(findChild(node, "type_specifier"));
        String name = findTokenValue(node, "ID");
        Expr init = null;
        // Check if there's an initializer: the pattern has two ASSIGN tokens
        // If there are 6 children → has initializer; 4 children → no initializer
        int assignCount = 0;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("ASSIGN")) assignCount++;
        }
        if (assignCount >= 2) {
            // Find the expression (it's the child after the second ASSIGN)
            boolean pastSecondAssign = false;
            int seen = 0;
            for (TreeNode child : node.children) {
                if (child.token != null && child.label.equals("ASSIGN")) {
                    seen++;
                    if (seen == 2) pastSecondAssign = true;
                } else if (pastSecondAssign && child.token == null) {
                    init = visitExpression(child);
                    break;
                }
            }
        }
        return new VarDecl(type, name, init, lineOf(node));
    }

    // CST: <constant_declaration> → [CONST, type_specifier, ASSIGN, ID, ASSIGN, expr, SEMICOLON]
    private ConstDecl visitConstantDeclaration(TreeNode node) {
        TypeSpec type = visitTypeSpecifier(findChild(node, "type_specifier"));
        String name = findTokenValue(node, "ID");
        // The expression is the non-terminal child after the second ASSIGN
        Expr init = null;
        int seen = 0;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("ASSIGN")) seen++;
            else if (seen >= 2 && child.token == null) {
                init = visitExpression(child);
                break;
            }
        }
        return new ConstDecl(type, name, init, lineOf(node));
    }

    // CST: <function_declaration> → [SIDEQUEST, type_specifier, ID, LPAREN, param_list_opt, RPAREN, block]
    private FuncDecl visitFunctionDeclaration(TreeNode node) {
        TypeSpec returnType = visitTypeSpecifier(findChild(node, "type_specifier"));
        String name = findTokenValue(node, "ID");
        List<Param> params = visitParamListOpt(findChild(node, "param_list_opt"));
        BlockStmt body = visitBlock(findChild(node, "block"));
        return new FuncDecl(returnType, name, params, body, lineOf(node));
    }

    // CST: <main_function> → [MAINCHARACTER, LPAREN, RPAREN, block]
    private MainDecl visitMainFunction(TreeNode node) {
        BlockStmt body = visitBlock(findChild(node, "block"));
        return new MainDecl(body, lineOf(node));
    }

    // CST: <struct_declaration> → [OUTFIT, ID, LBRACE, var_decl*, RBRACE, SEMICOLON]
    private StructDecl visitStructDeclaration(TreeNode node) {
        String name = findTokenValue(node, "ID");
        List<VarDecl> fields = new ArrayList<>();
        for (TreeNode child : node.children) {
            if (child.label.equals("variable_declaration")) {
                fields.add(visitVariableDeclaration(child));
            }
        }
        return new StructDecl(name, fields, lineOf(node));
    }

    // CST: <enum_declaration> → [PICKS, ID, LBRACE, ID, (COMMA, ID)*, RBRACE, SEMICOLON]
    private EnumDecl visitEnumDeclaration(TreeNode node) {
        String name = null;
        List<String> values = new ArrayList<>();
        boolean pastBrace = false;
        for (TreeNode child : node.children) {
            if (child.token != null) {
                if (child.label.equals("PICKS")) continue;
                if (child.label.equals("LBRACE")) { pastBrace = true; continue; }
                if (child.label.equals("RBRACE") || child.label.equals("SEMICOLON")) continue;
                if (child.label.equals("COMMA")) continue;
                if (child.label.equals("ID") && !pastBrace) {
                    name = child.token.value;
                } else if (child.label.equals("ID") && pastBrace) {
                    values.add(child.token.value);
                }
            }
        }
        return new EnumDecl(name, values, lineOf(node));
    }

    // CST: <import_statement> → [INJECT, STRING_LITERAL, SEMICOLON]
    private ImportDecl visitImportStatement(TreeNode node) {
        String path = findTokenValue(node, "STRING_LITERAL");
        return new ImportDecl(path, lineOf(node));
    }

    // ── Parameters ──────────────────────────────────────────

    // CST: <param_list_opt> → [param_list] | epsilon
    private List<Param> visitParamListOpt(TreeNode node) {
        List<Param> params = new ArrayList<>();
        if (node.children.isEmpty()) return params;
        TreeNode paramList = findChild(node, "param_list");
        if (paramList == null) return params;
        for (TreeNode child : paramList.children) {
            if (child.label.equals("param")) {
                params.add(visitParam(child));
            }
        }
        return params;
    }

    // CST: <param> → [PIPE, type_specifier, PIPE, PIPE, ID, PIPE]
    // Extracts only the type and name, discarding all four pipe delimiters.
    private Param visitParam(TreeNode node) {
        TypeSpec type = visitTypeSpecifier(findChild(node, "type_specifier"));
        String name = findTokenValue(node, "ID");
        return new Param(type, name);
    }

    // ── Types ───────────────────────────────────────────────

    // CST: <type_specifier> → [CONST? base_type] | [CATALOG, <, base_type, >] | [base_type]
    private TypeSpec visitTypeSpecifier(TreeNode node) {
        boolean isConst = false;
        boolean isArray = false;
        TypeSpec.BaseType base = null;

        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("CONST")) {
                isConst = true;
            } else if (child.token != null && child.label.equals("CATALOG")) {
                isArray = true;
            } else if (child.label.equals("base_type")) {
                base = visitBaseType(child);
            }
            // Skip LANGLE and RANGLE (angle brackets for catalog<T>)
        }
        return new TypeSpec(base, isArray, isConst);
    }

    // CST: <base_type> → [NUMBER | REAL | MUCHOTEXTO | MAYBE | LETTER | SIXSEVEN]
    private TypeSpec.BaseType visitBaseType(TreeNode node) {
        TreeNode typeToken = node.children.get(0);
        switch (typeToken.label) {
            case "NUMBER":     return TypeSpec.BaseType.NUMBER;
            case "REAL":       return TypeSpec.BaseType.REAL;
            case "MUCHOTEXTO": return TypeSpec.BaseType.MUCHOTEXTO;
            case "MAYBE":      return TypeSpec.BaseType.MAYBE;
            case "LETTER":     return TypeSpec.BaseType.LETTER;
            case "SIXSEVEN":   return TypeSpec.BaseType.SIXSEVEN;
            default:
                throw new RuntimeException("Unknown base type: " + typeToken.label);
        }
    }

    // ── Blocks & Statements ─────────────────────────────────

    // CST: <block> → [LBRACE, statement*, RBRACE]
    // Strips braces, collects statements.
    private BlockStmt visitBlock(TreeNode node) {
        List<Stmt> stmts = new ArrayList<>();
        for (TreeNode child : node.children) {
            if (child.label.equals("statement")) {
                stmts.add(visitStatement(child));
            }
        }
        return new BlockStmt(stmts, lineOf(node));
    }

    // CST: <statement> wraps one specific statement type.
    // Dispatch based on the inner node's label.
    private Stmt visitStatement(TreeNode node) {
        TreeNode inner = node.children.get(0);
        switch (inner.label) {
            case "variable_declaration":   return visitVariableDeclaration(inner);
            case "constant_declaration":   return visitConstantDeclaration(inner);
            case "if_statement":           return visitIfStatement(inner);
            case "switch_statement":       return visitSwitchStatement(inner);
            case "for_statement":          return visitForStatement(inner);
            case "while_statement":        return visitWhileStatement(inner);
            case "do_while_statement":     return visitDoWhileStatement(inner);
            case "return_statement":       return visitReturnStatement(inner);
            case "break_statement":        return new BreakStmt(lineOf(inner));
            case "continue_statement":     return new ContinueStmt(lineOf(inner));
            case "print_statement":        return visitPrintStatement(inner);
            case "input_statement":        return visitInputStatement(inner);
            case "assignment_statement":   return visitAssignmentStatement(inner);
            case "expression_statement":   return visitExpressionStatement(inner);
            case "block":                  return visitBlock(inner);
            default:
                throw new RuntimeException("Unknown statement type: " + inner.label);
        }
    }

    // ── Control Flow ────────────────────────────────────────

    // CST: <if_statement> → [HEARMEOUT, LPAREN, expr, RPAREN, block, else_clause?]
    private IfStmt visitIfStatement(TreeNode node) {
        Expr condition = null;
        BlockStmt thenBlock = null;
        IfStmt elseIfBranch = null;
        BlockStmt elseBlock = null;

        // Find the condition expression (first non-terminal that isn't a block)
        for (TreeNode child : node.children) {
            if (child.token == null && !child.label.equals("block") && !child.label.equals("else_clause")) {
                condition = visitExpression(child);
                break;
            }
        }
        thenBlock = visitBlock(findChild(node, "block"));

        // Handle else clause if present
        TreeNode elseClause = findChild(node, "else_clause");
        if (elseClause != null) {
            Object[] result = visitElseClause(elseClause);
            elseIfBranch = (IfStmt) result[0];
            elseBlock = (BlockStmt) result[1];
        }

        return new IfStmt(condition, thenBlock, elseIfBranch, elseBlock, lineOf(node));
    }

    // Returns [IfStmt or null, BlockStmt or null]
    // "nvm" → [null, block]
    // "perhaps" → [IfStmt, null]
    private Object[] visitElseClause(TreeNode node) {
        TreeNode first = node.children.get(0);
        if (first.token != null && first.label.equals("NVM")) {
            // Simple else: nvm { ... }
            BlockStmt block = visitBlock(findChild(node, "block"));
            return new Object[]{null, block};
        } else {
            // Else-if: perhaps (expr) { ... } [else_clause?]
            Expr condition = null;
            BlockStmt thenBlock = null;
            IfStmt nestedElseIf = null;
            BlockStmt nestedElse = null;

            for (TreeNode child : node.children) {
                if (child.token == null && !child.label.equals("block") && !child.label.equals("else_clause")) {
                    condition = visitExpression(child);
                } else if (child.label.equals("block") && thenBlock == null) {
                    thenBlock = visitBlock(child);
                } else if (child.label.equals("else_clause")) {
                    Object[] nested = visitElseClause(child);
                    nestedElseIf = (IfStmt) nested[0];
                    nestedElse = (BlockStmt) nested[1];
                }
            }
            IfStmt elseIf = new IfStmt(condition, thenBlock, nestedElseIf, nestedElse, lineOf(node));
            return new Object[]{elseIf, null};
        }
    }

    // CST: <switch_statement> → [CONSIDER, LPAREN, expr, RPAREN, LBRACE, case_clause*, RBRACE]
    private SwitchStmt visitSwitchStatement(TreeNode node) {
        Expr subject = null;
        List<SwitchStmt.CaseClause> cases = new ArrayList<>();

        for (TreeNode child : node.children) {
            if (child.token == null && child.label.equals("case_clause")) {
                cases.add(visitCaseClause(child));
            } else if (child.token == null && !child.label.equals("case_clause")) {
                if (subject == null) subject = visitExpression(child);
            }
        }
        return new SwitchStmt(subject, cases, lineOf(node));
    }

    // CST: <case_clause> → [CHECKMEOUT, literal, COLON, stmt*] or [IDC, COLON, stmt*]
    private SwitchStmt.CaseClause visitCaseClause(TreeNode node) {
        Expr matchValue = null;
        List<Stmt> body = new ArrayList<>();

        boolean pastColon = false;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("COLON")) {
                pastColon = true;
            } else if (!pastColon && child.label.equals("literal")) {
                matchValue = visitLiteral(child);
            } else if (pastColon && child.label.equals("statement")) {
                body.add(visitStatement(child));
            }
        }
        return new SwitchStmt.CaseClause(matchValue, body);
    }

    // ── Loops ───────────────────────────────────────────────

    // CST: <for_statement> → [FAR, LPAREN, for_init, PIPE, expr, PIPE, for_update, RPAREN, block]
    private ForStmt visitForStatement(TreeNode node) {
        Stmt init = null;
        Expr condition = null;
        Expr update = null;
        BlockStmt body = null;

        TreeNode forInit = findChild(node, "for_init");
        TreeNode forUpdate = findChild(node, "for_update");

        if (forInit != null && !forInit.children.isEmpty()) {
            init = visitForInit(forInit);
        }

        // The condition is the expression between the two PIPEs.
        // Find it: it's a non-terminal that isn't for_init, for_update, or block
        int pipeCount = 0;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("PIPE")) {
                pipeCount++;
            } else if (pipeCount == 1 && child.token == null
                    && !child.label.equals("for_init") && !child.label.equals("for_update")
                    && !child.label.equals("block")) {
                condition = visitExpression(child);
            }
        }

        if (forUpdate != null && !forUpdate.children.isEmpty()) {
            update = visitExpression(forUpdate.children.get(0));
        }

        body = visitBlock(findChild(node, "block"));
        return new ForStmt(init, condition, update, body, lineOf(node));
    }

    // CST: <for_init> → [type_specifier, ASSIGN, ID, ASSIGN, expr] or [ID, ASSIGN, expr]
    private Stmt visitForInit(TreeNode node) {
        TreeNode typeSpec = findChild(node, "type_specifier");
        if (typeSpec != null) {
            // Variable declaration style init
            return visitVariableDeclarationFromForInit(node);
        } else {
            // Assignment style init: ID fr expr
            String name = findTokenValue(node, "ID");
            Expr value = null;
            boolean pastAssign = false;
            for (TreeNode child : node.children) {
                if (child.token != null && child.label.equals("ASSIGN")) pastAssign = true;
                else if (pastAssign && child.token == null) {
                    value = visitExpression(child);
                    break;
                }
            }
            return new ExprStmt(new AssignExpr(name, value, lineOf(node)), lineOf(node));
        }
    }

    // Builds a VarDecl from a for-init that declares a variable
    private VarDecl visitVariableDeclarationFromForInit(TreeNode node) {
        TypeSpec type = visitTypeSpecifier(findChild(node, "type_specifier"));
        String name = findTokenValue(node, "ID");
        Expr init = null;
        int assignCount = 0;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("ASSIGN")) assignCount++;
            else if (assignCount >= 2 && child.token == null) {
                init = visitExpression(child);
                break;
            }
        }
        return new VarDecl(type, name, init, lineOf(node));
    }

    // CST: <while_statement> → [TAKEAS, LPAREN, expr, RPAREN, block]
    private WhileStmt visitWhileStatement(TreeNode node) {
        Expr condition = findFirstExpression(node);
        BlockStmt body = visitBlock(findChild(node, "block"));
        return new WhileStmt(condition, body, lineOf(node));
    }

    // CST: <do_while_statement> → [POST_ONCE, block, KEEP_IT_GOING, LPAREN, expr, RPAREN, SEMICOLON]
    private DoWhileStmt visitDoWhileStatement(TreeNode node) {
        BlockStmt body = visitBlock(findChild(node, "block"));
        // The condition expression comes after KEEP_IT_GOING
        Expr condition = null;
        boolean pastKeep = false;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("KEEP_IT_GOING")) pastKeep = true;
            else if (pastKeep && child.token == null) {
                condition = visitExpression(child);
                break;
            }
        }
        return new DoWhileStmt(body, condition, lineOf(node));
    }

    // ── Simple Statements ───────────────────────────────────

    // CST: <assignment_statement> → [ID, ASSIGN, expr, SEMICOLON]
    private ExprStmt visitAssignmentStatement(TreeNode node) {
        String name = findTokenValue(node, "ID");
        Expr value = null;
        boolean pastAssign = false;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("ASSIGN")) pastAssign = true;
            else if (pastAssign && child.token == null) {
                value = visitExpression(child);
                break;
            }
        }
        return new ExprStmt(new AssignExpr(name, value, lineOf(node)), lineOf(node));
    }

    // CST: <expression_statement> → [expr, SEMICOLON]
    private ExprStmt visitExpressionStatement(TreeNode node) {
        Expr expr = findFirstExpression(node);
        return new ExprStmt(expr, lineOf(node));
    }

    // CST: <return_statement> → [MICDROP, expr?, SEMICOLON]
    private ReturnStmt visitReturnStatement(TreeNode node) {
        Expr value = null;
        for (TreeNode child : node.children) {
            if (child.token == null) {
                value = visitExpression(child);
                break;
            }
        }
        return new ReturnStmt(value, lineOf(node));
    }

    // CST: <print_statement> → [YAP, LPAREN, (STRING_LITERAL [COMMA arg_list] | expr), RPAREN, SEMICOLON]
    private PrintStmt visitPrintStatement(TreeNode node) {
        String formatString = null;
        List<Expr> args = new ArrayList<>();

        boolean inArgs = false;
        for (TreeNode child : node.children) {
            if (child.token != null && child.label.equals("STRING_LITERAL")) {
                formatString = child.token.value;
            } else if (child.token != null && child.label.equals("COMMA")) {
                inArgs = true;
            } else if (child.label.equals("argument_list")) {
                // Parse argument list
                for (TreeNode argChild : child.children) {
                    if (argChild.token == null) {
                        args.add(visitExpression(argChild));
                    }
                }
            } else if (child.token == null && formatString == null
                    && !child.label.equals("argument_list")) {
                // Single expression mode (no format string)
                args.add(visitExpression(child));
            }
        }
        return new PrintStmt(formatString, args, lineOf(node));
    }

    // CST: <input_statement> → [LISTENCLOSELY, LPAREN, ID, RPAREN, SEMICOLON]
    private InputStmt visitInputStatement(TreeNode node) {
        String targetVar = findTokenValue(node, "ID");
        return new InputStmt(targetVar, lineOf(node));
    }

    // ── Expressions ─────────────────────────────────────────
    //
    // CONCEPT: Expression Passthrough
    //   In the CST, a simple "42" passes through every precedence level:
    //   logical_or → logical_and → equality → relational → additive
    //   → multiplicative → unary → postfix → primary → literal
    //
    //   At each level, if the node has a single child, we just recurse
    //   into it. Only when a node has 3 children (left, op, right) do
    //   we create a BinaryExpr.

    private Expr visitExpression(TreeNode node) {
        // Dispatch based on the CST node label
        switch (node.label) {
            // Binary expression levels — all follow the same pattern
            case "logical_or_expression":
            case "logical_and_expression":
            case "equality_expression":
            case "relational_expression":
            case "additive_expression":
            case "multiplicative_expression":
                return visitBinaryExpression(node);

            case "assignment_expression":
                return visitAssignmentExpression(node);

            case "unary_expression":
                return visitUnaryExpression(node);

            case "postfix_expression":
                return visitPostfixExpression(node);

            case "primary_expression":
                return visitPrimaryExpression(node);

            case "literal":
                return visitLiteral(node);

            default:
                // For wrapper/passthrough nodes, recurse into the single child
                if (node.children.size() == 1) {
                    return visitExpression(node.children.get(0));
                }
                throw new RuntimeException("Unknown expression node: " + node.label
                    + " with " + node.children.size() + " children");
        }
    }

    // CST: [left, OPERATOR, right] → BinaryExpr
    // If only one child → passthrough (no binary operation at this level)
    private Expr visitBinaryExpression(TreeNode node) {
        if (node.children.size() == 1) {
            return visitExpression(node.children.get(0));
        }
        // 3 children: left, operator, right
        Expr left = visitExpression(node.children.get(0));
        String op = node.children.get(1).token.value;  // "+", "-", "same", "or", etc.
        Expr right = visitExpression(node.children.get(2));
        return new BinaryExpr(left, op, right, lineOf(node));
    }

    // CST: <assignment_expression> → [primary_expression, ASSIGN, assignment_expression]
    // Or passthrough if only 1 child.
    private Expr visitAssignmentExpression(TreeNode node) {
        if (node.children.size() == 1) {
            return visitExpression(node.children.get(0));
        }
        // 3 children: target (primary_expression), ASSIGN, value
        TreeNode targetNode = node.children.get(0);
        String name = targetNode.children.get(0).token.value;  // The ID
        Expr value = visitExpression(node.children.get(2));
        return new AssignExpr(name, value, lineOf(node));
    }

    // CST: <unary_expression> → [NOT/MINUS, unary_expression] or [postfix_expression]
    private Expr visitUnaryExpression(TreeNode node) {
        if (node.children.size() == 1) {
            return visitExpression(node.children.get(0));
        }
        // 2 children: operator, operand
        String op = node.children.get(0).token.value;  // "nahfam" or "-"
        Expr operand = visitExpression(node.children.get(1));
        return new UnaryExpr(op, operand, lineOf(node));
    }

    // CST: <postfix_expression> → function_call | array_access | [ID, ++/--] | primary_expression
    private Expr visitPostfixExpression(TreeNode node) {
        TreeNode first = node.children.get(0);

        if (first.label.equals("function_call")) {
            return visitFunctionCall(first);
        }
        if (first.label.equals("array_access")) {
            return visitArrayAccess(first);
        }
        if (first.label.equals("primary_expression")) {
            return visitPrimaryExpression(first);
        }

        // Post-increment/decrement: [ID, ++/--]
        if (node.children.size() == 2 && first.token != null) {
            String varName = first.token.value;
            String op = node.children.get(1).token.value;  // "++" or "--"
            return new PostfixExpr(varName, op, lineOf(node));
        }

        // Fallback: single token passthrough
        if (first.token != null) {
            return new IdentifierExpr(first.token.value, first.token.line);
        }
        return visitExpression(first);
    }

    // CST: <function_call> → [ID, LPAREN, argument_list_opt, RPAREN]
    private CallExpr visitFunctionCall(TreeNode node) {
        String funcName = node.children.get(0).token.value;
        List<Expr> args = new ArrayList<>();
        TreeNode argListOpt = findChild(node, "argument_list_opt");
        if (argListOpt != null) {
            TreeNode argList = findChild(argListOpt, "argument_list");
            if (argList != null) {
                for (TreeNode child : argList.children) {
                    if (child.token == null) {
                        args.add(visitExpression(child));
                    }
                    // Skip COMMA tokens
                }
            }
        }
        return new CallExpr(funcName, args, lineOf(node));
    }

    // CST: <array_access> → [ID, LBRACKET, expr, RBRACKET]
    private ArrayAccessExpr visitArrayAccess(TreeNode node) {
        String arrayName = node.children.get(0).token.value;
        Expr index = null;
        for (TreeNode child : node.children) {
            if (child.token == null) {
                index = visitExpression(child);
                break;
            }
        }
        return new ArrayAccessExpr(arrayName, index, lineOf(node));
    }

    // CST: <primary_expression> → [LPAREN, expr, RPAREN] | [ID] | [literal]
    private Expr visitPrimaryExpression(TreeNode node) {
        if (node.children.size() == 1) {
            TreeNode child = node.children.get(0);
            if (child.token != null && child.label.equals("ID")) {
                return new IdentifierExpr(child.token.value, child.token.line);
            }
            return visitExpression(child);
        }
        // Parenthesized expression: (expr) — skip parens, return inner expression
        if (node.children.size() == 3) {
            return visitExpression(node.children.get(1));
        }
        throw new RuntimeException("Unexpected primary_expression structure");
    }

    // CST: <literal> → [INT_LITERAL | FLOAT_LITERAL | STRING_LITERAL | CHAR_LITERAL | TRUE | FALSE]
    private LiteralExpr visitLiteral(TreeNode node) {
        TreeNode valNode = node.children.get(0);
        String rawValue = valNode.token.value;

        switch (valNode.label) {
            case "INT_LITERAL":
                return new LiteralExpr(Integer.parseInt(rawValue), "INT", valNode.token.line);
            case "FLOAT_LITERAL":
                return new LiteralExpr(Double.parseDouble(rawValue), "FLOAT", valNode.token.line);
            case "STRING_LITERAL":
                return new LiteralExpr(rawValue, "STRING", valNode.token.line);
            case "CHAR_LITERAL":
                return new LiteralExpr(rawValue.charAt(0), "CHAR", valNode.token.line);
            case "TRUE":
                return new LiteralExpr(true, "BOOL", valNode.token.line);
            case "FALSE":
                return new LiteralExpr(false, "BOOL", valNode.token.line);
            default:
                throw new RuntimeException("Unknown literal type: " + valNode.label);
        }
    }

    // ── Helper Methods ──────────────────────────────────────

    // Find the first child with a given label (non-terminal name).
    private TreeNode findChild(TreeNode parent, String label) {
        for (TreeNode child : parent.children) {
            if (child.label.equals(label)) return child;
        }
        return null;
    }

    // Find the value of the first token with a given label (terminal type name).
    private String findTokenValue(TreeNode parent, String tokenLabel) {
        for (TreeNode child : parent.children) {
            if (child.token != null && child.label.equals(tokenLabel)) {
                return child.token.value;
            }
        }
        return null;
    }

    // Find and visit the first non-terminal expression child.
    private Expr findFirstExpression(TreeNode parent) {
        for (TreeNode child : parent.children) {
            if (child.token == null) {
                return visitExpression(child);
            }
        }
        return null;
    }

    // Extract the line number from the first terminal token in the subtree.
    private int lineOf(TreeNode node) {
        if (node.token != null) return node.token.line;
        for (TreeNode child : node.children) {
            int line = lineOf(child);
            if (line > 0) return line;
        }
        return 0;
    }
}
