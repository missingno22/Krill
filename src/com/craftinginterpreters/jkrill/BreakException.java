package com.craftinginterpreters.jkrill;

public class BreakException extends RuntimeException{

    final Token token;

    BreakException(Token token) {
        this.token = token;
    }

}
