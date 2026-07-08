package panaderia.model.dao;

/**
 * MateriaPrimaDAO.java
 * --------------------
 * Objeto de Acceso a Datos para las tablas Medicion, Materia_P
 * y Materia_P_Planeacion.
 *
 * Gestiona tres grupos de operaciones:
 *
 * 1. Medicion: listar las 4 unidades de medida fijas del sistema
 *    (Kilogramos, Gramos, Litros, Mililitros).
 *
 * 2. Materia Prima: CRUD del inventario de materias primas.
 *    Incluye sumarStock() y restarStock() para actualizar el inventario
 *    cuando llegan pedidos de proveedor o se aprueban pedidos de clientes.
 *
 * 3. Planeacion: gestion de la materia prima planificada por pedido.
 *    Incluye listarTodasConEstado() para mostrar todas las planeaciones
 *    junto con el estado actual de su pedido asociado.
 */

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.MateriaPPlaneacion;
import panaderia.model.entities.MateriaPrima;
import panaderia.model.entities.Medicion;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MateriaPrimaDAO {

    // ── Medicion ──────────────────────────────────────────────────────────────

    /**
     * Lista las 4 mediciones disponibles en el sistema, ordenadas por ID.
     * Usadas en combos de planeacion y solicitudes para seleccionar la unidad.
     */
    public List<Medicion> listarMediciones() throws SQLException {
        List<Medicion> lista = new ArrayList<>();
        String sql = "SELECT * FROM Medicion ORDER BY id_medicion";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next())
                lista.add(new Medicion(rs.getInt("id_medicion"), rs.getString("nombre_medicion")));
        }
        return lista;
    }

    /**
     * Busca una medicion por su ID.
     * Se usa en validaciones de compatibilidad de grupo (peso vs volumen).
     * @return Medicion encontrada, o null si no existe
     */
    public Medicion buscarMedicion(int id) throws SQLException {
        String sql = "SELECT * FROM Medicion WHERE id_medicion = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return new Medicion(rs.getInt("id_medicion"), rs.getString("nombre_medicion"));
            }
        }
        return null;
    }

    // ── Materia Prima ─────────────────────────────────────────────────────────

    /**
     * Inserta una nueva materia prima en el inventario.
     * Si el stock inicial es null, se guarda como 0.
     * @return ID autogenerado de la materia prima, o -1 si fallo
     */
    public int insertar(MateriaPrima m) throws SQLException {
        String sql = "INSERT INTO Materia_P (id_medicion, nombre_materia, stock) VALUES (?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, m.getIdMedicion());
            ps.setString(2, m.getNombreMateria());
            ps.setBigDecimal(3, m.getStock() != null ? m.getStock() : BigDecimal.ZERO);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Actualiza los datos de una materia prima existente (medicion, nombre y stock).
     */
    public void actualizar(MateriaPrima m) throws SQLException {
        String sql = "UPDATE Materia_P SET id_medicion=?, nombre_materia=?, stock=? "
                   + "WHERE id_materia_p=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, m.getIdMedicion());
            ps.setString(2, m.getNombreMateria());
            ps.setBigDecimal(3, m.getStock());
            ps.setInt(4, m.getIdMateriaP());
            ps.executeUpdate();
        }
    }

    /**
     * Suma una cantidad al stock actual de una materia prima.
     * Se llama automaticamente cuando una solicitud de proveedor
     * es marcada como "Recibido" en el AdminController.
     */
    public void sumarStock(int idMateriaP, BigDecimal cantidad) throws SQLException {
        String sql = "UPDATE Materia_P SET stock = stock + ? WHERE id_materia_p = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, cantidad);
            ps.setInt(2, idMateriaP);
            ps.executeUpdate();
        }
    }

    /**
     * Resta una cantidad del stock actual de una materia prima.
     * Se llama automaticamente al aprobar un pedido (descuento por planeacion)
     * y tambien cuando el admin realiza un ajuste manual de tipo "Restar".
     */
    public void restarStock(int idMateriaP, BigDecimal cantidad) throws SQLException {
        String sql = "UPDATE Materia_P SET stock = stock - ? WHERE id_materia_p = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, cantidad);
            ps.setInt(2, idMateriaP);
            ps.executeUpdate();
        }
    }

    /**
     * Elimina una materia prima por su ID.
     * No debe eliminarse si tiene planeaciones o solicitudes asociadas.
     */
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Materia_P WHERE id_materia_p = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca una materia prima por ID con JOIN a Medicion para obtener el nombre de la unidad.
     * Se usa en el PedidoController para comparar stock disponible vs requerido.
     * @return MateriaPrima con nombreMedicion cargado, o null si no existe
     */
    public MateriaPrima buscarPorId(int id) throws SQLException {
        String sql = "SELECT mp.*, m.nombre_medicion FROM Materia_P mp "
                   + "JOIN Medicion m ON mp.id_medicion = m.id_medicion "
                   + "WHERE mp.id_materia_p = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearMateria(rs);
            }
        }
        return null;
    }

    /**
     * Lista todas las materias primas con su unidad de medida, ordenadas por nombre.
     * Lo usa el panel de gestion de materias primas del admin.
     */
    public List<MateriaPrima> listarTodas() throws SQLException {
        List<MateriaPrima> lista = new ArrayList<>();
        String sql = "SELECT mp.*, m.nombre_medicion FROM Materia_P mp "
                   + "JOIN Medicion m ON mp.id_medicion = m.id_medicion "
                   + "ORDER BY mp.nombre_materia";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearMateria(rs));
        }
        return lista;
    }

    // ── Planeacion ────────────────────────────────────────────────────────────

    /**
     * Inserta una entrada de planeacion de materia prima para un pedido.
     * El admin debe registrar al menos una entrada antes de poder aprobar el pedido.
     * @return ID autogenerado del registro de planeacion, o -1 si fallo
     */
    public int insertarPlaneacion(MateriaPPlaneacion p) throws SQLException {
        String sql = "INSERT INTO Materia_P_Planeacion "
                   + "(id_pedido, id_materia_p, id_medicion, cantidad_materia) "
                   + "VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdPedido());
            ps.setInt(2, p.getIdMateriaP());
            ps.setInt(3, p.getIdMedicion());
            ps.setInt(4, p.getCantidadMateria());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Elimina una entrada de planeacion por su codigo.
     * El admin puede eliminar entradas antes de aprobar el pedido.
     */
    public void eliminarPlaneacion(int idPlaneacion) throws SQLException {
        String sql = "DELETE FROM Materia_P_Planeacion WHERE cod_planeacion = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPlaneacion);
            ps.executeUpdate();
        }
    }

    /**
     * Lista toda la planeacion de materia prima de un pedido especifico.
     * Lo usa el PedidoController al validar stock antes de aprobar,
     * y el PlaneacionDialog para mostrar la tabla de planeacion.
     */
    public List<MateriaPPlaneacion> listarPlaneacionPorPedido(int idPedido) throws SQLException {
        List<MateriaPPlaneacion> lista = new ArrayList<>();
        String sql = "SELECT pp.*, mp.nombre_materia, m.nombre_medicion "
                   + "FROM Materia_P_Planeacion pp "
                   + "JOIN Materia_P mp ON pp.id_materia_p = mp.id_materia_p "
                   + "JOIN Medicion m ON pp.id_medicion = m.id_medicion "
                   + "WHERE pp.id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    MateriaPPlaneacion p = new MateriaPPlaneacion(
                        rs.getInt("cod_planeacion"), rs.getInt("id_pedido"),
                        rs.getInt("id_materia_p"), rs.getInt("id_medicion"),
                        rs.getInt("cantidad_materia")
                    );
                    p.setNombreMateria(rs.getString("nombre_materia"));
                    p.setNombreMedicion(rs.getString("nombre_medicion"));
                    lista.add(p);
                }
            }
        }
        return lista;
    }

    /**
     * Lista todas las planeaciones de todos los pedidos incluyendo el estado del pedido.
     * Se usa en el panel de ajuste de stock para mostrar que materias tiene
     * planificadas cada pedido y en que estado esta ese pedido.
     */
    public List<MateriaPPlaneacion> listarTodasConEstado() throws SQLException {
        List<MateriaPPlaneacion> lista = new ArrayList<>();
        String sql = "SELECT pp.*, mp.nombre_materia, m.nombre_medicion, pg.estado_pedido "
                   + "FROM Materia_P_Planeacion pp "
                   + "JOIN Materia_P mp ON pp.id_materia_p = mp.id_materia_p "
                   + "JOIN Medicion m ON pp.id_medicion = m.id_medicion "
                   + "JOIN Pedido_Gestion pg ON pp.id_pedido = pg.id_pedido "
                   + "ORDER BY pp.id_pedido, mp.nombre_materia";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                MateriaPPlaneacion p = new MateriaPPlaneacion(
                    rs.getInt("cod_planeacion"), rs.getInt("id_pedido"),
                    rs.getInt("id_materia_p"), rs.getInt("id_medicion"),
                    rs.getInt("cantidad_materia")
                );
                p.setNombreMateria(rs.getString("nombre_materia"));
                p.setNombreMedicion(rs.getString("nombre_medicion"));
                p.setEstadoPedido(rs.getString("estado_pedido"));
                lista.add(p);
            }
        }
        return lista;
    }

    /** Convierte una fila del ResultSet en un objeto MateriaPrima con su unidad de medida. */
    private MateriaPrima mapearMateria(ResultSet rs) throws SQLException {
        MateriaPrima m = new MateriaPrima(
            rs.getInt("id_materia_p"),
            rs.getInt("id_medicion"),
            rs.getString("nombre_materia"),
            rs.getBigDecimal("stock")
        );
        m.setNombreMedicion(rs.getString("nombre_medicion"));
        return m;
    }
}
