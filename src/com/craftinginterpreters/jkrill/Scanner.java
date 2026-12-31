package com.craftinginterpreters.jkrill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Scanner {

    // Variables
    // source is our source we are reading from
    // tokens is a list of tokens that this class creates
    // start is the start of the token we are creating
    // current is the current character we are looking at
    // line is the current line we are looking at
    private final String source;
    private final List<Token> tokens = new ArrayList<>();
    private int start = 0;
    private int current = 0;
    private int line = 1;

    private static final Map<String, TokenType> keywords;

    // Our keyword list of each token type and it's corresponding keyword.
    static {
        keywords = new HashMap<>();
        keywords.put("and",    TokenType.AND);
        keywords.put("class",  TokenType.CLASS);
        keywords.put("else",   TokenType.ELSE);
        keywords.put("false",  TokenType.FALSE);
        keywords.put("for",    TokenType.FOR);
        keywords.put("fun",    TokenType.FUN);
        keywords.put("if",     TokenType.IF);
        keywords.put("nil",    TokenType.NIL);
        keywords.put("or",     TokenType.OR);
        keywords.put("print",  TokenType.PRINT);
        keywords.put("return", TokenType.RETURN);
        keywords.put("super",  TokenType.SUPER);
        keywords.put("this",   TokenType.THIS);
        keywords.put("true",   TokenType.TRUE);
        keywords.put("var",    TokenType.VAR);
        keywords.put("while",  TokenType.WHILE);
        keywords.put("break",  TokenType.BREAK);
    }

    // Init scanner
    Scanner(String source) {
        this.source = source;
    }

    // Scans a token from start to finish
    List<Token> scanTokens() {
        while (!isAtEnd()) {
            start = current;
            scanToken();
        }

        // Adds an end of file token to the end of our list
        tokens.add(new Token(TokenType.EOF, "", null, line));
        return tokens;
    }

    // Detects if we are at the end of our source
    private boolean isAtEnd() {
        return current >= source.length();
    }

    // Scans each token one by one matching if it detects an unknown
    private void scanToken() {
        char c = advance();
        switch (c) {
            // Single case examples
            case '(':
                addToken(TokenType.LEFT_PAREN);
                break;
            case ')':
                addToken(TokenType.RIGHT_PAREN);
                break;
            case '{':
                addToken(TokenType.LEFT_BRACE);
                break;
            case '}':
                addToken(TokenType.RIGHT_BRACE);
                break;
            case ',':
                addToken(TokenType.COMMA);
                break;
            case '.':
                addToken(TokenType.DOT);
                break;
            case '-':
                addToken(TokenType.MINUS);
                break;
            case '+':
                addToken(TokenType.PLUS);
                break;
            case ';':
                addToken(TokenType.SEMICOLON);
                break;
            case '*':
                addToken(TokenType.STAR);
                break;
            case '?':
                addToken(TokenType.QUESTION_MARK);
                break;
            case ':':
                addToken(TokenType.COLON);
                break;

            // Double case examples
            case '!':
                addToken(match('=') ? TokenType.BANG_EQUAL : TokenType.BANG);
                break;
            case '=':
                addToken(match('=') ? TokenType.EQUAL_EQUAL : TokenType.EQUAL);
                break;
            case '<':
                addToken(match('=') ? TokenType.LESS_EQUAL : TokenType.LESS);
                break;
            case '>':
                addToken(match('=') ? TokenType.GREATER_EQUAL : TokenType.GREATER);
                break;

            // Comments and Division
            case '/':
                if (match('/')) {
                    // A comment goes until the end of the line.
                    while (peek() != '\n' && !isAtEnd()) advance();
                }
                else if (match('*')) {
                    while (!(peek() == '*' && peekNext() == '/') && !isAtEnd()) advance();
                    if (peek() == '\n') {
                        line++;
                    }
                    advance();
                    advance();
                }

                else {
                    addToken(TokenType.SLASH);
                }
                break;


                // Ignore Whitespace
            case ' ':
            case '\r':
            case '\t':
                break;

            case '\n':
                line++;
                break;

            // String Example
            case '"':
                string();
                break;

            // Calls an error if an unexpected symbol is detected
            default:
                if (isDigit(c)) number();
                else if (isAlpha(c)) {
                    identifier();
                }
                else {
                    Lox.error(line, "Unexpected Character.");
                }
            }
        }

    // Returns the next value pointed to by current
    private char advance() {
        return source.charAt(current++);
    }

    // Uses the other helper function
    private void addToken(TokenType type) {
        addToken(type, null);
    }

    // Reads the current lexeme value between start and current
    private void addToken(TokenType type, Object literal) {
        String text = source.substring(start, current);
        // Adds a new token to token
        tokens.add(new Token(type, text, literal, line));
    }

    // This function ensures we are not at the end and then checks if the given char is equal to current char.
    // If it is we "consume" our current char and move forward.
    private boolean match(char expected) {
        if (isAtEnd()) return false;
        if (source.charAt(current) != expected) return false;

        current++;
        return true;
    }

    // Checks the next char if we are not at the end of our source.
    private char peek() {
        if (isAtEnd()) return '\0';
        return source.charAt(current);
    }

    // Activated when we find a " to see if it's a proper string
    private void string() {
        // When the next char is not a quotation, and we are not at the end we advance.
        // New lines cause our line to shift
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') line++;
            advance();
        }

        // When we break out of the while loop if we are at the end of our file without a following quote we
        // call an unterminated string error.
        if (isAtEnd()) {
            Lox.error(line, "Unterminated string.");
            return;
        }

        // Consumes the closing "
        advance();

        // Trim the surrounding quotes.
        String value = source.substring(start + 1, current - 1);
        addToken(TokenType.STRING, value);
    }

    private boolean isDigit(char c) {
        return c >= '0' && c <= '9';
    }

    // If a digit begins we skip until we find a non-digit char or a .
    private void number() {
        while (isDigit(peek())) advance();

        // We do the same process again after the . to finish both sides of the floating point number
        if (peek() == '.' && isDigit(peekNext())) {
            advance();
            while (!isAtEnd() && isDigit(peek())) {
                advance();


            }
        }
        // We add a token for our entire number
        addToken(TokenType.NUMBER, Double.parseDouble(source.substring(start, current)));
    }

    // Checks the next character after the one we are currently on.
    private char peekNext() {
        if (current + 1 >= source.length()) {
            return '\0';
        }

        return source.charAt(current + 1);
    }

    // Checks if a char is a valid value between a-z and A-Z or an underscore.
    private boolean isAlpha(char c) {
        return (c >= 'a' && c <= 'z') ||
                (c >= 'A' && c <= 'Z') ||
                (c == '_');

    }

    // Checks if our character is a number or is a value between a-z and A-Z or an underscore.
    private boolean isAlphaNumeric(char c) {
        return isDigit(c) || isAlpha(c);
    }

    // An identifier is a longer string of characters that could be a defined type or it could be a name
    private void identifier() {
        // We advance until we find a non-alphanumeric number (most likely a space).
        while (isAlphaNumeric(peek())) advance();

        // We create a substring of our identifier to note down the name.
        String text = source.substring(start, current);
        TokenType type = keywords.get(text);
        // If we cannot find a proper type then we have found an identifier
        if (type == null) type = TokenType.IDENTIFIER;
        // Add the token.
        addToken(type);
    }



}
