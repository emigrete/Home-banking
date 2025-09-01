package Servicio;

// Modelos involucrados en la transferencia
import modelo.Cuenta;
import modelo.Movimiento;
import modelo.Transferencia;

// DAOs para acceder a la base
import persistencia.CuentaDAO;
import persistencia.MovimientoDAO;
import persistencia.TransferenciaDAO;
import persistencia.CuentaDAOImpl;
import persistencia.MovimientoDAOImpl;
import persistencia.TransferenciaDAOImpl;


// Excepciones personalizadas
import excepciones.*;

import java.time.LocalDateTime;

public class TransferenciaServicioImpl implements TransferenciaServicio {
    // Interfaces DAO
    private CuentaDAO cuentaDAO;
    private TransferenciaDAO transferenciaDAO;
    private MovimientoDAO movimientoDAO;

    // Constructor
    public TransferenciaServicioImpl() {
        this.cuentaDAO = new CuentaDAOImpl();
        this.transferenciaDAO = new TransferenciaDAOImpl();
        this.movimientoDAO = new MovimientoDAOImpl();
    }


    // Metodo principal: realiza una transferencia entre dos cuentas
    @Override
    public void realizarTransferencia(int cuentaOrigenId, int cuentaDestinoId, double monto) throws CuentaException {
        // Validaciones de negocio
        if (monto <= 0) {
            throw new SaldoInvalidoException("El monto debe ser mayor a 0.");
        }

        if (cuentaOrigenId == cuentaDestinoId) {
            throw new CuentaException("No se puede transferir a la misma cuenta.");
        }

        try {
            // Busca ambas cuentas en la base
            Cuenta origen = cuentaDAO.buscarPorId(cuentaOrigenId);
            Cuenta destino = cuentaDAO.buscarPorId(cuentaDestinoId);

            if (origen == null || destino == null) {
                throw new CuentaNoEncontradaException("Una de las cuentas no existe.");
            }

            // Verifica que haya saldo suficiente
            if (origen.getSaldo() < monto) {
                throw new SaldoInvalidoException("Saldo insuficiente en la cuenta de origen.");
            }

            // Descuenta el monto de la cuenta origen y lo suma a la cuenta destino
            origen.setSaldo(origen.getSaldo() - monto);
            destino.setSaldo(destino.getSaldo() + monto);

            // Actualiza ambas cuentas en la base de datos
            cuentaDAO.actualizar(origen);
            cuentaDAO.actualizar(destino);

            // Registra la transferencia en la tabla correspondiente
            Transferencia t = new Transferencia(0, origen, destino, monto, LocalDateTime.now());
            transferenciaDAO.insertar(t);

            // Registra movimiento de debito en la cuenta origen
            Movimiento debito = new Movimiento();
            debito.setCuentaId(origen.getId());
            debito.setDescripcion("Transferencia a cuenta ID: " + cuentaDestinoId);
            debito.setMonto(-monto); // monto negativo porque es un egreso
            debito.setFecha(LocalDateTime.now());

            // Registra movimiento de credito en la cuenta destino
            Movimiento credito = new Movimiento();
            credito.setCuentaId(destino.getId());
            credito.setDescripcion("Transferencia desde cuenta ID: " + cuentaOrigenId);
            credito.setMonto(monto); // monto positivo porque es un ingreso
            credito.setFecha(LocalDateTime.now());

            // Inserta ambos movimientos
            movimientoDAO.insertar(debito);
            movimientoDAO.insertar(credito);

        } catch (CuentaPersistenciaException | CuentaException e) {
            // Muestra el error en consola para debug
            e.printStackTrace();

            // Propaga una excepcion mas generica al exterior
            throw new CuentaException("Error al realizar la transferencia", e);

        } catch (Exception e) {
            // Si ocurre un error inesperado, lo captura y encapsula
            throw new CuentaException("Error inesperado al registrar movimientos", e);
        }
    }
}
