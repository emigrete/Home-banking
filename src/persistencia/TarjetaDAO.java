package persistencia;


import excepciones.CuentaPersistenciaException;
import modelo.Tarjeta;

import java.util.List;

public interface TarjetaDAO {

    void insertar(Tarjeta tarjeta) throws CuentaPersistenciaException;

    List<Tarjeta> listarPorUsuario(int usuarioId) throws CuentaPersistenciaException;

    void eliminar(int id) throws CuentaPersistenciaException;

    void actualizar(Tarjeta tarjeta) throws CuentaPersistenciaException;


}
