package excepciones;

public class TarjetaException extends Exception {
  public TarjetaException(String mensaje) {
    super(mensaje);
  }

  public TarjetaException(String mensaje, Throwable causa) {
    super(mensaje, causa);
  }
}

