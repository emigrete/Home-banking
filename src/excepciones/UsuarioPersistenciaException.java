package excepciones;

public class UsuarioPersistenciaException extends Exception {
  public UsuarioPersistenciaException(String mensaje) {
    super(mensaje);
  }

  public UsuarioPersistenciaException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}
