package parser;

import token.Token;
import token.TokenType;
import ast.Expr;
import ast.Stmt;

import java.util.ArrayList;
import java.util.List;

public class Parser {

    private final List<Token> tokens;
    private int current = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    public List<Stmt> parse() {
        List<Stmt> statements = new ArrayList<>();
        while (!isAtEnd()) {
            statements.add(statement());
        }
        return statements;
    }

    // STATEMENTS (placeholder for now)
    private Stmt statement() {
        Token startToken = peek();
        Stmt stmt = null;
        if (match(TokenType.PRINT))
            stmt = printStatement();
        else if (match(TokenType.LET))
            stmt = varDeclaration();
        else if (match(TokenType.IF))
            stmt = ifStatement();
        else if (match(TokenType.WHILE))
            stmt = whileStatement();
        else if (match(TokenType.FUNC))
            stmt = functionDeclaration();
        else if (match(TokenType.RETURN))
            stmt = returnStatement();
        else if (match(TokenType.IMPORT))
            stmt = importStatement();
        else
            stmt = expressionStatement();

        return wrap(stmt, startToken);
    }

    private Stmt varDeclaration() {
        Token name = consume(TokenType.IDENTIFIER, "Expect variable name.");
        consume(TokenType.EQUAL, "Expect '=' after variable name.");
        Expr initializer = expression();
        return new Stmt.Var(name.lexeme, initializer);
    }

    private Stmt expressionStatement() {
        Expr expr = assignment();
        return new Stmt.Expression(expr);
    }

    private Expr assignment() {
        Expr expr = or();

        if (match(TokenType.EQUAL)) {
            Token equals = previous();
            Expr value = assignment();

            if (expr instanceof Expr.Variable || expr instanceof Expr.Get) {
                return new Expr.Binary(expr, "=", value);
            }

            throw error(equals, "Invalid assignment target.");
        }

        return expr;
    }

    private Stmt printStatement() {
        Expr value = expression();
        return new Stmt.Print(value);
    }

    private Stmt ifStatement() {
        Expr condition = expression();
        Stmt thenBranch = block();
        Stmt elseBranch = null;
        if (match(TokenType.ELSE)) {
            elseBranch = block();
        }
        return new Stmt.If(condition, thenBranch, elseBranch);
    }

    private Stmt whileStatement() {
        Expr condition = expression();
        Stmt body = block();
        return new Stmt.While(condition, body);
    }

    private Stmt functionDeclaration() {
        Token name = consume(TokenType.IDENTIFIER, "Expect function name.");
        consume(TokenType.LPAREN, "Expect '(' after function name.");
        List<String> parameters = new ArrayList<>();
        if (!check(TokenType.RPAREN)) {
            do {
                parameters.add(consume(TokenType.IDENTIFIER, "Expect parameter name.").lexeme);
            } while (match(TokenType.COMMA));
        }
        consume(TokenType.RPAREN, "Expect ')' after parameters.");

        List<Stmt> body;
        if (match(TokenType.ARROW)) {
            Expr expr = expression();
            body = List.of(new Stmt.Return(expr));
        } else {
            body = ((Stmt.Block) block()).statements;
        }

        return new Stmt.Func(name.lexeme, parameters, body);
    }

    private Stmt returnStatement() {
        Expr value = null;
        if (!check(TokenType.RBRACE) && !check(TokenType.EOF)) {
            value = expression();
        }
        return new Stmt.Return(value);
    }

    private Stmt importStatement() {
        Token pathToken = consume(TokenType.STRING, "Expect string after 'import'.");
        return new Stmt.Import((String) pathToken.literal);
    }

    private Stmt block() {
        consume(TokenType.LBRACE, "Expect '{' before block.");
        List<Stmt> statements = blockList();
        consume(TokenType.RBRACE, "Expect '}' after block.");
        return new Stmt.Block(statements);
    }

    private List<Stmt> blockList() {
        List<Stmt> statements = new ArrayList<>();
        while (!check(TokenType.RBRACE) && !isAtEnd()) {
            statements.add(statement());
        }
        return statements;
    }

    // EXPRESSIONS
    private Expr expression() {
        Token startToken = peek();
        return wrap(assignment(), startToken);
    }

    private Expr or() {
        Expr expr = and();

        while (match(TokenType.OR)) {
            Token operator = previous();
            Expr right = and();
            expr = new Expr.Logical(expr, operator.lexeme, right);
        }

        return expr;
    }

    private Expr and() {
        Expr expr = equality();

        while (match(TokenType.AND)) {
            Token operator = previous();
            Expr right = equality();
            expr = new Expr.Logical(expr, operator.lexeme, right);
        }

        return expr;
    }

    private Expr equality() {
        Expr expr = comparison();

        while (match(TokenType.EQUAL_EQUAL, TokenType.BANG_EQUAL)) {
            Token operator = previous();
            Expr right = comparison();
            expr = new Expr.Binary(expr, operator.lexeme, right);
        }

        return expr;
    }

    private Expr comparison() {
        Expr expr = term();

        while (match(TokenType.GREATER, TokenType.GREATER_EQUAL, TokenType.LESS, TokenType.LESS_EQUAL,
                TokenType.BANG_EQUAL)) {
            Token operator = previous();
            Expr right = term();
            expr = new Expr.Binary(expr, operator.lexeme, right);
        }

        return expr;
    }

    private Expr term() {
        Expr expr = factor();

        while (match(TokenType.PLUS, TokenType.MINUS, TokenType.SLASH, TokenType.PERCENT)) {
            Token operator = previous();
            Expr right = factor();
            expr = new Expr.Binary(expr, operator.lexeme, right);
        }

        return expr;
    }

