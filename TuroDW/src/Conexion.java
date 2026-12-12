import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Conexion {

    private static final String URL =
            "jdbc:postgresql://localhost:5432/proyecto_db2";

    private static final String USUARIO = "postgres";

    public static Connection conectar(String clave)
            throws SQLException {

        return DriverManager.getConnection(
                URL, USUARIO, clave);
    }
}