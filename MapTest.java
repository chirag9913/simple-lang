import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.Interpreter;
import java.util.List;

public class MapTest {
    public static void main(String[] args) {
        String code = """
                let person = { "name": "chirag", "age": 23, "active": true }
                print "Person: " + person
                print "Name: " + person["name"]
                print "Age: " + person["age"]

                let scores = { 1: 100, 2: 200 }
                print "Score 1: " + scores[1]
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
