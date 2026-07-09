package panaderia.model.db;

/**
 * MongoConnectionManager.java
 * ---------------------------
 * Gestiona la conexion unica a MongoDB (base de datos "formulario_panaderia",
 * usada por el formulario de Google Forms de calificacion de pedidos).
 * Implementa el patron Singleton, igual que ConnectionManager para SQL Server:
 * toda la aplicacion comparte un solo MongoClient.
 *
 * Conexion local (sin Node.js ni ngrok): apunta directamente a la instancia
 * de MongoDB corriendo en localhost:27017.
 */

import com.mongodb.client.MongoClient;
import com.mongodb.client.MongoClients;
import com.mongodb.client.MongoDatabase;

public class MongoConnectionManager {

    // Cadena de conexion a la instancia local de MongoDB
    private static final String URI     = "mongodb://localhost:27017";
    private static final String DB_NAME = "formulario_panaderia";

    // Instancia unica del cliente (patron Singleton)
    private static MongoClient client = null;

    // Constructor privado: impide instanciar esta clase desde fuera
    private MongoConnectionManager() {}

    /**
     * Devuelve la base de datos "formulario_panaderia" lista para usar.
     * Si el cliente no existe todavia, lo crea.
     * @return MongoDatabase activa
     */
    public static synchronized MongoDatabase getDatabase() {
        if (client == null) {
            client = MongoClients.create(URI);
        }
        return client.getDatabase(DB_NAME);
    }

    /**
     * Cierra la conexion activa si existe.
     * Debe llamarse al cerrar la aplicacion para liberar recursos.
     */
    public static synchronized void closeConnection() {
        if (client != null) {
            client.close();
            client = null;
        }
    }
}
