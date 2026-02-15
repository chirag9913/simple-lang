package interpreter;

import ast.Expr;
import ast.Stmt;
import runtime.Environment;

import java.util.List;
import java.util.Scanner;

public class EnhancedInterpreter implements Expr.Visitor<Object>, Stmt.Visitor<Void> {

    private Environment environment = new Environment();
    private int currentLine = 0;

    public EnhancedInterpreter() {
        environment.define("len", "len");
        environment.define("type", "type");
        environment.define("input", "input");
        environment.define("readFile", "readFile");
        environment.define("writeFile", "writeFile");
        environment.define("appendFile", "appendFile");

        // Advanced Built-ins
        environment.define("max", "max");
        environment.define("min", "min");
        environment.define("sum", "sum");
        environment.define("range", "range");
        environment.define("join", "join");
        environment.define("split", "split");
        environment.define("printTable", "printTable");

        // Math Functions
        environment.define("sqrt", "sqrt");
        environment.define("pow", "pow");
        environment.define("abs", "abs");
        environment.define("sin", "sin");
        environment.define("cos", "cos");
        environment.define("tan", "tan");
        environment.define("clamp", "clamp");
        environment.define("round", "round");
        environment.define("floor", "floor");
        environment.define("ceil", "ceil");
        environment.define("Object", "Object");

        // Constants
        environment.define("PI", Math.PI);
        environment.define("E", Math.E);
    }

    public void interpret(List<Stmt> statements) {
        try {
            for (Stmt stmt : statements) {
                execute(stmt);
            }
        } catch (RuntimeException error) {
            System.err.println("[line " + currentLine + "] Runtime Error: " + error.getMessage());
        }
    }

    private void execute(Stmt stmt) {
        if (stmt != null)
            currentLine = stmt.line;
        stmt.accept(this);
    }

    // ================= STATEMENTS =================
    @Override
    public Void visitPrintStmt(Stmt.Print stmt) {
        Object value = evaluate(stmt.expression);
        System.out.println(stringify(value));
        return null;
    }

    @Override
    public Void visitVarStmt(Stmt.Var stmt) {
        Object value = evaluate(stmt.initializer);
        environment.define(stmt.name, value);
        return null;
    }

    @Override
    public Void visitExpressionStmt(Stmt.Expression stmt) {
        evaluate(stmt.expression);
        return null;
    }

    @Override
    public Void visitBlockStmt(Stmt.Block stmt) {
        executeBlock(stmt.statements, new Environment(environment));
        return null;
    }

    public void executeBlock(List<Stmt> statements, Environment newEnv) {
        Environment previous = this.environment;
        try {
            this.environment = newEnv;
            for (Stmt stmt : statements) {
                execute(stmt);
            }
        } finally {
            this.environment = previous;
        }
    }

    @Override
    public Void visitIfStmt(Stmt.If stmt) {
        if (toBoolean(evaluate(stmt.condition))) {
            execute(stmt.thenBranch);
        } else if (stmt.elseBranch != null) {
            execute(stmt.elseBranch);
        }
        return null;
    }

    @Override
    public Void visitWhileStmt(Stmt.While stmt) {
        while (toBoolean(evaluate(stmt.condition))) {
            execute(stmt.body);
        }
        return null;
    }

    @Override
    public Void visitFuncStmt(Stmt.Func stmt) {
        Function function = new Function(stmt, environment);
        environment.define(stmt.name, function);
        return null;
    }

    @Override
    public Void visitReturnStmt(Stmt.Return stmt) {
        Object value = stmt.value != null ? evaluate(stmt.value) : null;
        throw new Return(value);
    }

    @Override
    public Void visitImportStmt(Stmt.Import stmt) {
        try {
            String source = java.nio.file.Files.readString(java.nio.file.Path.of(stmt.path));
            lexer.Lexer lexer = new lexer.Lexer(source);
            List<token.Token> tokens = lexer.scanTokens();
            parser.Parser parser = new parser.Parser(tokens);
            List<Stmt> statements = parser.parse();
            for (Stmt s : statements) {
                execute(s);
            }
        } catch (java.io.IOException e) {
            throw new RuntimeException("Could not import file: " + e.getMessage());
        }
        return null;
    }

    // ================= EXPRESSIONS =================
    @Override
    public Object visitLiteralExpr(Expr.Literal expr) {
        return expr.value;
    }

