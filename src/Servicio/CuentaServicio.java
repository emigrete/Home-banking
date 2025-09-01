package Servicio;

import excepciones.CuentaException;
import excepciones.SaldoInvalidoException;
import modelo.Cuenta;

import java.util.List;

public interface CuentaServicio {

    void agregarCuenta(Cuenta cuenta) throws CuentaException, SaldoInvalidoException;

    List<Cuenta> obtenerCuentasDeUsuario(int usuarioId) throws CuentaException;

    void eliminarCuenta(int cuentaId) throws CuentaException;

    void editarCuenta(Cuenta cuenta) throws CuentaException, SaldoInvalidoException;


}
