package persistencia;

import modelo.Movimiento;
import excepciones.*;

import java.util.List;


public interface MovimientoDAO {

    List<Movimiento> listarPorCuenta(int cuentaId) throws CuentaPersistenciaException;

    void insertar(Movimiento movimiento) throws CuentaPersistenciaException;

}
