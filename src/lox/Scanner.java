package lox;

import java.util.ArrayList;
import java.util.List;

// TODO: Re-write with less reliance on instance state

public class Scanner {
    private final String source;
    private final List<Token> tokens = new ArrayList<>();

    private int start = 0; // Points to the first character in the current lexeme
    private int current = 0; // Points to the current character in the current lexeme
    private int line = 1; // The source line of current so that we can give each token a line location

    Scanner(final String source) {
        this.source = source;
    }

    List<Token> scanTokens() {
        while (!isAtEnd()) {
            start = current;
            scanToken();
        }

        tokens.add(new Token(TokenType.EOF, "", null, line));
        return tokens;
    }

    private void scanToken() {
        final char c = advance();

        // We intentionally are not handling slash here
        switch (c) {
            // Single character tokens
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

            // One or two character tokens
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

            // Divison and line comments
            case '/':
                if (match('/')) {
                    // We found a line comment. Ignore the rest of the line.
                    while (peek() != '\n' && !isAtEnd()) {
                        advance();
                    }
                } else {
                    addToken(TokenType.SLASH);
                }
                break;

            // Whitespace
            case ' ':
            case '\r':
            case '\t':
                break;
            case '\n':
                line++;
                break;

            // Strings
            case '"':
                string();
                break;

            default:
                if (isDigit(c)) {
                    // Numbers
                    number();
                } else if (isIdentifierStart(c)) {
                    // Identifiers
                    identifier();
                } else {
                    // TODO: Coalesce contiguous unexpected characters into a single error for
                    // better user experience

                    // We report the error but keep scanning so that as many syntax errors as
                    // possible can be reported in one go. However, since we reported at least
                    // one syntax error, we will not proceed to code execution.
                    Lox.error(line, "Unexpected character.");
                }
                break;
        }
    }

    private void identifier() {
        while (isIdentifierContinuation(peek())) {
            advance();
        }

        final String text = source.substring(start, current);
        switch (text) {
            // Reserved keywords
            case "and":
                addToken(TokenType.AND);
                break;
            case "class":
                addToken(TokenType.CLASS);
                break;
            case "else":
                addToken(TokenType.ELSE);
                break;
            case "false":
                addToken(TokenType.FALSE);
                break;
            case "fun":
                addToken(TokenType.FUN);
                break;
            case "for":
                addToken(TokenType.FOR);
                break;
            case "if":
                addToken(TokenType.IF);
                break;
            case "nil":
                addToken(TokenType.NIL);
                break;
            case "or":
                addToken(TokenType.OR);
                break;
            case "print":
                addToken(TokenType.PRINT);
                break;
            case "return":
                addToken(TokenType.RETURN);
                break;
            case "super":
                addToken(TokenType.SUPER);
                break;
            case "this":
                addToken(TokenType.THIS);
                break;
            case "true":
                addToken(TokenType.TRUE);
                break;
            case "var":
                addToken(TokenType.VAR);
                break;
            case "while":
                addToken(TokenType.WHILE);
                break;

            // Identifiers
            default:
                addToken(TokenType.IDENTIFIER);
                break;
        }
    }

    private void number() {
        while (isDigit(peek())) {
            advance();
        }

        if (peek() == '.' && isDigit(peekNext())) {
            // Advance past the decimal.
            advance();

            while (isDigit(peek())) {
                advance();
            }
        }

        final Double value = Double.parseDouble(source.substring(start, current));
        addToken(TokenType.NUMBER, value);
    }

    private void string() {
        // Proceed until we hit the closing quote or the end of input.
        while (peek() != '"' && !isAtEnd()) {
            if (peek() == '\n') {
                line++;
            }
            advance();
        }

        // We hit the end of input without seeing the closing quote.
        if (isAtEnd()) {
            Lox.error(line, "Unterminated string.");
            return;
        }

        // Advance past the closing quote.
        advance();

        // Trim off the opening and closing quotes.
        final String value = source.substring(start + 1, current - 1);
        addToken(TokenType.STRING, value);
    }

    private boolean isAtEnd() {
        return current >= source.length();
    }

    private char advance() {
        return source.charAt(current++);
    }

    /**
     * Similar to advance() but only advances if current is the expected char.
     */
    private boolean match(final char expected) {
        if (isAtEnd()) {
            return false;
        }
        if (source.charAt(current) != expected) {
            return false;
        }
        current++;
        return true;
    }

    private char peek() {
        if (isAtEnd()) {
            return '\0';
        }
        return source.charAt(current);
    }

    private char peekNext() {
        if (current + 1 >= source.length()) {
            return '\0';
        }
        return source.charAt(current + 1);
    }

    private static boolean isIdentifierStart(final char c) {
        return ('a' <= c && c <= 'z') || ('A' <= c && c <= 'Z') || c == '_';
    }

    private static boolean isIdentifierContinuation(final char c) {
        return isIdentifierStart(c) || isDigit(c);
    }

    private static boolean isDigit(final char c) {
        return '0' <= c && c <= '9';
    }

    private void addToken(final TokenType type) {
        addToken(type, null);
    }

    private void addToken(final TokenType type, Object literal) {
        final String text = source.substring(start, current);
        tokens.add(new Token(type, text, literal, line));
    }
}
