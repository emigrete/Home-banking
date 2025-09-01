package modelo;


public class Tarjeta {
    private int id;
    private String numero;
    private double disponible;
    private double saldoAPagar;
    private Usuario usuario;


    // Getters y setters
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }
    public String getNumero() {
        return numero;
    }
    public void setNumero(String numero) {
        this.numero = numero;
    }
    public double getDisponible() {
        return disponible;
    }
    public void setDisponible(double disponible) {
        this.disponible = disponible;
    }
    public double getSaldoAPagar() {
        return saldoAPagar;
    }
    public void setSaldoAPagar(double saldoAPagar) {
        this.saldoAPagar = saldoAPagar;
    }
    public Usuario getUsuario() {
        return usuario;
    }
    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Tarjeta(int id, String numero, double disponible, double saldoAPagar, Usuario usuario) {
        this.id = id;
        this.numero = numero;
        this.disponible = disponible;
        this.saldoAPagar = saldoAPagar;
        this.usuario = usuario;
    }

    public Tarjeta() {

    }
    @Override
    public String toString() {
        return "Tarjeta " + numero;
    }



}

