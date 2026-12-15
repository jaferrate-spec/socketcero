package cl.duoc.socketcero.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/*
 * Centraliza los parámetros y la apertura de la conexión. Si MySQL no está
 * disponible, el error se propaga al DAO en lugar de devolver una conexión nula,
 * que solo produciría un fallo distinto y más difícil de entender.
 */
public class Conexion implements AutoCloseable {
    private final Connection cone;

    public Conexion() throws SQLException {
        String url = "jdbc:mysql://localhost:3306/socketcero";
        String user = "root";
        String pass = "";
        cone = DriverManager.getConnection(url, user, pass);
    }

    public Connection getCone() { return cone; }

    // AutoCloseable permite que try-with-resources cierre la conexión también cuando una consulta lanza una excepción.
    @Override
    public void close() throws SQLException {
        cone.close();
    }
}
