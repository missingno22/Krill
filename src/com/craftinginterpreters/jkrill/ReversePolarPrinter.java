package com.craftinginterpreters.jkrill;

class ReversePolarPrinter implements Expr.Visitor<String> {

    /*
    This works very similar to our AstPrinter class however it writes the expressions in
    reverse polar notation. This is not very optimized however it works with no
    dead space or anything similar.
     */


    String print(Expr expr) {return expr.accept(this);}

    // Each string is visited and runs the convert command.
    @Override
    public String visitBinaryExpr(Expr.Binary expr) {
        return convert(expr.operator.lexeme, expr.left, expr.right);
    }

    @Override
    public String visitAssignExpr(Expr.Assign expr) {
        return "";
    }

    @Override
    public String visitGroupingExpr(Expr.Grouping expr) {
        return convert("", expr.expression);
    }

    @Override
    public String visitLiteralExpr(Expr.Literal expr) {
        if (expr.value == null) {
            return "nil";
        }
        return expr.value.toString();

    }

    // Dummy function as ternary operators do not fit within RPN
    @Override
    public String visitTernaryExpr(Expr.Ternary expr) {
        return null;
    }

    @Override
    public String visitVariableExpr(Expr.Variable expr) {
        return "";
    }

    @Override
    public String visitLogicalExpr(Expr.Logical expr) {
        return "";
    }

    @Override
    public String visitCallExpr(Expr.Call expr) {
        return "";
    }


    @Override
    public String visitUnaryExpr(Expr.Unary expr) {
        return convert(expr.operator.lexeme, expr.right);
    }

    // Takes in a name (operator) and a list of expressions to iterate through.
    public String convert(String name, Expr... exprs) {
        StringBuilder builder = new StringBuilder();

        // Iterates through each expression. Removes dead space opportunities by using if statements to detect empty
        // recursive calls.
        for (Expr expr : exprs) {

            if (!builder.isEmpty())
            {
                builder.append(" ");
            }
            builder.append(expr.accept(this));
        }
        if (!name.isEmpty()) {
            builder.append(" ");
        }
        builder.append(name);

        return builder.toString();
    }



    public static void main(String[] args) {
        Expr expression = new Expr.Binary(
                new Expr.Grouping(new Expr.Binary(new Expr.Literal(1),
                                  new Token(TokenType.PLUS, "+", null, 1),
                                  new Expr.Literal(2))),
                new Token(TokenType.STAR, "*", null, 1),
                new Expr.Grouping(new Expr.Binary(new Expr.Literal(4),
                                                  new Token(TokenType.MINUS, "-", null, 1),
                                                  new Expr.Literal(3)))
                );

        System.out.println(new ReversePolarPrinter().print(expression));
    }
}
