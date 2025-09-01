package Servicio;

// Importa modelo de usuario y tipo de usuario
import modelo.Usuario;
import modelo.TipoUsuario;

// Importa el DAO que se conecta a la base
import persistencia.CuentaDAO;
import persistencia.CuentaDAOImpl;
import persistencia.UsuarioDAO;
import persistencia.UsuarioDAOImpl;

// Importa excepciones propias del sistema
import excepciones.*;

import java.util.List;

public class UsuarioServicioImpl implements UsuarioServicio {

    // DAO que se encarga de acceder a la tabla usuario
    private UsuarioDAO usuarioDAO;
    private CuentaDAO cuentaDAO;

    // Constructor: inicializa el DAO
    public UsuarioServicioImpl() {
        this.usuarioDAO = new UsuarioDAOImpl();
        this.cuentaDAO = new CuentaDAOImpl();
    }


    // ------------------------
    // Crear nuevo usuario
    // ------------------------
    @Override
    public void crear(Usuario usuario) throws UsuarioException {
        // Validaciones: nombre, contraseña y tipo no pueden ser nulos o vacios
        if (usuario.getNombre() == null || usuario.getNombre().isEmpty()
                || usuario.getContrasena() == null || usuario.getContrasena().isEmpty()
                || usuario.getTipo() == null) {
            throw new UsuarioException("Todos los campos del usuario deben estar completos.");
        }

        try {
            // Verifica que no exista otro usuario con el mismo nombre
            Usuario existente = usuarioDAO.buscarPorNombre(usuario.getNombre());
            if (existente != null) {
                throw new UsuarioException("Ya existe un usuario con ese nombre.");
            }

            // Si pasa la validacion, lo inserta
            usuarioDAO.insertar(usuario);

        } catch (UsuarioPersistenciaException e) {
            throw new UsuarioException("Error al crear el usuario", e);
        }
    }

    // ------------------------
    // Login: autentica usuario
    // ------------------------
    @Override
    public Usuario autenticar(String nombre, String contrasena)
            throws CuentaNoEncontradaException, UsuarioException {
        try {
            // Busca usuario con nombre y contraseña
            Usuario usuario = usuarioDAO.buscarPorNombreYContrasena(nombre, contrasena);

            // Si no se encuentra, lanza excepcion de login fallido
            if (usuario == null) {
                throw new CuentaNoEncontradaException("Usuario o contraseña incorrectos.");
            }

            return usuario;

        } catch (UsuarioPersistenciaException e) {
            throw new UsuarioException("Error al autenticar al usuario", e);
        }
    }

    // ------------------------
    // Lista usuarios por tipo (ej: ADMIN, CLIENTE)
    // ------------------------
    @Override
    public List<Usuario> obtenerUsuariosPorTipo(TipoUsuario tipo) throws UsuarioException {
        try {
            return usuarioDAO.listarPorTipo(tipo);
        } catch (UsuarioPersistenciaException e) {
            throw new UsuarioException("Error al obtener usuarios por tipo", e);
        }
    }

    // ------------------------
    // Editar usuario existente
    // ------------------------
    @Override
    public void editar(Usuario usuario) throws UsuarioException {
        // Validaciones iguales a crear
        if (usuario.getNombre() == null || usuario.getNombre().isEmpty()
                || usuario.getContrasena() == null || usuario.getContrasena().isEmpty()
                || usuario.getTipo() == null) {
            throw new UsuarioException("Todos los campos del usuario deben estar completos.");
        }

        try {
            usuarioDAO.actualizar(usuario);
        } catch (UsuarioPersistenciaException e) {
            throw new UsuarioException("Error al editar el usuario", e);
        }
    }

    // ------------------------
    // Eliminar usuario por ID
    // ------------------------
    @Override
    public void eliminar(int usuarioId) throws UsuarioException {
        try {
            cuentaDAO.eliminarTodasPorUsuario(usuarioId); //primero elimina las cuentas
            usuarioDAO.eliminar(usuarioId); // luego elimina el usuario

        } catch (CuentaPersistenciaException | UsuarioPersistenciaException e) {
            throw new UsuarioException("Error al eliminar el usuario", e);
        }
    }
}
