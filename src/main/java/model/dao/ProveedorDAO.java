package panaderia.model.dao;

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.ProveedorIdentidad;
import panaderia.model.entities.ProveedorSolicitud;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProveedorDAO {

    // ── Proveedor Identidad ───────────────────────────────────────────────────

    public int insertar(ProveedorIdentidad p) throws SQLException {
        String sql = "INSERT INTO Proveedor_Identidad "
                   + "(nombre_proveedor, direccion_proveedor, ruc_proveedor) VALUES (?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombreProveedor());
            ps.setString(2, p.getDireccionProveedor());
            ps.setString(3, p.getRucProveedor());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public void actualizar(ProveedorIdentidad p) throws SQLException {
        String sql = "UPDATE Proveedor_Identidad SET nombre_proveedor=?, "
                   + "direccion_proveedor=?, ruc_proveedor=? WHERE id_proveedor=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getNombreProveedor());
            ps.setString(2, p.getDireccionProveedor());
            ps.setString(3, p.getRucProveedor());
            ps.setInt(4, p.getIdProveedor());
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Proveedor_Identidad WHERE id_proveedor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public ProveedorIdentidad buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Proveedor_Identidad WHERE id_proveedor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearProveedor(rs);
            }
        }
        return null;
    }

    public List<ProveedorIdentidad> listarTodos() throws SQLException {
        List<ProveedorIdentidad> lista = new ArrayList<>();
        String sql = "SELECT * FROM Proveedor_Identidad ORDER BY nombre_proveedor";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearProveedor(rs));
        }
        return lista;
    }

    // ── Proveedor Solicitudes ─────────────────────────────────────────────────

    public int insertarSolicitud(ProveedorSolicitud s) throws SQLException {
        String sql = "INSERT INTO Proveedor_Solicitudes "
                   + "(id_materia_p, id_proveedor, id_medicion, cantidad_producto_soli, "
                   + "precio_solicitud, fecha_solicitado, fecha_estimada_entrega, estado_solicitud) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, s.getIdMateriaP());
            ps.setInt(2, s.getIdProveedor());
            ps.setInt(3, s.getIdMedicion());
            ps.setString(4, s.getCantidadProductoSoli());
            ps.setBigDecimal(5, s.getPrecioSolicitud());
            ps.setDate(6, s.getFechaSolicitado());
            ps.setDate(7, s.getFechaEstimadaEntrega());
            ps.setString(8, s.getEstadoSolicitud());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Actualiza estado y opcionalmente la fecha estimada de entrega.
     * Si nuevaFecha es null, no modifica la fecha.
     */
    public void actualizarEstadoSolicitud(int idSolicitud, String estado, Date nuevaFecha)
            throws SQLException {
        String sql = nuevaFecha != null
            ? "UPDATE Proveedor_Solicitudes SET estado_solicitud=?, fecha_estimada_entrega=? WHERE id_solicitud=?"
            : "UPDATE Proveedor_Solicitudes SET estado_solicitud=? WHERE id_solicitud=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, estado);
            if (nuevaFecha != null) {
                ps.setDate(2, nuevaFecha);
                ps.setInt(3, idSolicitud);
            } else {
                ps.setInt(2, idSolicitud);
            }
            ps.executeUpdate();
        }
    }

    public ProveedorSolicitud buscarSolicitudPorId(int id) throws SQLException {
        String sql = "SELECT ps.*, mp.nombre_materia, pi.nombre_proveedor, m.nombre_medicion "
                   + "FROM Proveedor_Solicitudes ps "
                   + "JOIN Materia_P mp ON ps.id_materia_p = mp.id_materia_p "
                   + "JOIN Proveedor_Identidad pi ON ps.id_proveedor = pi.id_proveedor "
                   + "JOIN Medicion m ON ps.id_medicion = m.id_medicion "
                   + "WHERE ps.id_solicitud = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapearSolicitud(rs);
            }
        }
        return null;
    }

    public List<ProveedorSolicitud> listarSolicitudes() throws SQLException {
        List<ProveedorSolicitud> lista = new ArrayList<>();
        String sql = "SELECT ps.*, mp.nombre_materia, pi.nombre_proveedor, m.nombre_medicion "
                   + "FROM Proveedor_Solicitudes ps "
                   + "JOIN Materia_P mp ON ps.id_materia_p = mp.id_materia_p "
                   + "JOIN Proveedor_Identidad pi ON ps.id_proveedor = pi.id_proveedor "
                   + "JOIN Medicion m ON ps.id_medicion = m.id_medicion "
                   + "ORDER BY ps.fecha_solicitado DESC";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapearSolicitud(rs));
        }
        return lista;
    }

    private ProveedorIdentidad mapearProveedor(ResultSet rs) throws SQLException {
        return new ProveedorIdentidad(
            rs.getInt("id_proveedor"),
            rs.getString("nombre_proveedor"),
            rs.getString("direccion_proveedor"),
            rs.getString("ruc_proveedor")
        );
    }

    private ProveedorSolicitud mapearSolicitud(ResultSet rs) throws SQLException {
        ProveedorSolicitud s = new ProveedorSolicitud(
            rs.getInt("id_solicitud"),
            rs.getInt("id_materia_p"),
            rs.getInt("id_proveedor"),
            rs.getInt("id_medicion"),
            rs.getString("cantidad_producto_soli"),
            rs.getBigDecimal("precio_solicitud"),
            rs.getDate("fecha_solicitado"),
            rs.getDate("fecha_estimada_entrega"),
            rs.getString("estado_solicitud")
        );
        s.setNombreMateria(rs.getString("nombre_materia"));
        s.setNombreProveedor(rs.getString("nombre_proveedor"));
        s.setNombreMedicion(rs.getString("nombre_medicion"));
        return s;
    }
}
