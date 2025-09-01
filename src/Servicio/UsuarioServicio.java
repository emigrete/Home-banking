package Servicio;

import excepciones.CuentaNoEncontradaException;
import excepciones.UsuarioException;
import modelo.TipoUsuario;
import modelo.Usuario;

import java.util.List;

public interface UsuarioServicio {

    void crear(Usuario usuario) throws UsuarioException;

    List<Usuario> obtenerUsuariosPorTipo(TipoUsuario tipo) throws UsuarioException;

    void editar(Usuario usuario) throws UsuarioException;

    Usuario autenticar(String nombre, String contrasena) throws CuentaNoEncontradaException, UsuarioException;

    void eliminar(int usuarioId) throws UsuarioException;
}
