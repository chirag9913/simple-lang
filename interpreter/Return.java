package interpreter;

public class Return extends RuntimeException {
    public final Object value;

    public Return(Object value) {
        super(null, null, false, false); // disable stacktrace
        this.value = value;
    }
}
