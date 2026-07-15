package panaderia.model.dao;

/**
 * PedidoDAO.java
 * --------------
 * Objeto de Acceso a Datos para las tablas Pedido_Gestion,
 * Pedido_Conductor y Pedido_Vehiculo.
 *
 * Gestiona todo el ciclo de vida de un pedido en la base de datos:
 *   - Crear el pedido al confirmar un carrito.
 *   - Actualizar su estado segun el flujo definido.
 *   - Aprobar el pedido con fecha, hora y tiempo estimado.
 *   - Registrar la asignacion de conductor y vehiculo.
 *   - Consultar pedidos por ID, estado o cliente.
 *
 * Los metodos de consulta realizan JOINs con Carrito y Usuario_Perfil
 * para obtener el nombre del cliente sin necesitar llamadas adicionales.
 */

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.PedidoConductor;
import panaderia.model.entities.PedidoGestion;
import panaderia.model.entities.PedidoVehiculo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PedidoDAO {

    /**
     * Inserta un nuevo pedido en estado "Por aprobar".
     * Se llama cuando el cliente confirma su carrito.
     * @return ID autogenerado del pedido, o -1 si fallo
     */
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
            ps.setString(6, PedidoGestion.ESTADO_POR_APROBAR); // siempre inicia en este estado
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Actualiza solo el estado del pedido.
     * Lo usan rechazarPedido(), marcarEntregado() y calificarPedido()
     * en el PedidoController.
     */
    public void actualizarEstado(int idPedido, String estado) throws SQLException {
        String sql = "UPDATE Pedido_Gestion SET estado_pedido = ? WHERE id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idPedido);
            ps.executeUpdate();
        }
    }

    /**
     * Aprueba el pedido: cambia estado a "Aprobado" y registra
     * la fecha de entrega, hora y tiempo estimado definidos por el admin.
     */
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

    /**
     * Busca un pedido por su ID, incluyendo datos del cliente via JOIN.
     * @return PedidoGestion con nombre e ID de cliente, o null si no existe
     */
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

    /**
     * Lista todos los pedidos sin filtro, ordenados por fecha descendente.
     * Lo usa el admin al seleccionar "Todos" en el filtro de la vista.
     */
    public List<PedidoGestion> listarTodos() throws SQLException {
        return listarConFiltro(null);
    }

    /**
     * Lista los pedidos que tienen un estado especifico.
     * Lo usa el admin al filtrar pedidos por estado en la vista.
     */
    public List<PedidoGestion> listarPorEstado(String estado) throws SQLException {
        return listarConFiltro(estado);
    }

    /**
     * Lista todos los pedidos de un cliente especifico, ordenados por fecha descendente.
     * Lo usa el ClienteFrame para mostrar el historial de pedidos del cliente.
     */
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

    /**
     * Metodo privado reutilizable para listar pedidos con o sin filtro de estado.
     * Si estado es null, devuelve todos los pedidos.
     */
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

    // ── Asignacion de conductor ───────────────────────────────────────────────

    /**
     * Registra la asignacion de un conductor a un pedido en Pedido_Conductor.
     * Se llama junto con asignarVehiculo() al procesar la asignacion de recursos.
     */
    public void asignarConductor(PedidoConductor pc) throws SQLException {
        String sql = "INSERT INTO Pedido_Conductor (id_pedido, id_conductor) VALUES (?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, pc.getIdPedido());
            ps.setInt(2, pc.getIdConductor());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina la asignacion de un conductor a un pedido en Pedido_Conductor.
     * Se usa para revertir una asignacion ya registrada cuando el admin
     * cancela una tanda de varias asignaciones a mitad de camino.
     */
    public void eliminarAsignacionConductor(int idPedido, int idConductor) throws SQLException {
        String sql = "DELETE FROM Pedido_Conductor WHERE id_pedido = ? AND id_conductor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idConductor);
            ps.executeUpdate();
        }
    }

    /**
     * Obtiene el conductor asignado a un pedido.
     * Se usa al marcar el pedido como entregado para liberar al conductor.
     * NOTA: si el pedido tiene mas de un conductor asignado, este metodo
     * solo devuelve el primero; para liberar a TODOS usar
     * obtenerConductoresDePedido(idPedido).
     * @return PedidoConductor con el ID del conductor, o null si no tiene
     */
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

    /**
     * Obtiene TODOS los conductores asignados a un pedido (puede tener varios
     * cuando el admin hizo varias asignaciones para el mismo pedido).
     * Se usa al marcar el pedido como entregado para liberar a todos.
     * @return lista de PedidoConductor, vacia si no tiene ninguno asignado
     */
    public List<PedidoConductor> obtenerConductoresDePedido(int idPedido) throws SQLException {
        List<PedidoConductor> lista = new ArrayList<>();
        String sql = "SELECT * FROM Pedido_Conductor WHERE id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new PedidoConductor(
                        rs.getInt("num_asig_cond"),
                        rs.getInt("id_pedido"),
                        rs.getInt("id_conductor")
                    ));
                }
            }
        }
        return lista;
    }

    // ── Asignacion de vehiculo ────────────────────────────────────────────────

    /**
     * Registra la asignacion de un vehiculo a un pedido en Pedido_Vehiculo.
     * Se llama junto con asignarConductor() al procesar la asignacion de recursos.
     */
    public void asignarVehiculo(PedidoVehiculo pv) throws SQLException {
        String sql = "INSERT INTO Pedido_Vehiculo (id_pedido, id_vehiculo) VALUES (?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, pv.getIdPedido());
            ps.setInt(2, pv.getIdVehiculo());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina la asignacion de un vehiculo a un pedido en Pedido_Vehiculo.
     * Se usa para revertir una asignacion ya registrada cuando el admin
     * cancela una tanda de varias asignaciones a mitad de camino.
     */
    public void eliminarAsignacionVehiculo(int idPedido, int idVehiculo) throws SQLException {
        String sql = "DELETE FROM Pedido_Vehiculo WHERE id_pedido = ? AND id_vehiculo = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            ps.setInt(2, idVehiculo);
            ps.executeUpdate();
        }
    }

    /**
     * Obtiene el vehiculo asignado a un pedido.
     * Se usa al marcar el pedido como entregado para liberar el vehiculo.
     * NOTA: si el pedido tiene mas de un vehiculo asignado, este metodo
     * solo devuelve el primero; para liberar a TODOS usar
     * obtenerVehiculosDePedido(idPedido).
     * @return PedidoVehiculo con el ID del vehiculo, o null si no tiene
     */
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

    /**
     * Obtiene TODOS los vehiculos asignados a un pedido (puede tener varios
     * cuando el admin hizo varias asignaciones para el mismo pedido).
     * Se usa al marcar el pedido como entregado para liberar a todos.
     * @return lista de PedidoVehiculo, vacia si no tiene ninguno asignado
     */
    public List<PedidoVehiculo> obtenerVehiculosDePedido(int idPedido) throws SQLException {
        List<PedidoVehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Pedido_Vehiculo WHERE id_pedido = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idPedido);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new PedidoVehiculo(
                        rs.getInt("num_asig_vehi"),
                        rs.getInt("id_pedido"),
                        rs.getInt("id_vehiculo")
                    ));
                }
            }
        }
        return lista;
    }

    /** Convierte una fila del ResultSet en un objeto PedidoGestion con datos del cliente. */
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
