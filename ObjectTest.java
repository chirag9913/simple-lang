import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.Interpreter;
import java.util.List;

public class ObjectTest {
    public static void main(String[] args) {
        String code = """
                let person = { "name": "chirag" }
                print "Initial name: " + person.name

                person.name = "DeepMind"
                print "Updated name: " + person.name

                person.age = 23
                print "Added age: " + person.age

                let list = [1, 2, 3]
                list[1] = 20
                print "Updated list: " + list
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
