package excepciones;

public class CuentaException extends Exception {

    public CuentaException(String message) {
        super(message);
    }

    public CuentaException(String message, Throwable cause) {
        super(message, cause);
    }
}
