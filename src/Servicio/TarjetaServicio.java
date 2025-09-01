package Servicio;

import excepciones.TarjetaException;
import modelo.Tarjeta;

import java.util.List;

public interface TarjetaServicio {
    void agregarTarjeta(Tarjeta tarjeta) throws TarjetaException;

    List<Tarjeta> obtenerTarjetasDeUsuario(int usuarioId) throws TarjetaException;

    void editarTarjeta(Tarjeta tarjeta) throws TarjetaException;

    void eliminarTarjeta(int tarjetaId) throws TarjetaException;

}
