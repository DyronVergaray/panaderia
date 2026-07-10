package panaderia.model.dao;

/**
 * EncuestaMongoDAO.java
 * ---------------------
 * Objeto de Acceso a Datos para la coleccion "respuestas" de MongoDB
 * (base "formulario_panaderia"), que contiene las respuestas del
 * formulario de calificacion de pedidos (Google Forms).
 *
 * Los nombres de los campos son literalmente las preguntas del formulario
 * (tal como fueron guardadas por el Apps Script), por eso se centralizan
 * aqui como constantes: si el formulario cambia, solo se actualiza este DAO.
 *
 * El filtro por fecha usa el campo "createdAt" (fecha real ISODate que
 * MongoDB asigna siempre), en lugar de "Marca temporal" que no todas
 * las respuestas antiguas tienen.
 */

import com.mongodb.client.FindIterable;
import com.mongodb.client.MongoCollection;
import org.bson.Document;
import org.bson.conversions.Bson;
import panaderia.model.db.MongoConnectionManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static com.mongodb.client.model.Filters.and;
import static com.mongodb.client.model.Filters.gte;
import static com.mongodb.client.model.Filters.lte;
import static com.mongodb.client.model.Sorts.descending;

public class EncuestaMongoDAO {

    private static final String COLECCION = "respuestas";

    // ── Nombres de campo tal como estan guardados en MongoDB ────────────────────
    public static final String CAMPO_ID_PEDIDO      = "Ingrese el ID del pedido";
    public static final String CAMPO_CALIDAD        = "¿Como califica la calidad del producto?";
    public static final String CAMPO_EXPECTATIVAS   = "¿El producto cumplio con sus expectativas?";
    public static final String CAMPO_VOLVERIA       = "¿Volveria a comprar con nosotros?";
    public static final String CAMPO_DELIVERY       = "¿Como califica el servicio de delivery?";
    public static final String CAMPO_LLEGO_A_TIEMPO = "¿El producto llego a tiempo?";
    public static final String CAMPO_RECOMENDARIA   = "¿Recomendaria nuestra panaderia a otros?";
    public static final String CAMPO_PROBLEMA       = "¿Tuvo algun problema con el pedido?";
    public static final String CAMPO_RESENA         = "¿Cual seria su reseña en escrito?";
    public static final String CAMPO_CREATED_AT     = "createdAt";

    private MongoCollection<Document> coleccion() {
        return MongoConnectionManager.getDatabase().getCollection(COLECCION);
    }

    /**
     * Lista las respuestas cuyo "createdAt" cae dentro del rango [desde, hasta].
     * Si algun limite es null, ese lado del rango queda abierto.
     * Si ambos son null, devuelve todas las respuestas.
     *
     * @param desde fecha/hora inicial (inclusive), o null para no limitar
     * @param hasta fecha/hora final (inclusive), o null para no limitar
     */
    public List<Document> listarPorRangoFecha(Date desde, Date hasta) {
        List<Document> lista = new ArrayList<>();

        Bson filtro;
        if (desde != null && hasta != null) {
            filtro = and(gte(CAMPO_CREATED_AT, desde), lte(CAMPO_CREATED_AT, hasta));
        } else if (desde != null) {
            filtro = gte(CAMPO_CREATED_AT, desde);
        } else if (hasta != null) {
            filtro = lte(CAMPO_CREATED_AT, hasta);
        } else {
            filtro = new Document(); // sin filtro: trae todo
        }

        FindIterable<Document> resultados = coleccion()
                .find(filtro)
                .sort(descending(CAMPO_CREATED_AT));

        for (Document d : resultados) lista.add(d);
        return lista;
    }

    /** Lista todas las respuestas registradas, sin filtro de fecha. */
    public List<Document> listarTodas() {
        return listarPorRangoFecha(null, null);
    }

    /**
     * Verifica si ya existe una respuesta de encuesta para el pedido indicado.
     * Se usa para no marcar un pedido como "Calificado" hasta confirmar que
     * el cliente realmente completo el formulario (su respuesta llego a Mongo).
     */
    public boolean existeRespuestaParaPedido(int idPedido) {
        Document filtro = new Document(CAMPO_ID_PEDIDO, String.valueOf(idPedido));
        return coleccion().find(filtro).first() != null;
    }
}
