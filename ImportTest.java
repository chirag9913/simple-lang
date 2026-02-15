import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.Interpreter;
import java.util.List;

public class ImportTest {
    public static void main(String[] args) {
        String code = """
                import "math_lib.sl"

                print "Using library..."
                print "Square of 4: " + square(4)
                print "Library version: " + VERSION
                """;

        try {
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.scanTokens();
            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();
            Interpreter interpreter = new Interpreter();
            interpreter.interpret(statements);
        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
