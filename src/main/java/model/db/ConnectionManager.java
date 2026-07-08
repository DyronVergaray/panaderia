package panaderia.model.db;

/**
 * ConnectionManager.java
 * ----------------------
 * Gestiona la conexion unica a la base de datos SQL Server.
 * Implementa el patron Singleton: toda la aplicacion comparte
 * una sola instancia de Connection, evitando abrir multiples
 * conexiones innecesarias y mejorando el rendimiento.
 *
 * Si la conexion se cierra o es nula, se reconecta automaticamente
 * la proxima vez que se llame a getConnection().
 */

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {

    // Cadena de conexion con servidor, base de datos y credenciales
    private static final String URL =
            "jdbc:sqlserver://localhost:1433;"
          + "databaseName=Gestion_Pedidos;"
          + "user=javausuario;"
          + "password=Java1234;"
          + "encrypt=false;"
          + "trustServerCertificate=true;";

    // Instancia unica de la conexion (patron Singleton)
    private static Connection connection = null;

    // Constructor privado: impide instanciar esta clase desde fuera
    private ConnectionManager() {}

    /**
     * Devuelve la conexion activa a la base de datos.
     * Si no existe o fue cerrada previamente, la crea de nuevo.
     * @return Connection activa lista para ejecutar consultas
     * @throws SQLException si el driver no se encuentra o la conexion falla
     */
    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Registrar el driver JDBC de SQL Server
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                connection = DriverManager.getConnection(URL);
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver SQL Server no encontrado: " + e.getMessage());
            }
        }
        return connection;
    }

    /**
     * Cierra la conexion activa si existe.
     * Debe llamarse al cerrar la aplicacion para liberar recursos del servidor.
     */
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException ignored) {}
        }
    }
}
