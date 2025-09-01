package persistencia;

import excepciones.UsuarioPersistenciaException;
import modelo.TipoUsuario;
import modelo.Usuario;

import java.util.List;

public interface UsuarioDAO {

    void insertar(Usuario usuario) throws UsuarioPersistenciaException;

    Usuario buscarPorNombreYContrasena(String nombre, String contrasena) throws UsuarioPersistenciaException;

    Usuario buscarPorNombre(String nombre) throws UsuarioPersistenciaException;

    List<Usuario> listarPorTipo(TipoUsuario tipo) throws UsuarioPersistenciaException;

    void actualizar(Usuario usuario) throws UsuarioPersistenciaException;

    void eliminar(int id) throws UsuarioPersistenciaException;
}
