package modelo;

public class Cuenta {
    private int id;
    private String alias;
    private TipoCuenta tipoCuenta;
    private double saldo;
    private String cbu;
    private Usuario usuario;

    public Cuenta() {}

    public Cuenta(int id, String alias, TipoCuenta tipoCuenta, double saldo, String cbu, Usuario usuario) {
        this.id = id;
        this.alias = alias;
        this.tipoCuenta = tipoCuenta;
        this.saldo = saldo;
        this.cbu = cbu;
        this.usuario = usuario;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getAlias() {
        return alias;
    }

    public void setAlias(String alias) {
        this.alias = alias;
    }

    public TipoCuenta getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(TipoCuenta tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public String getCbu() {
        return cbu;
    }

    public void setCbu(String cbu) {
        this.cbu = cbu;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