    @Override
    public Object visitBooleanLiteralExpr(Expr.BooleanLiteral expr) {
        return expr.value;
    }

    @Override
    public Object visitVariableExpr(Expr.Variable expr) {
        return environment.get(expr.name);
    }

    @Override
    public Object visitUnaryExpr(Expr.Unary expr) {
        Object right = evaluate(expr.right);
        return switch (expr.operator) {
            case "!", "not" -> !toBoolean(right);
            case "-" -> -(double) right;
            default -> null;
        };
    }

    @Override
    public Object visitLogicalExpr(Expr.Logical expr) {
        Object left = evaluate(expr.left);
        if (expr.operator.equals("||") || expr.operator.equals("or")) {
            if (toBoolean(left))
                return left;
        } else {
            if (!toBoolean(left))
                return left;
        }
        return evaluate(expr.right);
    }

    @Override
    public Object visitArrayExpr(Expr.Array expr) {
        List<Object> elements = new java.util.ArrayList<>();
        for (Expr element : expr.elements) {
            elements.add(evaluate(element));
        }
        return elements;
    }

    @Override
    public Object visitMapExpr(Expr.Dictionary expr) {
        java.util.Map<Object, Object> map = new java.util.HashMap<>();
        for (java.util.Map.Entry<Expr, Expr> entry : expr.entries.entrySet()) {
            map.put(evaluate(entry.getKey()), evaluate(entry.getValue()));
        }
        return map;
    }

    @Override
    public Object visitArrayComprehensionExpr(Expr.ArrayComprehension expr) {
        Object iterable = evaluate(expr.iterable);
        if (!(iterable instanceof List<?> list)) {
            throw new RuntimeException("Comprehension expects a list.");
        }

        List<Object> result = new java.util.ArrayList<>();
        runtime.Environment previous = this.environment;
        try {
            this.environment = new runtime.Environment(previous);
            for (Object item : list) {
                this.environment.define(expr.varName, item);
                result.add(evaluate(expr.result));
            }
        } finally {
            this.environment = previous;
        }
        return result;
    }

    @Override
    public Object visitGetExpr(Expr.Get expr) {
        Object object = evaluate(expr.object);
        Object index = evaluate(expr.index);

        if (object instanceof List<?> list) {
            if (index instanceof Double d) {
                return list.get(d.intValue());
            }
        }

        if (object instanceof String s) {
            if (index instanceof Double d) {
                return String.valueOf(s.charAt(d.intValue()));
            }
        }

        if (object instanceof java.util.Map<?, ?> map) {
            return map.get(index);
        }

        throw new RuntimeException("Only arrays, strings, and dictionaries can be indexed.");
    }

    @Override
    public Object visitSliceExpr(Expr.Slice expr) {
        Object object = evaluate(expr.object);
        Object startVal = evaluate(expr.start);
        Object endVal = evaluate(expr.end);

        if (!(startVal instanceof Double s) || !(endVal instanceof Double e)) {
            throw new RuntimeException("Slicing indices must be numbers.");
        }

        int start = s.intValue();
        int end = e.intValue();

        if (object instanceof List<?> list) {
            return new java.util.ArrayList<>(list.subList(start, Math.min(end, list.size())));
        }

        if (object instanceof String str) {
            return str.substring(start, Math.min(end, str.length()));
        }

        throw new RuntimeException("Only arrays and strings can be sliced.");
    }

