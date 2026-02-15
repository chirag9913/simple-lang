package ast;

import java.util.List;

public abstract class Stmt {

    public interface Visitor<R> {
        R visitVarStmt(Var stmt);

        R visitPrintStmt(Print stmt);

        R visitExpressionStmt(Expression stmt);

        R visitBlockStmt(Block stmt);

        R visitIfStmt(If stmt);

        R visitWhileStmt(While stmt);

        R visitFuncStmt(Func stmt);

        R visitReturnStmt(Return stmt);

        R visitImportStmt(Import stmt);
    }

    public int line;

    public abstract <R> R accept(Visitor<R> visitor);

    public static class Var extends Stmt {
        public final String name;
        public final Expr initializer;

        public Var(String name, Expr initializer) {
            this.name = name;
            this.initializer = initializer;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitVarStmt(this);
        }
    }

    public static class Print extends Stmt {
        public final Expr expression;

        public Print(Expr expression) {
            this.expression = expression;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitPrintStmt(this);
        }
    }

    public static class Expression extends Stmt {
        public final Expr expression;

        public Expression(Expr expression) {
            this.expression = expression;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitExpressionStmt(this);
        }
    }

    public static class Block extends Stmt {
        public final List<Stmt> statements;

        public Block(List<Stmt> statements) {
            this.statements = statements;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitBlockStmt(this);
        }
    }

    public static class If extends Stmt {
        public final Expr condition;
        public final Stmt thenBranch;
        public final Stmt elseBranch;

        public If(Expr condition, Stmt thenBranch, Stmt elseBranch) {
            this.condition = condition;
            this.thenBranch = thenBranch;
            this.elseBranch = elseBranch;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitIfStmt(this);
        }
    }

    public static class While extends Stmt {
        public final Expr condition;
        public final Stmt body;

        public While(Expr condition, Stmt body) {
            this.condition = condition;
            this.body = body;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitWhileStmt(this);
        }
    }

    public static class Func extends Stmt {
        public final String name;
        public final List<String> params;
        public final List<Stmt> body;

        public Func(String name, List<String> params, List<Stmt> body) {
            this.name = name;
            this.params = params;
            this.body = body;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitFuncStmt(this);
        }
    }

    public static class Return extends Stmt {
        public final Expr value;

        public Return(Expr value) {
            this.value = value;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitReturnStmt(this);
        }
    }

    public static class Import extends Stmt {
        public final String path;

        public Import(String path) {
            this.path = path;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitImportStmt(this);
        }
    }
}
