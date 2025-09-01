package persistencia;

// Importa excepcion personalizada para manejo de errores de cuenta
import excepciones.CuentaPersistenciaException;

// Importa el modelo Movimiento que representa una operacion bancaria
import modelo.Movimiento;

import java.sql.*; // JDBC para la base de datos
import java.util.ArrayList;
import java.util.List;

public class MovimientoDAOImpl implements MovimientoDAO {

    // Devuelve una lista de movimientos asociados a una cuenta, ordenados por fecha descendente
    @Override
    public List<Movimiento> listarPorCuenta(int cuentaId) throws CuentaPersistenciaException {
        List<Movimiento> lista = new ArrayList<>(); // Lista que se va a llenar con los resultados
        String sql = "SELECT * FROM movimiento WHERE cuenta_id = ? ORDER BY fecha DESC";

        try (
                // Obtiene conexion desde utilidad (DBUtil)
                Connection conn = DBUtil.obtenerConexion();
                // Prepara la consulta SQL con parametro
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            // Setea el ID de la cuenta que se quiere consultar
            stmt.setInt(1, cuentaId);

            // Ejecuta la consulta y procesa los resultados
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    // Crea un nuevo objeto Movimiento y lo llena con los datos del resultado
                    Movimiento mov = new Movimiento();
                    mov.setId(rs.getInt("id"));
                    mov.setCuentaId(rs.getInt("cuenta_id"));
                    mov.setDescripcion(rs.getString("descripcion"));
                    mov.setMonto(rs.getDouble("monto"));
                    // Convierte Timestamp a LocalDateTime para trabajar con fechas modernas
                    mov.setFecha(rs.getTimestamp("fecha").toLocalDateTime());

                    lista.add(mov); // Agrega el movimiento a la lista
                }
            }

        } catch (SQLException e) {
            // Si hay error de SQL, lanza una excepcion mas abstracta
            throw new CuentaPersistenciaException("Error al obtener movimientos de la cuenta", e);
        }

        return lista; // Devuelve la lista con los movimientos encontrados
    }

    // Inserta un nuevo movimiento en la base de datos
    @Override
    public void insertar(Movimiento movimiento) throws CuentaPersistenciaException {
        String sql = "INSERT INTO movimiento (cuenta_id, descripcion, monto, fecha) VALUES (?, ?, ?, ?)";

        try (
                // Abre conexion y prepara consulta
                Connection conn = DBUtil.obtenerConexion();
                PreparedStatement stmt = conn.prepareStatement(sql)
        ) {
            // Asigna los parametros a la consulta
            stmt.setInt(1, movimiento.getCuentaId());
            stmt.setString(2, movimiento.getDescripcion());
            stmt.setDouble(3, movimiento.getMonto());
            // Convierte LocalDateTime a Timestamp para guardarlo en la base
            stmt.setTimestamp(4, Timestamp.valueOf(movimiento.getFecha()));

            // Ejecuta la insercion
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new CuentaPersistenciaException("Error al insertar movimiento", e);
        }
    }
}
