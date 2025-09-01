// archivo: persistencia/CuentaDAO.java
package persistencia;

import modelo.Cuenta;
import excepciones.CuentaPersistenciaException;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

public interface CuentaDAO {

    void insertar(Cuenta cuenta) throws CuentaPersistenciaException;

    void eliminar(int id) throws CuentaPersistenciaException;

    void eliminarTodasPorUsuario(int usuarioId) throws CuentaPersistenciaException;

    void actualizar(Cuenta cuenta) throws CuentaPersistenciaException;

    Cuenta buscarPorId(int id) throws CuentaPersistenciaException;

    List<Cuenta> listarPorUsuario(int usuarioId) throws CuentaPersistenciaException;
}
