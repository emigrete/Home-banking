package excepciones;

public class CuentaPersistenciaException extends Exception {
    public CuentaPersistenciaException(String mensaje) {
        super(mensaje);
    }

    public CuentaPersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}