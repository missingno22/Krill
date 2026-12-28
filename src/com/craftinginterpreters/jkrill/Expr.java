package com.craftinginterpreters.jkrill;

public abstract class Expr {

  /*
  This class uses a visitor pattern in order to implement a proper language. The expression class first creates a visitor interface
  with all our datatype and their visit methods. Each datatype is its own subclass that implements our expression class
  Each one overrides our accept clause in order to pass themselves to the visitor. The visitor then has that class
  along with its data after it has been visited. This allows us to create methods for each datatype without adjusting
  the accept function.
   */


  // An interface for our visitor to force a visit function for each
  interface Visitor<R> {
    R visitBinaryExpr(Binary expr);
    R visitGroupingExpr(Grouping expr);
    R visitLiteralExpr(Literal expr);
    R visitUnaryExpr(Unary expr);
    R visitTernaryExpr(Ternary expr);
  }

  // All of our subclasses override to accept to pass themselves to the visitor.

  // Binary has a left value, a right value and an operator as it represents our addition, subtraction, ect.
  static class Binary extends Expr {
    Binary(Expr left, Token operator, Expr right) {
      this.left = left;
      this.operator = operator;
      this.right = right;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {

      return visitor.visitBinaryExpr(this);
    }

    final Expr left;
    final Token operator;
    final Expr right;
  }

  // Our grouping simply has an expression as it represents a set of parenthesis or a grouping
  // of statements.
  static class Grouping extends Expr {
    Grouping(Expr expression) {
      this.expression = expression;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitGroupingExpr(this);
    }

    final Expr expression;
  }

  // A literal is any finite value such as a String and integer and booleans
  static class Literal extends Expr {
    Literal(Object value) {
      this.value = value;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitLiteralExpr(this);
    }

    final Object value;
  }

  // A Unary expression represents a single operation being done to an expression
  // This is our BANG operator and our negative operator as those don't need a binary operation to work
  static class Unary extends Expr {
    Unary(Token operator, Expr right) {
      this.operator = operator;
      this.right = right;
    }

    @Override
    <R> R accept(Visitor<R> visitor) {
      return visitor.visitUnaryExpr(this);
    }

    final Token operator;
    final Expr right;
  }

  static class Ternary extends Expr {
    Ternary(Token operator, Expr first, Expr second, Expr third) {
      this.operator = operator;
      this.first = first;
      this.second = second;
      this.third = third;
    }

    @Override
    <R> R accept(Visitor<R> visitor) { return visitor.visitTernaryExpr(this); }

    final Token operator;
    final Expr first;
    final Expr second;
    final Expr third;

  }
  // Ensures that the call works without a set datatype.
  abstract <R> R accept(Visitor<R> visitor);
}
