import lexer.Lexer;
import parser.Parser;
import token.Token;
import ast.Stmt;
import interpreter.Interpreter;
import java.util.List;
import java.util.Scanner;

public class REPL {
    public static void main(String[] args) {
        try (Scanner scanner = new Scanner(System.in)) {
            Interpreter interpreter = new Interpreter();

            System.out.println("SimpleLang REPL (Power-Up Edition)");
            System.out.println("Type 'exit' to quit.");

            while (true) {
                System.out.print("> ");
                if (!scanner.hasNextLine())
                    break;
                String line = scanner.nextLine();

                if (line.equalsIgnoreCase("exit"))
                    break;
                if (line.trim().isEmpty())
                    continue;

                try {
                    Lexer lexer = new Lexer(line);
                    List<Token> tokens = lexer.scanTokens();
                    Parser parser = new Parser(tokens);
                    List<Stmt> statements = parser.parse();

                    for (Stmt stmt : statements) {
                        if (stmt instanceof Stmt.Expression exprStmt) {
                            Object result = interpreter.evaluate(exprStmt.expression);
                            if (result != null) {
                                System.out.println(interpreter.stringify(result));
                            }
                        } else {
                            interpreter.execute(stmt);
                        }
                    }
                } catch (Exception e) {
                    System.out.println("Error: " + e.getMessage());
                }
            }

            System.out.println("Goodbye!");
        }
    }
}
