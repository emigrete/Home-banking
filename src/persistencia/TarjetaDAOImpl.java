package persistencia;

// Importa modelo de Tarjeta y Usuario
import modelo.Tarjeta;
import modelo.Usuario;

// Importa excepcion para manejar errores de persistencia relacionados a cuentas
import excepciones.CuentaPersistenciaException;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TarjetaDAOImpl implements TarjetaDAO {

    // Inserta una nueva tarjeta en la base de datos
    @Override
    public void insertar(Tarjeta tarjeta) throws CuentaPersistenciaException {
        String sql = "INSERT INTO tarjeta (numero, disponible, saldo_a_pagar, usuario_id) VALUES (?, ?, ?, ?)";

        try (
                // Establece conexion y prepara consulta para obtener ID generado
                Connection conn = DBUtil.obtenerConexion();
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            // Asigna valores a la consulta preparada
            stmt.setString(1, tarjeta.getNumero());
            stmt.setDouble(2, tarjeta.getDisponible());
            stmt.setDouble(3, tarjeta.getSaldoAPagar());
            stmt.setInt(4, tarjeta.getUsuario().getId());

            stmt.executeUpdate(); // Ejecuta la insercion

            // Obtiene el ID generado automaticamente
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    tarjeta.setId(rs.getInt(1)); // Asigna el ID a la tarjeta
                } else {
                    throw new CuentaPersistenciaException("No se pudo obtener el ID generado para la tarjeta.");
                }
            }

        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al insertar tarjeta", e);
        }
    }

    // Lista todas las tarjetas asociadas a un usuario
    @Override
    public List<Tarjeta> listarPorUsuario(int usuarioId) throws CuentaPersistenciaException {
        List<Tarjeta> tarjetas = new ArrayList<>();
        String sql = "SELECT * FROM tarjeta WHERE usuario_id = ?";

        try (
                // Abre la conexion y prepara la consulta
                Connection conn = DBUtil.obtenerConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, usuarioId); // Establece el ID del usuario

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // Por cada fila del resultado, crea una tarjeta y la llena
                    Tarjeta t = new Tarjeta();
                    t.setId(rs.getInt("id"));
                    t.setNumero(rs.getString("numero"));
                    t.setDisponible(rs.getDouble("disponible"));
                    t.setSaldoAPagar(rs.getDouble("saldo_a_pagar"));

                    // Crea un objeto Usuario con solo el ID para asociarlo
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("usuario_id"));
                    t.setUsuario(u);

                    tarjetas.add(t); // Agrega la tarjeta a la lista
                }
            }

        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al listar tarjetas", e);
        }

        return tarjetas; // Devuelve la lista de tarjetas del usuario
    }

    // Elimina una tarjeta por su ID
    @Override
    public void eliminar(int id) throws CuentaPersistenciaException {
        String sql = "DELETE FROM tarjeta WHERE id = ?";

        try (
                Connection conn = DBUtil.obtenerConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            stmt.setInt(1, id); // Setea el ID de la tarjeta a eliminar
            stmt.executeUpdate(); // Ejecuta el delete

        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al eliminar tarjeta", e);
        }
    }

    // Actualiza una tarjeta existente
    @Override
    public void actualizar(Tarjeta tarjeta) throws CuentaPersistenciaException {
        String sql = "UPDATE tarjeta SET numero = ?, disponible = ?, saldo_a_pagar = ? WHERE id = ?";

        try (
                Connection conn = DBUtil.obtenerConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            // Asigna nuevos valores
            stmt.setString(1, tarjeta.getNumero());
            stmt.setDouble(2, tarjeta.getDisponible());
            stmt.setDouble(3, tarjeta.getSaldoAPagar());
            stmt.setInt(4, tarjeta.getId());

            stmt.executeUpdate(); // Ejecuta el update

        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al actualizar tarjeta", e);
        }
    }
}
