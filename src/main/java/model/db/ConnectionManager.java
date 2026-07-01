package panaderia.model.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConnectionManager {

    private static final String URL =
            "jdbc:sqlserver://localhost:1433;"
          + "databaseName=Gestion_Pedidos;"
          + "user=javausuario;"
          + "password=Java1234;"
          + "encrypt=false;"
          + "trustServerCertificate=true;";

    private static Connection connection = null;

    private ConnectionManager() {}

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
                connection = DriverManager.getConnection(URL);
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver SQL Server no encontrado: " + e.getMessage());
            }
        }
        return connection;
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
            } catch (SQLException ignored) {}
        }
    }
}
