package com.craftinginterpreters.jkrill;

class AstPrinter implements Expr.Visitor<String> {

    // Calls the accept clause to the expression class which returns us an expression
    String print(Expr expr) {
        return expr.accept(this);
    }

    // Simply uses parenthesize to send the left, right and operator of a binary expression (1 + 2)
    @Override
    public String visitBinaryExpr(Expr.Binary expr) {
        return parenthesize(expr.operator.lexeme, expr.left, expr.right);
    }

    @Override
    public String visitAssignExpr(Expr.Assign expr) {
        return "";
    }

    // Attaches the string group to any grouped expression to represent it
    @Override
    public String visitGroupingExpr(Expr.Grouping expr) {
        return parenthesize("group", expr.expression);
    }

    // If Null then it sends nil to in accordance with our language
    // If anything else it turns it into a string
    @Override
    public String visitLiteralExpr(Expr.Literal expr) {
        if (expr.value == null) return "nil";
        return expr.value.toString();
    }

    // Sends the right expression and the operator to be represented
    @Override
    public String visitUnaryExpr(Expr.Unary expr) {
        return parenthesize(expr.operator.lexeme, expr.right);
    }

    public String visitTernaryExpr(Expr.Ternary expr) {
        return parenthesize(expr.operator.lexeme, expr.first, expr.second, expr.third);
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

    private String parenthesize(String name, Expr... exprs) {
        StringBuilder builder = new StringBuilder();

        // appends a beginning parenthesis along with the first "name" which is an operator
        builder.append("(").append(name);

        // Recursively iterates through each of our expression to properly display each of them

        for (Expr expr : exprs) {
            builder.append(" ");
            builder.append(expr.accept(this));
        }
        // Appends a final parenthesis
        builder.append(")");
        return builder.toString();


    }

    // Main function for testing
    // DO NOT INCLUDE IN ACTUAL CODE.
    public static void main(String[] args) {
        // Creates a binary expression with nested Tokens, Groupings and other types
        Expr expression = new Expr.Binary(
                new Expr.Unary(
                        new Token(TokenType.MINUS, "-", null, 1),
                        new Expr.Literal(123)),
                new Token(TokenType.STAR, "*", null, 1),
                new Expr.Grouping(
                        new Expr.Literal(45.67)));

        System.out.println(new AstPrinter().print(expression));
    }

}
