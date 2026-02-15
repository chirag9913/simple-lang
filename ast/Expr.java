package ast;

public abstract class Expr {

    public interface Visitor<R> {
        R visitBinaryExpr(Binary expr);

        R visitLiteralExpr(Literal expr);

        R visitVariableExpr(Variable expr);

        R visitCallExpr(Call expr);

        R visitBooleanLiteralExpr(BooleanLiteral expr);

        R visitUnaryExpr(Unary expr);

        R visitLogicalExpr(Logical expr);

        R visitArrayExpr(Array expr);

        R visitGetExpr(Get expr);

        R visitSliceExpr(Slice expr);

        R visitMapExpr(Dictionary expr);

        R visitArrayComprehensionExpr(ArrayComprehension expr);
    }

    public int line;

    public abstract <R> R accept(Visitor<R> visitor);

    public static class Binary extends Expr {
        public final Expr left;
        public final String operator;
        public final Expr right;

        public Binary(Expr left, String operator, Expr right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitBinaryExpr(this);
        }
    }

    public static class Literal extends Expr {
        public final Object value;

        public Literal(Object value) {
            this.value = value;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitLiteralExpr(this);
        }
    }

    public static class BooleanLiteral extends Expr {
        public final boolean value;

        public BooleanLiteral(boolean value) {
            this.value = value;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitBooleanLiteralExpr(this);
        }
    }

    public static class Variable extends Expr {
        public final String name;

        public Variable(String name) {
            this.name = name;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitVariableExpr(this);
        }
    }

    public static class Call extends Expr {
        public final Expr callee;
        public final java.util.List<Expr> arguments;

        public Call(Expr callee, java.util.List<Expr> arguments) {
            this.callee = callee;
            this.arguments = arguments;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitCallExpr(this);
        }
    }

    public static class Unary extends Expr {
        public final String operator;
        public final Expr right;

        public Unary(String operator, Expr right) {
            this.operator = operator;
            this.right = right;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitUnaryExpr(this);
        }
    }

    public static class Logical extends Expr {
        public final Expr left;
        public final String operator;
        public final Expr right;

        public Logical(Expr left, String operator, Expr right) {
            this.left = left;
            this.operator = operator;
            this.right = right;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitLogicalExpr(this);
        }
    }

    public static class Array extends Expr {
        public final java.util.List<Expr> elements;

        public Array(java.util.List<Expr> elements) {
            this.elements = elements;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitArrayExpr(this);
        }
    }

    public static class Get extends Expr {
        public final Expr object;
        public final Expr index;

        public Get(Expr object, Expr index) {
            this.object = object;
            this.index = index;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitGetExpr(this);
        }
    }

    public static class Slice extends Expr {
        public final Expr object;
        public final Expr start;
        public final Expr end;

        public Slice(Expr object, Expr start, Expr end) {
            this.object = object;
            this.start = start;
            this.end = end;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitSliceExpr(this);
        }
    }

    public static class Dictionary extends Expr {
        public final java.util.Map<Expr, Expr> entries;

        public Dictionary(java.util.Map<Expr, Expr> entries) {
            this.entries = entries;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitMapExpr(this);
        }
    }

    public static class ArrayComprehension extends Expr {
        public final Expr result;
        public final String varName;
        public final Expr iterable;

        public ArrayComprehension(Expr result, String varName, Expr iterable) {
            this.result = result;
            this.varName = varName;
            this.iterable = iterable;
        }

        public <R> R accept(Visitor<R> visitor) {
            return visitor.visitArrayComprehensionExpr(this);
        }
    }
}
