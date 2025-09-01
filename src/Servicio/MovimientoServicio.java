package Servicio;

import excepciones.CuentaException;
import modelo.Movimiento;
import persistencia.MovimientoDAOImpl;

import java.util.List;

public interface MovimientoServicio {

    List<Movimiento> obtenerMovimientos(int cuentaId) throws CuentaException;
}
