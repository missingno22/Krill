package com.craftinginterpreters.jkrill;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;


// com.craftinginterpreters.jlox.Lox class is the main class for our compiler
public class Lox {
    static Interpreter interpreter = new Interpreter();
    static boolean hadError = false;
    static boolean hadRuntimeError = false;
    // Our main function detects how many args are inputted and runs either runFile or runPrompt.
    public static void main(String[] args) throws IOException {

        // Throws error if too many arguments are inputted
        if (args.length > 1) {
            System.out.println("Usage: jlox [script]");
            System.exit(64);

        }
        // Runs a file if one argument is detected
        else if (args.length == 1) {
            runFile(args[0]);

        }
        // Runs a prompt if there are none
        else {
            runPrompt();
        }
    }

    // Wrapper for the run function to read a file
    private static void runFile(String path) throws IOException {
        if (hadError) {
            System.exit(65);
        }
        // Reads all bytes in a file then sends it to run
        byte[] bytes = Files.readAllBytes(Paths.get(path));
        run(new String(bytes, Charset.defaultCharset()));

    }

    // We set up the reader from the terminal
    private static void runPrompt() throws IOException {
        InputStreamReader input = new InputStreamReader(System.in);
        BufferedReader reader = new BufferedReader(input);

        // We request input until the CTRL+D command is hit which returns Null terminating this function
        for (;;) {
            System.out.print("> ");
            String line = reader.readLine();
            if (line == null) break;
            runLine(line);
            hadError = false;
        }
    }

    private static void runLine(String source) {
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        if (hadError) return;

        Resolver resolver = new Resolver(interpreter);
        resolver.resolve(statements);

        if(hadError) return;
        if (hadRuntimeError) System.exit(70);

        for (int i = 0; i < statements.size(); i++) {
            if (statements.get(i) instanceof Stmt.Expression expr) {
                statements.set(i, new Stmt.Print(expr.expression));
            }
        }


        interpreter.interpret(statements);


    }

    // Scans through each
    private static void run(String source) {
        // Sends the source code to our self-made scanner
        Scanner scanner = new Scanner(source);
        List<Token> tokens = scanner.scanTokens();

        /*
        // This tests our scanner to make sure we get the correct tokens.
        for (Token token : tokens) {
            System.out.println(token.lexeme + " " + token.line);
        }
        */


        //This tests our parser to make sure we parse the correct Syntax Trees
        Parser parser = new Parser(tokens);
        List<Stmt> statements = parser.parse();

        Resolver resolver = new Resolver(interpreter);
        resolver.resolve(statements);

        if(hadError) System.exit(65);
        if (hadRuntimeError) System.exit(70);

        interpreter.interpret(statements);

    }

    // When we detect an error we report it with a line
    static void error(int line, String message) {
        report(line, "", message);
    }

    // Reports the error by sending an error with the line and the message
    private static void report(int line, String where, String message) {
       System.err.println("[line " + line + "] Error " + where + ": " + message);
       // The code won't try to run anymore
       hadError = true;

    }

    static void error(Token token, String message) {
        if (token.type == TokenType.EOF) {
            report(token.line, " at end", message);
        }
        else {
            report(token.line, " at '" + token.lexeme + "'", message);
        }
    }

    static void runtimeError(RuntimeError error) {
        System.err.println(error.getMessage() +
                "\n[line " + error.token.line + "]");
        hadRuntimeError = true;
    }


}
