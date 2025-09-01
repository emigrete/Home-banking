package Servicio;

import excepciones.CuentaException;

public interface TransferenciaServicio {
    void realizarTransferencia(int cuentaOrigenId, int cuentaDestinoId, double monto) throws CuentaException;

}