    private Expr factor() {
        Expr expr = unary();

        while (match(TokenType.STAR, TokenType.SLASH, TokenType.PERCENT)) {
            Token operator = previous();
            Expr right = unary();
            expr = new Expr.Binary(expr, operator.lexeme, right);
        }

        return expr;
    }

    private Expr unary() {
        Token startToken = peek();
        if (match(TokenType.BANG, TokenType.MINUS)) {
            Token operator = previous();
            Expr right = unary();
            return wrap(new Expr.Unary(operator.lexeme, right), startToken);
        }

        return primary();
    }

    private Expr primary() {
        Token startToken = peek();
        if (match(TokenType.TRUE))
            return wrap(new Expr.BooleanLiteral(true), startToken);
        if (match(TokenType.FALSE))
            return wrap(new Expr.BooleanLiteral(false), startToken);

        if (match(TokenType.NUMBER)) {
            return wrap(new Expr.Literal(previous().literal), startToken);
        }

        if (match(TokenType.STRING)) {
            return wrap(new Expr.Literal(previous().literal), startToken);
        }

        if (match(TokenType.LBRACKET)) {
            if (match(TokenType.RBRACKET)) {
                return wrap(new Expr.Array(new ArrayList<>()), startToken);
            }
            Expr first = expression();
            if (match(TokenType.FOR)) {
                Token varName = consume(TokenType.IDENTIFIER, "Expect variable name in comprehension.");
                consume(TokenType.IN, "Expect 'in' after variable name.");
                Expr iterable = expression();
                consume(TokenType.RBRACKET, "Expect ']' at end of comprehension.");
                return wrap(new Expr.ArrayComprehension(first, varName.lexeme, iterable), startToken);
            } else {
                List<Expr> elements = new ArrayList<>();
                elements.add(first);
                while (match(TokenType.COMMA)) {
                    elements.add(expression());
                }
                consume(TokenType.RBRACKET, "Expect ']' after array elements.");
                return wrap(new Expr.Array(elements), startToken);
            }
        }

        if (match(TokenType.LBRACE)) {
            java.util.Map<Expr, Expr> entries = new java.util.HashMap<>();
            if (!check(TokenType.RBRACE)) {
                do {
                    Expr key = expression();
                    consume(TokenType.COLON, "Expect ':' after key in dictionary.");
                    Expr value = expression();
                    entries.put(key, value);
                } while (match(TokenType.COMMA));
            }
            consume(TokenType.RBRACE, "Expect '}' after dictionary entries.");
            return wrap(new Expr.Dictionary(entries), startToken);
        }

        if (match(TokenType.IDENTIFIER)) {
            Expr expr = wrap(new Expr.Variable(previous().lexeme), startToken);
            return postfix(expr);
        }

        if (match(TokenType.LPAREN)) {
            Expr expr = expression();
            consume(TokenType.RPAREN, "Expect ')' after expression.");
            return postfix(expr);
        }

        throw error(peek(), "Expect expression.");
    }

    private Expr postfix(Expr expr) {
        while (true) {
            if (match(TokenType.LPAREN)) {
                expr = finishCall(expr);
            } else if (match(TokenType.LBRACKET)) {
                Expr start = expression();
                Expr end = null;
                if (match(TokenType.COLON)) {
                    end = expression();
                    consume(TokenType.RBRACKET, "Expect ']' after slice end.");
                    expr = new Expr.Slice(expr, start, end);
                } else {
                    consume(TokenType.RBRACKET, "Expect ']' after index.");
                    expr = new Expr.Get(expr, start);
                }
            } else if (match(TokenType.DOT)) {
                Token name = consume(TokenType.IDENTIFIER, "Expect property name after '.'.");
                expr = wrap(new Expr.Get(expr, new Expr.Literal(name.lexeme)), previous());
            } else {
                break;
            }
        }
        return expr;
    }

    private Expr finishCall(Expr callee) {
        List<Expr> arguments = new ArrayList<>();
        if (!check(TokenType.RPAREN)) {
            do {
                arguments.add(expression());
            } while (match(TokenType.COMMA));
        }
        consume(TokenType.RPAREN, "Expect ')' after arguments.");
        return new Expr.Call(callee, arguments);
    }

    // HELPER METHODS
    private boolean match(TokenType... types) {
        for (TokenType type : types) {
            if (check(type)) {
                advance();
                return true;
            }
        }
        return false;
    }

    private Token consume(TokenType type, String message) {
        if (check(type))
            return advance();
        throw error(peek(), message);
    }

    private boolean check(TokenType type) {
        if (isAtEnd())
            return false;
        return peek().type == type;
    }

    private Token advance() {
        if (!isAtEnd())
            current++;
        return previous();
    }

    private boolean isAtEnd() {
        return peek().type == TokenType.EOF;
    }

    private Token peek() {
        return tokens.get(current);
    }

    private Token previous() {
        return tokens.get(current - 1);
    }

    private ParseError error(Token token, String message) {
        System.err.println("[line " + token.line + "] Error at '" + token.lexeme + "': " + message);
        return new ParseError();
    }

    private Expr wrap(Expr expr, Token token) {
        if (expr != null)
            expr.line = token.line;
        return expr;
    }

    private Stmt wrap(Stmt stmt, Token token) {
        if (stmt != null)
            stmt.line = token.line;
        return stmt;
    }

    private static class ParseError extends RuntimeException {
    }
}
