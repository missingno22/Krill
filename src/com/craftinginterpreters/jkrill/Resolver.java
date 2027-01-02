package com.craftinginterpreters.jkrill;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Stack;

class Resolver implements Expr.Visitor<Void>, Stmt.Visitor<Void> {

    private final Interpreter interpreter;
    private final Stack<Map<String, Boolean>> scopes = new Stack<>();
    private FunctionType currentFunction = FunctionType.NONE;

    // Constructs the Resolver class by constructing the interpreter.
    Resolver(Interpreter interpreter) {
        this.interpreter = interpreter;
    }

    /*
    For each of these visit functions we must include them due to the abstract visitor class
    I'm not going to put comments on most of these besides the interesting ones. If there
    is no comment then assume we are resolving any expressions or statements within them.
     */
    @Override
    public Void visitBinaryExpr(Expr.Binary expr) {
        resolve(expr.left);
        resolve(expr.right);
        return null;
    }

    // When we assign a value to a variable we must assign local in order to update our scopes.
    @Override
    public Void visitAssignExpr(Expr.Assign expr) {
        resolve(expr.value);
        resolveLocal(expr, expr.name);
        return null;
    }

    @Override
    public Void visitGroupingExpr(Expr.Grouping expr) {
        resolve(expr.expression);
        return null;
    }

    @Override
    public Void visitLiteralExpr(Expr.Literal expr) {
        return null;
    }

    @Override
    public Void visitUnaryExpr(Expr.Unary expr) {
        resolve(expr.right);
        return null;
    }

    @Override
    public Void visitTernaryExpr(Expr.Ternary expr) {
        resolve(expr.first);
        resolve(expr.second);
        resolve(expr.third);
        return null;
    }

    // When we visit a variable expression detect if it's in a local scope and if it
    // has already been declared with that name. If it has we send an error.
    @Override
    public Void visitVariableExpr(Expr.Variable expr) {
        if (!scopes.isEmpty() && scopes.peek().get(expr.name.lexeme) == Boolean.FALSE) {
            Lox.error(expr.name, "Can't read local variable in its own initializer.");
        }

        // We resolve local here as we declared a new variable within a certain scope.
        resolveLocal(expr, expr.name);
        return null;
    }

    @Override
    public Void visitLogicalExpr(Expr.Logical expr) {
        resolve(expr.left);
        resolve(expr.right);
        return null;
    }


    @Override
    public Void visitCallExpr(Expr.Call expr) {
        resolve(expr.callee);

        // I just want to mention here that we are resolving all arguments.
        for (Expr argument : expr.arguments) {
            resolve(argument);
        }
        return null;
    }

    @Override
    public Void visitBlockStmt(Stmt.Block stmt) {
        // When we arrive at a block statement we begin a new scope
        beginScope();
        resolve(stmt.statements);
        // After we resolve that statement we end that scope
        endScope();
        return null;
    }

    @Override
    public Void visitExpressionStmt(Stmt.Expression stmt) {
        resolve(stmt.expression);
        return null;
    }

    @Override
    public Void visitPrintStmt(Stmt.Print stmt) {
        resolve(stmt.expression);
        return null;
    }

    @Override
    public Void visitReturnStmt(Stmt.Return stmt) {
        // Return cannot be done outside a function scope. Using our FunctionType Enum
        // We are able to detect if we are within a function and throw an error if
        // return is used incorrectly.
        if (currentFunction == FunctionType.NONE) {
            Lox.error(stmt.keyword, "Can't return from top-level code.");
        }
        // If the return statement has value we also resolve it
        if (stmt.value != null) {
            resolve(stmt.value);
        }
        return null;
    }

    @Override
    public Void visitVarStmt(Stmt.Var stmt) {
        // We declare a variable but it is not defined yet
        declare(stmt.name);
        // If we have an initializer then we resolve it
        if (stmt.initializer != null) {
            resolve(stmt.initializer);
        }
        // We then define that variable as we have fully defined it after resolving its init.
        define(stmt.name);
        return null;
    }

    @Override
    public Void visitIfStmt(Stmt.If stmt) {
        resolve(stmt.condition);
        resolve(stmt.thenBranch);
        if (stmt.elseBranch != null) resolve (stmt.elseBranch);
        return null;
    }

    @Override
    public Void visitFunctionStmt(Stmt.Function stmt) {
        // Again we declare and define the function name so it's in our scope
        declare(stmt.name);
        define(stmt.name);

        resolveFunction(stmt, FunctionType.FUNCTION);
        return null;
    }

    @Override
    public Void visitWhileStmt(Stmt.While stmt) {
        resolve(stmt.condition);
        resolve(stmt.body);
        return null;
    }

    @Override
    public Void visitBreakStmt(Stmt.Break stmt) {
        return null;
    }

    // First overload of resolve for a list
    void resolve(List<Stmt> statements) {
        for (Stmt statement : statements) {
            resolve(statement);
        }
    }

    // We use the visitor pattern on the statement to resolve
    private void resolve(Stmt stmt) {
        stmt.accept(this);
    }

    // We use the visitor pattern on the expression to resolve
    // It reminds me of the evaluate function in our parser
    private void resolve(Expr expr) {
        expr.accept(this);
    }

    // We add a new scope to the top of our stack as we are in a new scope
    private void beginScope() {
        scopes.push(new HashMap<String, Boolean>());
    }

    // We remove the first value on the top of our stack as we leave our scope.
    private void endScope() {
        scopes.pop();
    }

    private void declare(Token name) {
        // If there is nothing in our stack we are working globally thus we just return
        if (scopes.isEmpty()) return;

        // We look at the top of our stack to see what scope we are in
        Map<String, Boolean> scope = scopes.peek();
        // If the current scope at the top of our stack already contains our variable we kill it
        if (scope.containsKey(name.lexeme)) {
            Lox.error(name, "Already a variable with the same name within scope.");
        }

        // We then put the name of the variable and FALSE on top of the stack
        // False is used because it has not been fully defined.
        scope.put(name.lexeme, false);
    }

    private void define(Token name) {
        if (scopes.isEmpty()) return;
        // Assign the variable with the name given as true as it's been fully defined
        scopes.peek().put(name.lexeme, true);
    }

    private void resolveLocal(Expr expr, Token name) {
        // We iterate through our entire stack
        // If we find a variable with the name of our given variable
        // We resolve the expression and give it to our interpreter with the depth
        for (int i = scopes.size() - 1; i >= 0; i--) {
            if (scopes.get(i).containsKey(name.lexeme)) {
                interpreter.resolve(expr, scopes.size() - 1 - i);
                return;
            }
        }
    }

    private void resolveFunction(Stmt.Function function, FunctionType type) {
        // We go one scope "deeper" in our function by remembering our current
        // if we are already in a function.
        FunctionType enclosingFunction = currentFunction;
        currentFunction = type;
        // We begin a scope for our new function
        beginScope();

        // Each parameter gets its own "variable" declaration and definition
        for (Token param : function.params) {
            declare(param);
            define(param);
        }

        // We resolve the body of the function and then end our scope
        resolve(function.body);
        endScope();
        // We escape back up one level as this scope has ended
        currentFunction = enclosingFunction;
    }
}
