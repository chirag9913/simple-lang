import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.Interpreter;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        String code = """
                // ==========================================
                //       SIMPLELANG MEGA POWER-UP TEST
                // ==========================================

                // === 1. NATURAL MATH & CONSTANTS ===
                let radius = 5
                let area = PI times pow(radius, 2)
                print "Circle: radius=" + radius + ", area=" + area
                print "Constants: PI=" + PI + ", E=" + E
                print "Math functions: sqrt(16)=" + sqrt(16) + ", abs(-10)=" + abs(-10)
                print "Rounding: round(3.7)=" + round(3.7) + ", floor(3.7)=" + floor(3.7)

                // === 2. ADVANCED LOGIC & BUILT-INS ===
                let scores = [85, 92, 78, 95, 88]
                print "Scores: " + scores
                print "Stats: Max=" + max(scores) + ", Min=" + min(scores) + ", Sum=" + sum(scores)

                let rangeList = range(1, 6)
                print "Range(1, 6): " + rangeList
                print "Joined: " + join(rangeList, " -> ")

                // === 3. ARRAY COMPREHENSIONS ===
                let squares = [x times x for x in scores]
                print "Squares of scores: " + squares

                let names = ["Chirag", "DeepMind", "Google"]
                let greetings = ["Hello " + n for n in names]
                print "Greetings: " + greetings

                // === 4. DICTIONARIES & DOT NOTATION ===
                let user = { "id": 101, "name": "Chirag", "active": true }
                print "User Object: " + user
                print "Access by Key: " + user["name"]
                print "Access by Dot: " + user.name

                user.name = "Chirag Goel"
                user.age = 23
                print "Updated User: " + user

                let config = Object()
                config.theme = "Dark"
                config.version = 1.2
                print "Dynamic Object: " + config

                // === 5. MODULES & IMPORTS ===
                // Loading external library (math_lib.sl)
                import "math_lib.sl"
                print "Imported square(10): " + square(10)
                print "Imported VERSION: " + VERSION

                // === 6. FUNCTIONS & CONTROL FLOW ===
                func getLevel(score) {
                    if score > 90 { return "Elite" }
                    return "Starter"
                }

                print "Chirag's Level: " + getLevel(95)

                // === 7. TABLE PRINTING ===
                let data = [
                    ["ID", "Product", "Price"],
                    [1, "Coffee", 2.5],
                    [2, "Tea", 1.8],
                    [3, "Cake", 4.0]
                ]
                print "Summary Table:"
                printTable(data)

                // === 8. FILE SYSTEM & RECURSION ===
                func fib(n) {
                    if n <= 1 { return n }
                    return fib(n - 1) + fib(n - 2)
                }
                let fib5 = fib(5)
                writeFile("test.log", "Fibonacci of 5 is " + fib5)
                print "File Log: " + readFile("test.log")

                // === 9. INTERACTIVE INPUT ===
                print "--------------------------------"
                print "Mega-Test Complete!"
                print "Quick check: Enter your favorite food: "
                let food = input()
                print "Yum! " + food + " sounds delicious."
                """;

        runCode(code);
    }

    public static void runCode(String code) {
        try {
            Lexer lexer = new Lexer(code);
            List<Token> tokens = lexer.scanTokens();
            Parser parser = new Parser(tokens);
            List<Stmt> statements = parser.parse();
            Interpreter interpreter = new Interpreter();
            interpreter.interpret(statements);
        } catch (Exception e) {
            System.err.println("Error running code: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
