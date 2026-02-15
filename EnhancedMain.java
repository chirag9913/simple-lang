import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.EnhancedInterpreter;

import java.util.List;

public class EnhancedMain {
    public static void main(String[] args) {
        String code = """
                // Test 1: Boolean literals
                let flag = true
                print flag

                let result = false && false
                print result

                let result2 = true || false
                print result2

                let result3 = !true
                print result3

                // Test 2: Logical operators with precedence
                let x = 5 > 3 && 2 < 4 || 1 == 1
                print x

                // Test 3: Built-in functions
                let text = "hello world"
                let length = len(text)
                print length

                let type = type(length)
                print type

                // Test 4: User input
                print "Enter your name: "
                let name = input()

                // Test 5: Complex expressions with all features
                func calculate(a, b, c) {
                    let temp = a * b + c
                    if (temp > 100) {
                        return temp / 2
                    }
                    return temp + b
                }

                let result = calculate(10, 20, 5)
                print result

                // Test 6: Function with logical operations
                func isEven(n) {
                    return n % 2 == 0
                }

                let num = 4
                let even = isEven(num)
                print even

                // Test 7: File I/O
                print "Writing to file..."
                writeFile("test.txt", "Hello from SimpleLang!")
                print "Reading from file:"
                let content = readFile("test.txt")
                print content
                """;

        System.out.println("=== ENHANCED SIMPLELANG DEMO ===");
        System.out.println("Testing boolean literals, logical operators, and built-in functions:");
        System.out.println();
        System.out.println(code);
        System.out.println();

        try {
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.scanTokens();

            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();

            EnhancedInterpreter interpreter = new EnhancedInterpreter();
            interpreter.interpret(statements);

            System.out.println("✅ Execution completed!");
        } catch (Exception e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }
}