    @Override
    @SuppressWarnings("unchecked")
    public Object visitBinaryExpr(Expr.Binary expr) {
        // Handle assignment
        if (expr.operator.equals("=")) {
            Object value = evaluate(expr.right);
            if (expr.left instanceof Expr.Variable variable) {
                environment.assign(variable.name, value);
                return value;
            }
            if (expr.left instanceof Expr.Get getExpr) {
                Object object = evaluate(getExpr.object);
                Object index = evaluate(getExpr.index);
                if (object instanceof List<?> list) {
                    List<Object> l = (List<Object>) list;
                    l.set(((Double) index).intValue(), value);
                    return value;
                }
                if (object instanceof java.util.Map<?, ?> map) {
                    java.util.Map<Object, Object> m = (java.util.Map<Object, Object>) map;
                    m.put(index, value);
                    return value;
                }
                throw new RuntimeException("Can only assign to array/dictionary indices.");
            }
            throw new RuntimeException("Invalid assignment target.");
        }

        Object left = evaluate(expr.left);
        Object right = evaluate(expr.right);
        String op = expr.operator;

        // Handle existing operators
        if (left instanceof Double l && right instanceof Double r) {
            return switch (op) {
                case "+", "plus" -> l + r;
                case "-", "minus" -> l - r;
                case "*", "times" -> l * r;
                case "/", "divide" -> l / r;
                case "%", "mod" -> l % r;
                case ">" -> l > r;
                case ">=" -> l >= r;
                case "<" -> l < r;
                case "<=" -> l <= r;
                case "==" -> l.equals(r);
                case "!=" -> !l.equals(r);
                default -> throw new RuntimeException("Unknown operator " + op);
            };
        }

        if ((left instanceof String || right instanceof String) && (op.equals("+") || op.equals("plus"))) {
            return stringify(left) + stringify(right);
        }

        if (op.equals("=="))
            return isEqual(left, right);
        if (op.equals("!="))
            return !isEqual(left, right);

        throw new RuntimeException("Invalid operands for operator '" + op + "'");
    }

