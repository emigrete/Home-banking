package Servicio;

// Importa excepciones del dominio
import excepciones.TarjetaException;
import excepciones.CuentaPersistenciaException;

// Importa modelo y DAO de tarjeta
import modelo.Tarjeta;
import persistencia.TarjetaDAOImpl;

import persistencia.TarjetaDAO;

import java.util.List;

public class TarjetaServicioImpl implements TarjetaServicio {

    // DAO encargado de acceder a la base de datos
    private TarjetaDAO tarjetaDAO;

    // Constructor: inicializa el DAO
    public TarjetaServicioImpl() {
        this.tarjetaDAO = new TarjetaDAOImpl();
    }

    // Agrega una nueva tarjeta validando los datos
    @Override
    public void agregarTarjeta(Tarjeta tarjeta) throws TarjetaException {
        // Validacion: ni el disponible ni el saldo a pagar pueden ser negativos
        if (tarjeta.getDisponible() < 0 || tarjeta.getSaldoAPagar() < 0) {
            throw new TarjetaException("El disponible y el saldo a pagar no pueden ser negativos.");
        }

        try {
            // Intenta insertar la tarjeta usando el DAO
            tarjetaDAO.insertar(tarjeta);
        } catch (CuentaPersistenciaException e) {
            // Si falla el acceso a la base, lanza una excepcion del dominio
            throw new TarjetaException("No se pudo agregar la tarjeta", e);
        }
    }

    // Devuelve todas las tarjetas de un usuario
    @Override
    public List<Tarjeta> obtenerTarjetasDeUsuario(int usuarioId) throws TarjetaException {
        try {
            // Llama al DAO para obtener las tarjetas asociadas al ID de usuario
            return tarjetaDAO.listarPorUsuario(usuarioId);
        } catch (CuentaPersistenciaException e) {
            throw new TarjetaException("Error al obtener las tarjetas del usuario", e);
        }
    }

    // Edita una tarjeta existente (opcional)
    @Override
    public void editarTarjeta(Tarjeta tarjeta) throws TarjetaException {
        // Misma validacion que al agregar
        if (tarjeta.getDisponible() < 0 || tarjeta.getSaldoAPagar() < 0) {
            throw new TarjetaException("El disponible y el saldo a pagar no pueden ser negativos.");
        }

        try {
            tarjetaDAO.actualizar(tarjeta);
        } catch (CuentaPersistenciaException e) {
            throw new TarjetaException("No se pudo actualizar la tarjeta", e);
        }
    }

    // Elimina una tarjeta por ID (opcional)
    @Override
    public void eliminarTarjeta(int tarjetaId) throws TarjetaException {
        try {
            tarjetaDAO.eliminar(tarjetaId);
        } catch (CuentaPersistenciaException e) {
            throw new TarjetaException("No se pudo eliminar la tarjeta", e);
        }
    }
}
