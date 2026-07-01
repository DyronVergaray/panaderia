package panaderia.model.dao;

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.MateriaPPlaneacion;
import panaderia.model.entities.MateriaPrima;
import panaderia.model.entities.Medicion;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MateriaPrimaDAO {

    // ── Medicion ─────────────────────────────────────────────────────────────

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

    /** Suma cantidad al stock de una materia prima (cuando llega una solicitud). */
    public void sumarStock(int idMateriaP, BigDecimal cantidad) throws SQLException {
        String sql = "UPDATE Materia_P SET stock = stock + ? WHERE id_materia_p = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, cantidad);
            ps.setInt(2, idMateriaP);
            ps.executeUpdate();
        }
    }

    /** Resta cantidad al stock de una materia prima (descuento por planeación). */
    public void restarStock(int idMateriaP, BigDecimal cantidad) throws SQLException {
        String sql = "UPDATE Materia_P SET stock = stock - ? WHERE id_materia_p = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, cantidad);
            ps.setInt(2, idMateriaP);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Materia_P WHERE id_materia_p = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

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

    public void eliminarPlaneacion(int idPlaneacion) throws SQLException {
        String sql = "DELETE FROM Materia_P_Planeacion WHERE cod_planeacion = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPlaneacion);
            ps.executeUpdate();
        }
    }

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

    /** Lista todas las planeaciones de todos los pedidos, con estado del pedido. */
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
