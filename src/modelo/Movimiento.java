package modelo;

import java.time.LocalDateTime;

public class Movimiento {

    private int id;
    private int cuentaId;
    private String descripcion;
    private double monto;
    private LocalDateTime fecha;

    public Movimiento() {
    }

    public Movimiento(int id, int cuentaId, String descripcion, double monto, LocalDateTime fecha) {
        this.id = id;
        this.cuentaId = cuentaId;
        this.descripcion = descripcion;
        this.monto = monto;
        this.fecha = fecha;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCuentaId() {
        return cuentaId;
    }

    public void setCuentaId(int cuentaId) {
        this.cuentaId = cuentaId;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public double getMonto() {
        return monto;
    }

    public void setMonto(double monto) {
        this.monto = monto;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }

    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
    }
}
