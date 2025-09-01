package modelo;

public class Usuario {
    private int id;
    private String nombre;
    private String contrasena;
    private TipoUsuario tipo; // ADMIN o CLIENTE

    public Usuario() {}

    public Usuario(int id, String nombre, String contrasena, TipoUsuario tipo) {
        this.id = id;
        this.nombre = nombre;
        this.contrasena = contrasena;
        this.tipo = tipo;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public TipoUsuario getTipo() {
        return tipo;
    }

    public void setTipo(TipoUsuario tipo) {
        this.tipo = tipo;
    }

    public String toString() {
        return nombre;
    }
}
