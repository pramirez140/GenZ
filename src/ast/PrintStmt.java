package ast;

import java.util.List;

/**
 * PrintStmt — output statement (yap).
 *
 * GenZ:   yap("Hello %s", name);   (format string + args)
 *         yap(x + 1);              (single expression)
 * C:      printf("Hello %s", name);
 *
 * If formatString is non-null, it's a printf-style call with optional args.
 * If formatString is null, 'args' contains a single expression to print.
 */
public class PrintStmt extends Stmt {
    public final String formatString;   // The format string literal (nullable)
    public final List<Expr> args;       // Arguments to print

    public PrintStmt(String formatString, List<Expr> args, int line) {
        super(line);
        this.formatString = formatString;
        this.args         = args;
    }

    @Override
    public String nodeName() { return "PrintStmt"; }
}
