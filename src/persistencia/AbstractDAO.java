package persistencia;

import java.sql.*;

public abstract class AbstractDAO {

    // Metodo para obtener una conexion desde DBUtil
    protected Connection obtenerConexion() throws SQLException {
        return DBUtil.obtenerConexion();
    }

    // Metodo para cerrar recursos de manera segura
    protected void cerrar(Connection conn, PreparedStatement stmt, ResultSet rs) {
        try {
            if (rs != null) rs.close(); }
        catch (Exception ignored) {} // simplemente decorativo, el objetivo es cerrar toddo sin interrupit otra excepcion mas importante que pude ocurrir
        try {
            if (stmt != null) stmt.close(); }
        catch (Exception ignored) {}
        try {
            if (conn != null) conn.close(); }
        catch (Exception ignored) {}
    }

    // Metodo para ejecutar un insert y obtener el ID generado automaticamente
    protected int ejecutarInsert(PreparedStatement stmt) throws SQLException {
        stmt.executeUpdate();
        try (ResultSet rs = stmt.getGeneratedKeys()) {
            if (rs.next()) return rs.getInt(1);
            else throw new SQLException("No se pudo obtener el ID generado.");
        }
    }
}
