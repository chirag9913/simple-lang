package interpreter;

import ast.Stmt;
import runtime.Environment;

import java.util.List;

public class Function {
    private final Stmt.Func declaration;
    private final Environment closure;

    public Function(Stmt.Func declaration, Environment closure) {
        this.declaration = declaration;
        this.closure = closure;
    }

    public Object call(Interpreter interpreter, List<Object> arguments) {
        Environment env = new Environment(closure);

        for (int i = 0; i < declaration.params.size(); i++) {
            env.define(declaration.params.get(i), arguments.get(i));
        }

        try {
            interpreter.executeBlock(declaration.body, env);
        } catch (Return returnValue) {
            return returnValue.value;
        }

        return null;
    }
}
