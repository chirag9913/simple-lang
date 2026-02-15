import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.Interpreter;
import java.util.List;

public class PowerUpTest {
    public static void main(String[] args) {
        String code = """
                // 1. Math Functions & Constants
                print "PI: " + PI
                print "sqrt(16): " + sqrt(16)
                print "round(3.7): " + round(3.7)
                print "clamp(15, 0, 10): " + clamp(15, 0, 10)

                // 2. Advanced Built-ins
                let nums = [10, 20, 5, 40, 30]
                print "Max: " + max(nums)
                print "Min: " + min(nums)
                print "Sum: " + sum(nums)

                let r = range(1, 6)
                print "Range(1, 6): " + r

                print "Joined: " + join(r, " -> ")

                let s = "apple,banana,cherry"
                let fruits = split(s, ",")
                print "Split fruits: " + fruits

                print "Table Demo:"
                let table = [[1, "One"], [2, "Two"], [3, "Three"]]
                printTable(table)

                // 3. Error Handling (intentional error)
                print "Testing error on line 28:"
                let result = unknownVar + 10
                """;

        try {
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.scanTokens();
            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();
            Interpreter interpreter = new Interpreter();
            interpreter.interpret(statements);
        } catch (Exception e) {
            System.err.println("Unexpected Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
