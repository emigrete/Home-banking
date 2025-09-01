package Servicio;

// Importa excepciones propias del dominio
import excepciones.CuentaException;
import excepciones.CuentaPersistenciaException;

// Importa el modelo Movimiento y el DAO correspondiente
import modelo.Movimiento;
import persistencia.MovimientoDAO;
import persistencia.MovimientoDAOImpl;

import java.util.List;

public class MovimientoServicioImpl implements MovimientoServicio {

    // Instancia del DAO que interactua con la base de datos
    private MovimientoDAO movimientoDAO;

    //contructor
    public MovimientoServicioImpl() {
        this.movimientoDAO = new MovimientoDAOImpl();
    }

    // Devuelve la lista de movimientos de una cuenta segun su ID
    @Override
    public List<Movimiento> obtenerMovimientos(int cuentaId) throws CuentaException {
        try {
            // Llama al DAO para obtener los movimientos desde la base
            return movimientoDAO.listarPorCuenta(cuentaId);
        } catch (CuentaPersistenciaException e) {
            // En caso de error en la base, lanza una excepcion del dominio
            throw new CuentaException("No se pudieron obtener los movimientos", e);
        }
    }
}
