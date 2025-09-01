package persistencia;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {

    private static final String URL = "jdbc:h2:file:C:/Users/teodoro/Desktop/Home-banking/new_file;AUTO_SERVER=TRUE";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection obtenerConexion() throws SQLException {
        try {
            Class.forName("org.h2.Driver"); // esto carga el driver a mano si no se registra solo
        } catch (ClassNotFoundException e) {
            throw new SQLException("No se encontro el driver de H2", e);
        }

        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}

