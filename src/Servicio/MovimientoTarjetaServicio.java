package Servicio;

import modelo.MovimientoTarjeta;
import excepciones.TarjetaException;

import java.util.List;

public interface MovimientoTarjetaServicio {
    void registrarMovimiento(MovimientoTarjeta mov) throws TarjetaException;

    List<MovimientoTarjeta> obtenerMovimientosDeTarjetaPorMes(int tarjetaId, int anio, int mes) throws TarjetaException;
}
