package persistencia;

import excepciones.TarjetaPersistenciaException;
import modelo.MovimientoTarjeta;

import java.util.List;

public interface MovimientoTarjetaDAO {

    void insertar(MovimientoTarjeta mov) throws TarjetaPersistenciaException;

    List<MovimientoTarjeta> listarPorMes(int tarjetaId, int anio, int mes) throws TarjetaPersistenciaException;

}
