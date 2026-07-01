package panaderia.model.dao;

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.PedidoConductor;
import panaderia.model.entities.PedidoGestion;
import panaderia.model.entities.PedidoVehiculo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    public int crear(PedidoGestion p) throws SQLException {
        String sql = "INSERT INTO Pedido_Gestion "
                   + "(id_carrito, pedido_fecha, fecha_asignada, hora_asignada, "
                   + "tiempo_estimado, estado_pedido) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, p.getIdCarrito());
            ps.setDate(2, p.getPedidoFecha());
            ps.setDate(3, p.getFechaAsignada());
            ps.setTime(4, p.getHoraAsignada());
            ps.setInt(5, p.getTiempoEstimado());
            ps.setString(6, PedidoGestion.ESTADO_POR_APROBAR);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public void actualizarEstado(int idPedido, String estado) throws SQLException {
        String sql = "UPDATE Pedido_Gestion SET estado_pedido = ? WHERE id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        }
    }

    public void aprobarPedido(int idPedido, Date fechaAsignada,
                              Time horaAsignada, int tiempoEstimado) throws SQLException {
        String sql = "UPDATE Pedido_Gestion SET estado_pedido = ?, "
                   + "fecha_asignada = ?, hora_asignada = ?, tiempo_estimado = ? "
                   + "WHERE id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, PedidoGestion.ESTADO_APROBADO);
            ps.setDate(2, fechaAsignada);
            ps.setTime(3, horaAsignada);
            ps.setInt(4, tiempoEstimado);
            ps.setInt(5, idPedido);
            ps.executeUpdate();
        }
    }

    public PedidoGestion buscarPorId(int id) throws SQLException {
        String sql = "SELECT pg.*, c.id_cliente, "
                   + "up.primer_nombre + ' ' + up.primer_apellido AS nombre_cliente "
                   + "FROM Pedido_Gestion pg "
                   + "JOIN Carrito c ON pg.id_carrito = c.id_carrito "
                   + "JOIN Usuario_Perfil up ON c.id_cliente = up.id_cliente "
                   + "WHERE pg.id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<PedidoGestion> listarTodos() throws SQLException {
        return listarConFiltro(null);
    }

    public List<PedidoGestion> listarPorEstado(String estado) throws SQLException {
        return listarConFiltro(estado);
    }

    public List<PedidoGestion> listarPorCliente(int idCliente) throws SQLException {
        List<PedidoGestion> lista = new ArrayList<>();
        String sql = "SELECT pg.*, c.id_cliente, "
                   + "up.primer_nombre + ' ' + up.primer_apellido AS nombre_cliente "
                   + "FROM Pedido_Gestion pg "
                   + "JOIN Carrito c ON pg.id_carrito = c.id_carrito "
                   + "JOIN Usuario_Perfil up ON c.id_cliente = up.id_cliente "
                   + "WHERE c.id_cliente = ? "
                   + "ORDER BY pg.pedido_fecha DESC";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    private List<PedidoGestion> listarConFiltro(String estado) throws SQLException {
        List<PedidoGestion> lista = new ArrayList<>();
        String sql = "SELECT pg.*, c.id_cliente, "
                   + "up.primer_nombre + ' ' + up.primer_apellido AS nombre_cliente "
                   + "FROM Pedido_Gestion pg "
                   + "JOIN Carrito c ON pg.id_carrito = c.id_carrito "
                   + "JOIN Usuario_Perfil up ON c.id_cliente = up.id_cliente "
                   + (estado != null ? "WHERE pg.estado_pedido = ? " : "")
                   + "ORDER BY pg.pedido_fecha DESC";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            if (estado != null) ps.setString(1, estado);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // ── Asignación conductor ─────────────────────────────────────────────────

    public void asignarConductor(PedidoConductor pc) throws SQLException {
        String sql = "INSERT INTO Pedido_Conductor (id_pedido, id_conductor) VALUES (?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, pc.getIdPedido());
            ps.setInt(2, pc.getIdConductor());
            ps.executeUpdate();
        }
    }

    public PedidoConductor obtenerConductorDePedido(int idPedido) throws SQLException {
        String sql = "SELECT * FROM Pedido_Conductor WHERE id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PedidoConductor(
                        rs.getInt("num_asig_cond"),
                        rs.getInt("id_pedido"),
                        rs.getInt("id_conductor")
                    );
                }
            }
        }
        return null;
    }

    // ── Asignación vehículo ──────────────────────────────────────────────────

    public void asignarVehiculo(PedidoVehiculo pv) throws SQLException {
        String sql = "INSERT INTO Pedido_Vehiculo (id_pedido, id_vehiculo) VALUES (?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, pv.getIdPedido());
            ps.setInt(2, pv.getIdVehiculo());
            ps.executeUpdate();
        }
    }

    public PedidoVehiculo obtenerVehiculoDePedido(int idPedido) throws SQLException {
        String sql = "SELECT * FROM Pedido_Vehiculo WHERE id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new PedidoVehiculo(
                        rs.getInt("num_asig_vehi"),
                        rs.getInt("id_pedido"),
                        rs.getInt("id_vehiculo")
                    );
                }
            }
        }
        return null;
    }

    private PedidoGestion mapear(ResultSet rs) throws SQLException {
        PedidoGestion p = new PedidoGestion(
            rs.getInt("id_pedido"),
            rs.getInt("id_carrito"),
            rs.getDate("pedido_fecha"),
            rs.getDate("fecha_asignada"),
            rs.getTime("hora_asignada"),
            rs.getInt("tiempo_estimado"),
            rs.getString("estado_pedido")
        );
        p.setIdCliente(rs.getInt("id_cliente"));
        p.setNombreCliente(rs.getString("nombre_cliente"));
        return p;
    }
}
