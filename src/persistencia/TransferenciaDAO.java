package persistencia;

import excepciones.CuentaPersistenciaException;
import modelo.Transferencia;

public interface TransferenciaDAO {

    void insertar(Transferencia transferencia) throws CuentaPersistenciaException;

}
