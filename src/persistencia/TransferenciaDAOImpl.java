package persistencia;

// Importa los modelos necesarios
import modelo.Transferencia;
import excepciones.CuentaPersistenciaException;

import java.sql.*;

public class TransferenciaDAOImpl implements TransferenciaDAO {

    // Inserta una nueva transferencia en la base de datos
    @Override
    public void insertar(Transferencia transferencia) throws CuentaPersistenciaException {
        // Consulta SQL para insertar una transferencia
        String sql = "INSERT INTO transferencia (cuenta_origen, cuenta_destino, monto, fecha) VALUES (?, ?, ?, ?)";

        try (
                // Abre la conexion con la base de datos
                Connection conn = DBUtil.obtenerConexion();
                // Prepara la consulta y permite recuperar claves generadas (el ID de la transferencia)
                PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)
        ) {
            // Asigna valores a cada parametro de la consulta preparada
            stmt.setInt(1, transferencia.getCuentaOrigen().getId()); // ID cuenta origen
            stmt.setInt(2, transferencia.getCuentaDestino().getId()); // ID cuenta destino
            stmt.setDouble(3, transferencia.getMonto()); // Monto transferido
            stmt.setTimestamp(4, Timestamp.valueOf(transferencia.getFecha())); // Fecha de la transferencia

            // Ejecuta la consulta de insercion
            stmt.executeUpdate();

            // Intenta recuperar el ID autogenerado de la transferencia
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    transferencia.setId(rs.getInt(1)); // Asigna el ID a la transferencia en memoria
                } else {
                    // Si no se pudo recuperar el ID, lanza una excepcion personalizada
                    throw new CuentaPersistenciaException("No se pudo obtener el ID generado de la transferencia.");
                }
            }

        } catch (SQLException e) {
            // Si ocurre un error de base de datos, lo encapsula en una excepcion mas general
            throw new CuentaPersistenciaException("Error al insertar transferencia", e);
        }
    }

}
