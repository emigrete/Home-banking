package persistencia;

import modelo.MovimientoTarjeta;
import modelo.Tarjeta;
import excepciones.TarjetaPersistenciaException;

import java.sql.*;

import java.util.ArrayList;
import java.util.List;

public class MovimientoTarjetaDAOImpl implements MovimientoTarjetaDAO {

    public MovimientoTarjetaDAOImpl() {

    }

    // Inserta un movimiento de tarjeta en la base de datos
    public void insertar(MovimientoTarjeta mov) throws TarjetaPersistenciaException {
        String sql = "INSERT INTO movimiento_tarjeta (tarjeta_id, fecha, descripcion, monto) VALUES (?, ?, ?, ?)";

        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, mov.getTarjeta().getId());
            stmt.setTimestamp(2, Timestamp.valueOf(mov.getFecha()));
            stmt.setString(3, mov.getDescripcion());
            stmt.setDouble(4, mov.getMonto());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new TarjetaPersistenciaException("Error al registrar movimiento", e);
        }
    }

    // Lista los movimientos de una tarjeta filtrando por mes y año
    public List<MovimientoTarjeta> listarPorMes(int tarjetaId, int anio, int mes) throws TarjetaPersistenciaException {
        List<MovimientoTarjeta> movimientos = new ArrayList<>();
        String sql = "SELECT * FROM movimiento_tarjeta WHERE tarjeta_id = ? AND YEAR(fecha) = ? AND MONTH(fecha) = ?";

        try (Connection conn = DBUtil.obtenerConexion();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, tarjetaId);
            stmt.setInt(2, anio);
            stmt.setInt(3, mes);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    MovimientoTarjeta mov = new MovimientoTarjeta();
                    mov.setId(rs.getInt("id"));
                    mov.setDescripcion(rs.getString("descripcion"));
                    mov.setMonto(rs.getDouble("monto"));
                    mov.setFecha(rs.getTimestamp("fecha").toLocalDateTime());

                    Tarjeta tarjeta = new Tarjeta();
                    tarjeta.setId(rs.getInt("tarjeta_id"));
                    mov.setTarjeta(tarjeta);

                    movimientos.add(mov);
                }
            }

        } catch (SQLException e) {
            throw new TarjetaPersistenciaException("Error al obtener movimientos por mes", e);
        }

        return movimientos;
    }
}
