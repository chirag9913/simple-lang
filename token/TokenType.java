package token;

public enum TokenType {

    // Keywords
    LET, PRINT, IF, ELSE, WHILE, FUNC, RETURN, TRUE, FALSE, FOR, IN, IMPORT,

    // Literals
    IDENTIFIER, NUMBER, STRING,

    // Operators
    PLUS, MINUS, STAR, SLASH, PERCENT,
    EQUAL, EQUAL_EQUAL, BANG_EQUAL,
    GREATER, GREATER_EQUAL, LESS, LESS_EQUAL,
    AND, OR, BANG,

    // Symbols
    LPAREN, RPAREN, LBRACE, RBRACE, LBRACKET, RBRACKET, COMMA, COLON, ARROW, DOT,

    // End
    EOF
}
