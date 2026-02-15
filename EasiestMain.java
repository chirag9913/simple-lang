import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.EnhancedInterpreter;
import java.util.List;

public class EasiestMain {
    public static void main(String[] args) {
        String code = """
                let name = "chirag"
                print "Hello " + name

                func add(a, b) => a plus b
                print add(5, 10)

                let numbers = [1, 2, 3, 4]
                print numbers[0:3]

                let flag = true
                if flag and not false {
                    print "Logic works!"
                }

                func factorial(n) {
                    if n <= 1 {
                        return 1
                    }
                    return n times factorial(n minus 1)
                }
                print factorial(5)

                let x = 10 mod 3
                print x
                """;

        System.out.println("=== EASIEST SIMPLELANG DEMO ===");
        try {
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.scanTokens();
            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();
            EnhancedInterpreter interpreter = new EnhancedInterpreter();
            interpreter.interpret(statements);
        } catch (Exception e) {
            System.err.println("Error running code: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
