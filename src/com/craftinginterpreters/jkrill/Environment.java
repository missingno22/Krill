package com.craftinginterpreters.jkrill;

import java.util.HashMap;
import java.util.Map;

public class Environment {
    private final Map<String, Object> values = new HashMap<>();
    final Environment enclosing;
    static final Object UNINITIALIZED = new Object();

    Environment(Environment enclosing) {
       this.enclosing = enclosing;
    }


    void define(String name, Object value) {
        values.put(name, value);
    }


    Object get(Token name) {
        if (values.containsKey(name.lexeme)) {
            if (values.get(name.lexeme) == UNINITIALIZED) {
                throw new RuntimeError(name, "Unable to call undeclared variable");
            }
            return values.get(name.lexeme);
        }

        if (enclosing != null) return enclosing.get(name);

        throw new RuntimeError(name, "Undefined variable '" + name.lexeme + "'.");
    }

    void assign(Token name, Object value) {
        if (values.containsKey(name.lexeme)) {
            values.put(name.lexeme, value);
            return;
        }

        if (enclosing != null) {
            enclosing.assign(name, value);
            return;
        }

        throw new RuntimeError(name, "Undefined Variable '" + name.lexeme + ".");
    }
}