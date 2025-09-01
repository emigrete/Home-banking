package persistencia;

import modelo.Usuario;
import modelo.TipoUsuario;
import excepciones.UsuarioPersistenciaException;

import java.sql.*;
import java.util.*;

public class UsuarioDAOImpl extends AbstractDAO implements UsuarioDAO {

    // Inserta un nuevo usuario en la base de datos
    @Override
    public void insertar(Usuario usuario) throws UsuarioPersistenciaException {
        String sql = "INSERT INTO usuario (nombre, contrasena, tipo) VALUES (?, ?, ?)";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = obtenerConexion();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getContrasena());
            stmt.setString(3, usuario.getTipo().name());

            int id = ejecutarInsert(stmt);
            usuario.setId(id);

        } catch (SQLException e) {
            throw new UsuarioPersistenciaException("Error al insertar usuario", e);
        } finally {
            cerrar(conn, stmt, null);
        }
    }

    // Busca un usuario por nombre y contrasena
    @Override
    public Usuario buscarPorNombreYContrasena(String nombre, String contrasena) throws UsuarioPersistenciaException {
        String sql = "SELECT * FROM usuario WHERE nombre = ? AND contrasena = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = obtenerConexion();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, nombre);
            stmt.setString(2, contrasena);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return crearUsuarioDesdeResultSet(rs);
            }
            return null;

        } catch (SQLException e) {
            throw new UsuarioPersistenciaException("Error al buscar usuario", e);
        } finally {
            cerrar(conn, stmt, rs);
        }
    }

    // Busca un usuario por nombre
    @Override
    public Usuario buscarPorNombre(String nombre) throws UsuarioPersistenciaException {
        String sql = "SELECT * FROM usuario WHERE nombre = ?";
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = obtenerConexion();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, nombre);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return crearUsuarioDesdeResultSet(rs);
            }
            return null;

        } catch (SQLException e) {
            throw new UsuarioPersistenciaException("Error al buscar usuario por nombre", e);
        } finally {
            cerrar(conn, stmt, rs);
        }
    }

    // Lista todos los usuarios segun el tipo (ADMIN o CLIENTE)
    @Override
    public List<Usuario> listarPorTipo(TipoUsuario tipo) throws UsuarioPersistenciaException {
        String sql = "SELECT * FROM usuario WHERE tipo = ?";
        List<Usuario> lista = new ArrayList<>();
        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = obtenerConexion();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, tipo.name());
            rs = stmt.executeQuery();

            while (rs.next()) {
                lista.add(crearUsuarioDesdeResultSet(rs));
            }
            return lista;

        } catch (SQLException e) {
            throw new UsuarioPersistenciaException("Error al listar usuarios por tipo", e);
        } finally {
            cerrar(conn, stmt, rs);
        }
    }

    // Actualiza los datos de un usuario existente
    @Override
    public void actualizar(Usuario usuario) throws UsuarioPersistenciaException {
        String sql = "UPDATE usuario SET nombre = ?, contrasena = ?, tipo = ? WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = obtenerConexion();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, usuario.getNombre());
            stmt.setString(2, usuario.getContrasena());
            stmt.setString(3, usuario.getTipo().name());
            stmt.setInt(4, usuario.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new UsuarioPersistenciaException("Error al actualizar el usuario", e);
        } finally {
            cerrar(conn, stmt, null);
        }
    }

    // Elimina un usuario y sus datos relacionados (tarjetas y cuentas)
    @Override
    public void eliminar(int id) throws UsuarioPersistenciaException {
        String sqlTarjetas = "DELETE FROM tarjeta WHERE usuario_id = ?";
        String sqlCuentas = "DELETE FROM cuenta WHERE usuario_id = ?";
        String sqlUsuario = "DELETE FROM usuario WHERE id = ?";
        Connection conn = null;
        PreparedStatement stmtTarjetas = null;
        PreparedStatement stmtCuentas = null;
        PreparedStatement stmtUsuario = null;

        try {
            conn = obtenerConexion();
            conn.setAutoCommit(false); // Inicia transaccion

            stmtTarjetas = conn.prepareStatement(sqlTarjetas);
            stmtCuentas = conn.prepareStatement(sqlCuentas);
            stmtUsuario = conn.prepareStatement(sqlUsuario);

            stmtTarjetas.setInt(1, id);
            stmtCuentas.setInt(1, id);
            stmtUsuario.setInt(1, id);

            stmtTarjetas.executeUpdate();
            stmtCuentas.executeUpdate();
            stmtUsuario.executeUpdate();

            conn.commit(); // Confirma la transaccion

        } catch (SQLException e) {
            try { if (conn != null) conn.rollback(); } catch (SQLException ignored) {}
            throw new UsuarioPersistenciaException("Error al eliminar usuario y sus datos", e);
        } finally {
            try { if (conn != null) conn.setAutoCommit(true); } catch (SQLException ignored) {}
            cerrar(null, stmtTarjetas, null);
            cerrar(null, stmtCuentas, null);
            cerrar(conn, stmtUsuario, null);
        }
    }

    // Metodo auxiliar para crear un objeto Usuario a partir de un ResultSet
    private Usuario crearUsuarioDesdeResultSet(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("id"));
        usuario.setNombre(rs.getString("nombre"));
        usuario.setContrasena(rs.getString("contrasena"));
        usuario.setTipo(TipoUsuario.valueOf(rs.getString("tipo")));
        return usuario;
    }
}
