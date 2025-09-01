
package modelo;

import java.time.LocalDateTime;

public class MovimientoTarjeta {
    private int id;
    private Tarjeta tarjeta;
    private LocalDateTime fecha;
    private String descripcion;
    private double monto;

    //geters y setter

    public MovimientoTarjeta() {}
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public Tarjeta getTarjeta() {
        return tarjeta;
    }
    public void setTarjeta(Tarjeta tarjeta) {
        this.tarjeta = tarjeta;
    }
    public LocalDateTime getFecha() {
        return fecha;
    }
    public void setFecha(LocalDateTime fecha) {
        this.fecha = fecha;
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

}
