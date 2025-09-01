package excepciones;

public class TarjetaPersistenciaException extends Exception {
    public TarjetaPersistenciaException(String message) {

      super(message);
    }
    public TarjetaPersistenciaException(String message, Throwable cause) {
      super(message, cause);
    }

}
