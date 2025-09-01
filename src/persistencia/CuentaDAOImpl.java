package persistencia;

// Importa las clases del modelo necesarias
import modelo.Cuenta;
import modelo.TipoCuenta;
import modelo.Usuario;

import java.sql.*; // JDBC para la conexion a la base de datos
import java.util.ArrayList;
import java.util.List;

import excepciones.*; // Importa excepciones personalizadas

public class CuentaDAOImpl implements CuentaDAO {


    // Inserta una cuenta nueva en la base de datos
    @Override
    public void insertar(Cuenta cuenta) throws CuentaPersistenciaException {
        String sql = "INSERT INTO cuenta (alias, tipo, saldo, cbu, usuario_id) VALUES (?, ?, ?, ?, ?)";

        // Usa try-with-resources para cerrar automaticamente conexion y statement
        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Asigna los valores a cada campo de la consulta preparada
            stmt.setString(1, cuenta.getAlias());
            stmt.setString(2, cuenta.getTipoCuenta().toString());
            stmt.setDouble(3, cuenta.getSaldo());
            stmt.setString(4, cuenta.getCbu());
            stmt.setInt(5, cuenta.getUsuario().getId());

            // Ejecuta el insert
            stmt.executeUpdate();

            // Recupera el ID generado automaticamente por la base de datos
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    cuenta.setId(generatedKeys.getInt(1)); // Asigna el ID a la cuenta
                } else {
                    throw new CuentaPersistenciaException("No se pudo obtener el ID generado para la cuenta.");
                }
            }
        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al insertar cuenta", e);
        }
    }

    // Elimina una cuenta segun su ID
    @Override
    public void eliminar(int id) throws CuentaPersistenciaException {
        String sql = "DELETE FROM cuenta WHERE id = ?";

        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id); // Establece el ID en la consulta
            stmt.executeUpdate(); // Ejecuta la eliminacion
        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al eliminar cuenta", e);
        }
    }

    // elimina todas las cuentas que tiene un usuario, --> Necesario para borrar un USUARIO
    @Override
    public void eliminarTodasPorUsuario(int usuarioId) throws CuentaPersistenciaException {
        String sql = "DELETE FROM cuenta WHERE usuario_id = ?";

        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId);  // Establece el ID del usuario
            stmt.executeUpdate();       // Ejecuta el DELETE

        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al eliminar todas las cuentas del usuario", e);
        }
    }


    // Devuelve una lista de cuentas asociadas a un ID de usuario
    @Override
    public List<Cuenta> listarPorUsuario(int usuarioId) throws CuentaPersistenciaException {
        List<Cuenta> cuentas = new ArrayList<>();
        String sql = "SELECT * FROM cuenta WHERE usuario_id = ?";

        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, usuarioId); // Establece el ID del usuario

            // Ejecuta la consulta
            try (ResultSet rs = stmt.executeQuery()) {
                // Por cada resultado, mapea la cuenta y la agrega a la lista
                while (rs.next()) {
                    cuentas.add(mapearCuenta(rs));
                }
            }
        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al listar cuentas por usuario", e);
        }

        return cuentas;
    }

    // Busca una cuenta segun su ID
    @Override
    public Cuenta buscarPorId(int id) throws CuentaPersistenciaException {
        String sql = "SELECT * FROM cuenta WHERE id = ?";

        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id); // Establece el ID a buscar

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCuenta(rs); // Si hay resultado, lo convierte a objeto Cuenta
                }
            }
        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al buscar cuenta por ID", e);
        }

        return null; // Si no se encuentra la cuenta, devuelve null
    }

    // Metodo privado que transforma un ResultSet a un objeto Cuenta
    private Cuenta mapearCuenta(ResultSet rs) throws SQLException {
        Cuenta cuenta = new Cuenta();
        cuenta.setId(rs.getInt("id"));
        cuenta.setAlias(rs.getString("alias"));
        cuenta.setTipoCuenta(TipoCuenta.valueOf(rs.getString("tipo"))); // Convierte string a enum
        cuenta.setSaldo(rs.getDouble("saldo"));
        cuenta.setCbu(rs.getString("cbu"));

        // Crea un usuario con solo el ID seteado (suficiente para asociar la cuenta)
        Usuario usuario = new Usuario();
        usuario.setId(rs.getInt("usuario_id"));
        cuenta.setUsuario(usuario);

        return cuenta;
    }

    // Actualiza una cuenta existente segun su ID
    @Override
    public void actualizar(Cuenta cuenta) throws CuentaPersistenciaException {
        String sql = "UPDATE cuenta SET alias=?, tipo=?, saldo=?, cbu=? WHERE id=?";

        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Asigna los nuevos valores
            stmt.setString(1, cuenta.getAlias());
            stmt.setString(2, cuenta.getTipoCuenta().toString());
            stmt.setDouble(3, cuenta.getSaldo());
            stmt.setString(4, cuenta.getCbu());
            stmt.setInt(5, cuenta.getId());

            stmt.executeUpdate(); // Ejecuta el update
        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al actualizar cuenta", e);
        }
    }
}