    @Override
    public Object visitCallExpr(Expr.Call expr) {
        Object callee = evaluate(expr.callee);

        if (callee instanceof String functionName) {
            // Built-in function calls
            List<Object> arguments = new java.util.ArrayList<>();
            for (Expr arg : expr.arguments) {
                arguments.add(evaluate(arg));
            }

            return switch (functionName) {
                case "len" -> {
                    if (arguments.size() != 1)
                        throw new RuntimeException("len() needs 1 argument");
                    Object arg = arguments.get(0);
                    if (arg instanceof java.util.List<?> list)
                        yield list.size();
                    yield arg.toString().length();
                }
                case "type" -> {
                    if (arguments.size() != 1)
                        throw new RuntimeException("type() needs 1 argument");
                    yield arguments.get(0).getClass().getSimpleName();
                }
                case "input" -> {
                    if (!arguments.isEmpty())
                        System.out.print(arguments.get(0));
                    yield new Scanner(System.in).nextLine();
                }
                case "readFile" -> {
                    if (arguments.size() != 1)
                        throw new RuntimeException("readFile() needs 1 argument (path)");
                    try {
                        yield java.nio.file.Files.readString(java.nio.file.Path.of(arguments.get(0).toString()));
                    } catch (java.io.IOException e) {
                        throw new RuntimeException("Could not read file: " + e.getMessage());
                    }
                }
                case "writeFile" -> {
                    if (arguments.size() != 2)
                        throw new RuntimeException("writeFile() needs 2 arguments (path, content)");
                    try {
                        java.nio.file.Files.writeString(java.nio.file.Path.of(arguments.get(0).toString()),
                                arguments.get(1).toString());
                        yield null;
                    } catch (java.io.IOException e) {
                        throw new RuntimeException("Could not write file: " + e.getMessage());
                    }
                }
                case "appendFile" -> {
                    if (arguments.size() != 2)
                        throw new RuntimeException("appendFile() needs 2 arguments (path, content)");
                    try {
                        java.nio.file.Files.writeString(java.nio.file.Path.of(arguments.get(0).toString()),
                                arguments.get(1).toString(),
                                java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
                        yield null;
                    } catch (java.io.IOException e) {
                        throw new RuntimeException("Could not append to file: " + e.getMessage());
                    }
                }
                case "max" -> {
                    if (arguments.get(0) instanceof List<?> list) {
                        yield list.stream().filter(o -> o instanceof Double).mapToDouble(o -> (Double) o).max()
                                .orElse(0.0);
                    }
                    throw new RuntimeException("max() expects a list");
                }
                case "min" -> {
                    if (arguments.get(0) instanceof List<?> list) {
                        yield list.stream().filter(o -> o instanceof Double).mapToDouble(o -> (Double) o).min()
                                .orElse(0.0);
                    }
                    throw new RuntimeException("min() expects a list");
                }
                case "sum" -> {
                    if (arguments.get(0) instanceof List<?> list) {
                        yield list.stream().filter(o -> o instanceof Double).mapToDouble(o -> (Double) o).sum();
                    }
                    throw new RuntimeException("sum() expects a list");
                }
                case "range" -> {
                    int start = ((Double) arguments.get(0)).intValue();
                    int end = ((Double) arguments.get(1)).intValue();
                    List<Double> list = new java.util.ArrayList<>();
                    for (int i = start; i < end; i++)
                        list.add((double) i);
                    yield list;
                }
                case "join" -> {
                    if (arguments.get(0) instanceof List<?> list) {
                        String sep = arguments.size() > 1 ? arguments.get(1).toString() : "";
                        yield list.stream().map(Object::toString).collect(java.util.stream.Collectors.joining(sep));
                    }
                    throw new RuntimeException("join() expects a list");
                }
                case "split" -> {
                    String str = arguments.get(0).toString();
                    String sep = arguments.get(1).toString();
                    yield java.util.Arrays.stream(str.split(sep)).collect(java.util.stream.Collectors.toList());
                }
                case "printTable" -> {
                    if (arguments.get(0) instanceof List<?> list) {
                        for (Object row : list) {
                            if (row instanceof List<?> r) {
                                System.out.println(
                                        r.stream().map(Object::toString)
                                                .collect(java.util.stream.Collectors.joining("\t")));
                            } else {
                                System.out.println(row);
                            }
                        }
                        yield null;
                    }
                    throw new RuntimeException("printTable() expects a 2D list");
                }
                case "sqrt" -> Math.sqrt((Double) arguments.get(0));
                case "pow" -> Math.pow((Double) arguments.get(0), (Double) arguments.get(1));
                case "abs" -> Math.abs((Double) arguments.get(0));
                case "sin" -> Math.sin((Double) arguments.get(0));
                case "cos" -> Math.cos((Double) arguments.get(0));
                case "tan" -> Math.tan((Double) arguments.get(0));
                case "round" -> (double) Math.round((Double) arguments.get(0));
                case "floor" -> Math.floor((Double) arguments.get(0));
                case "ceil" -> Math.ceil((Double) arguments.get(0));
                case "clamp" -> {
                    double val = (Double) arguments.get(0);
                    double min = (Double) arguments.get(1);
                    double max = (Double) arguments.get(2);
                    yield Math.max(min, Math.min(max, val));
                }
                case "Object" -> new java.util.HashMap<Object, Object>();
                default -> throw new RuntimeException("Unknown function '" + functionName + "'");
            };
        }

        if (callee instanceof Function function) {
            // User-defined function calls
            List<Object> arguments = new java.util.ArrayList<>();
            for (Expr arg : expr.arguments) {
                arguments.add(evaluate(arg));
            }

            return function.call(this, arguments);
        }

        throw new RuntimeException("Can only call functions.");
    }

    // ================= HELPERS =================
    private Object evaluate(Expr expr) {
        if (expr != null)
            currentLine = expr.line;
        return expr.accept(this);
    }

    private boolean toBoolean(Object obj) {
        if (obj == null)
            return false;
        if (obj instanceof Boolean b)
            return b;
        if (obj instanceof Double d)
            return d != 0;
        if (obj instanceof String s)
            return !s.isEmpty();
        return true;
    }

    private boolean isEqual(Object a, Object b) {
        if (a == null && b == null)
            return true;
        if (a == null)
            return false;
        return a.equals(b);
    }

    private String stringify(Object obj) {
        if (obj == null)
            return "null";
        if (obj instanceof Double d) {
            if (d == Math.floor(d)) {
                return String.valueOf(d.longValue());
            }
        }
        return obj.toString();
    }

    // ================= BUILT-IN FUNCTIONS =================
    public static class Function {
        private final Stmt.Func declaration;
        private final Environment closure;

        public Function(Stmt.Func declaration, Environment closure) {
            this.declaration = declaration;
            this.closure = closure;
        }

        public Object call(EnhancedInterpreter interpreter, List<Object> arguments) {
            Environment env = new Environment(closure);

            // Bind parameters
            for (int i = 0; i < declaration.params.size(); i++) {
                env.define(declaration.params.get(i), arguments.get(i));
            }

            // Execute function body
            try {
                interpreter.executeBlock(declaration.body, env);
            } catch (Return returnValue) {
                return returnValue.value;
            }

            return null;
        }
    }

    // Custom exception for return statements
    public static class Return extends RuntimeException {
        public final Object value;

        public Return(Object value) {
            super(null, null, false, false);
            this.value = value;
        }
    }
}
