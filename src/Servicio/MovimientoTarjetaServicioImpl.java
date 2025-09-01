package Servicio;

import modelo.MovimientoTarjeta;
import persistencia.MovimientoTarjetaDAOImpl;
import persistencia.MovimientoTarjetaDAO;
import excepciones.TarjetaException;
import excepciones.TarjetaPersistenciaException;

import java.util.List;

public class MovimientoTarjetaServicioImpl implements MovimientoTarjetaServicio {

    private MovimientoTarjetaDAO movimientoTarjetaDAO = new MovimientoTarjetaDAOImpl();

    @Override
    public void registrarMovimiento(MovimientoTarjeta mov) throws TarjetaException {
        try {
            movimientoTarjetaDAO.insertar(mov);
        } catch (TarjetaPersistenciaException e) {
            throw new TarjetaException("Error al registrar movimiento de tarjeta", e);
        }
    }

    @Override
    public List<MovimientoTarjeta> obtenerMovimientosDeTarjetaPorMes(int tarjetaId, int anio, int mes) throws TarjetaException {
        try {
            return movimientoTarjetaDAO.listarPorMes(tarjetaId, anio, mes);
        } catch (TarjetaPersistenciaException e) {
            throw new TarjetaException("Error al listar movimientos de tarjeta", e);
        }
    }
}
