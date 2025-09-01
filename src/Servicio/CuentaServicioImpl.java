package Servicio;

// Importa modelo de cuenta y el DAO correspondiente
import modelo.Cuenta;
import persistencia.CuentaDAOImpl;
import persistencia.CuentaDAO;

// Importa excepciones personalizadas
import excepciones.*;

import java.util.List;

public class CuentaServicioImpl implements CuentaServicio {

    // DAO que se encarga de interactuar con la base de datos
    private CuentaDAO cuentaDAO;

    // Constructor: inicializa el DAO
    public CuentaServicioImpl() {
        this.cuentaDAO = new CuentaDAOImpl();
    }


    // Agrega una nueva cuenta al sistema, validando primero que el saldo sea valido
    @Override
    public void agregarCuenta(Cuenta cuenta) throws CuentaException, SaldoInvalidoException {
        // Si el saldo es negativo, lanza una excepcion especifica
        if (cuenta.getSaldo() < 0) {
            throw new SaldoInvalidoException("El saldo no puede ser negativo");
        }

        try {
            // Si la validacion paso, se intenta insertar la cuenta
            cuentaDAO.insertar(cuenta);
        } catch (CuentaPersistenciaException e) {
            // Si falla la insercion (nivel persistencia), se encapsula en una excepcion mas general
            throw new CuentaException("No se pudo agregar la cuenta", e);
        }
    }

    // Devuelve todas las cuentas asociadas a un ID de usuario
    @Override
    public List<Cuenta> obtenerCuentasDeUsuario(int usuarioId) throws CuentaException {
        try {
            return cuentaDAO.listarPorUsuario(usuarioId);
        } catch (CuentaPersistenciaException e) {
            throw new CuentaException("No se pudieron obtener las cuentas del usuario", e);
        }
    }

    // Elimina una cuenta segun su ID
    @Override
    public void eliminarCuenta(int cuentaId) throws CuentaException {
        try {
            cuentaDAO.eliminar(cuentaId);
        } catch (CuentaPersistenciaException e) {
            throw new CuentaException("No se pudo eliminar la cuenta", e);
        }
    }

    // Edita una cuenta existente (mismos checks que en agregar)
    @Override
    public void editarCuenta(Cuenta cuenta) throws CuentaException, SaldoInvalidoException {
        if (cuenta.getSaldo() < 0) {
            throw new SaldoInvalidoException("El saldo no puede ser negativo");
        }

        try {
            cuentaDAO.actualizar(cuenta);
        } catch (CuentaPersistenciaException e) {
            throw new CuentaException("No se pudo editar la cuenta", e);
        }
    }
}
