import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.Interpreter;
import java.util.List;

public class ComprehensionTest {
    public static void main(String[] args) {
        String code = """
                let nums = range(1, 6)
                print "Original: " + nums

                let squares = [x times x for x in nums]
                print "Squares: " + squares

                let names = ["chirag", "deepmind", "google"]
                let upperNames = [split(name, "")[0] for name in names]
                print "First letters: " + upperNames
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
