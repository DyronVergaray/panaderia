package panaderia.controller;

import panaderia.model.dao.ConductorDAO;
import panaderia.model.dao.MateriaPrimaDAO;
import panaderia.model.dao.PedidoDAO;
import panaderia.model.dao.VehiculoDAO;
import panaderia.model.entities.*;

import java.awt.Desktop;
import java.math.BigDecimal;
import java.net.URI;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;

public class PedidoController {

private static final String URL_CALIFICACION_BASE =
    "https://docs.google.com/forms/d/e/1FAIpQLSdJhoGARdGi1Yl8TbmV4Iarx-n61MqCc63yLvcJrUj6soErDQ/viewform?usp=pp_url&entry.1217124704=";

    private final PedidoDAO      pedidoDAO   = new PedidoDAO();
    private final ConductorDAO   conductorDAO= new ConductorDAO();
    private final VehiculoDAO    vehiculoDAO = new VehiculoDAO();
    private final MateriaPrimaDAO materiaDAO = new MateriaPrimaDAO();

    // ── Consultas ─────────────────────────────────────────────────────────────

    public List<PedidoGestion> listarTodos() throws SQLException {
        return pedidoDAO.listarTodos();
    }

    public List<PedidoGestion> listarPorEstado(String estado) throws SQLException {
        return pedidoDAO.listarPorEstado(estado);
    }

    public List<PedidoGestion> listarPorCliente(int idCliente) throws SQLException {
        return pedidoDAO.listarPorCliente(idCliente);
    }

    public PedidoGestion buscarPorId(int id) throws SQLException {
        return pedidoDAO.buscarPorId(id);
    }

    // ── Verificación de estado final ──────────────────────────────────────────

    private String verificarNoCalificado(PedidoGestion p) {
        if (PedidoGestion.ESTADO_CALIFICADO.equals(p.getEstadoPedido()))
            return "El pedido #" + p.getIdPedido() + " ya fue calificado y no puede modificarse.";
        return null;
    }

    // ── Admin: aprobar pedido ─────────────────────────────────────────────────

    /**
     * Aprueba un pedido solo si:
     * 1. Tiene planeación de materia prima registrada.
     * 2. Hay stock suficiente para todas las materias planificadas.
     * Si ambas condiciones se cumplen, descuenta el stock y aprueba el pedido.
     */
    public String aprobarPedido(int idPedido, Date fechaAsignada,
                                Time horaAsignada, int tiempoEstimado) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return "Pedido no encontrado.";

        String bloqueado = verificarNoCalificado(p);
        if (bloqueado != null) return bloqueado;

        if (!PedidoGestion.ESTADO_POR_APROBAR.equals(p.getEstadoPedido()))
            return "Solo se pueden aprobar pedidos en estado 'Por aprobar'.";
        if (fechaAsignada == null || horaAsignada == null)
            return "Debe indicar fecha y hora de entrega.";
        if (tiempoEstimado <= 0)
            return "El tiempo estimado debe ser mayor a cero.";

        // 1. Verificar que exista planeación de materia prima
        List<MateriaPPlaneacion> planeacion = materiaDAO.listarPlaneacionPorPedido(idPedido);
        if (planeacion.isEmpty())
            return "No se puede aprobar el pedido #" + idPedido + " porque no se ha registrado "
                 + "ninguna materia prima en su planeación.";

        // 2. Verificar stock suficiente para TODAS las materias antes de descontar
        StringBuilder sinStock = new StringBuilder();
        for (MateriaPPlaneacion mp : planeacion) {
            MateriaPrima materia = materiaDAO.buscarPorId(mp.getIdMateriaP());
            if (materia == null) continue;
            BigDecimal requerido = BigDecimal.valueOf(mp.getCantidadMateria());
            if (materia.getStock().compareTo(requerido) < 0) {
                sinStock.append("  • ").append(materia.getNombreMateria())
                        .append(" — stock: ").append(materia.getStock())
                        .append(" ").append(materia.getNombreMedicion())
                        .append(", requerido: ").append(requerido)
                        .append(" ").append(materia.getNombreMedicion()).append("\n");
            }
        }
        if (sinStock.length() > 0)
            return "Stock insuficiente para aprobar el pedido. Materias con falta de stock:\n"
                 + sinStock + "\nEl pedido se mantiene en estado 'Por aprobar'.";

        // 3. Descontar stock de todas las materias planificadas
        for (MateriaPPlaneacion mp : planeacion)
            materiaDAO.restarStock(mp.getIdMateriaP(), BigDecimal.valueOf(mp.getCantidadMateria()));

        // 4. Aprobar el pedido
        pedidoDAO.aprobarPedido(idPedido, fechaAsignada, horaAsignada, tiempoEstimado);
        return null;
    }

    // ── Admin: rechazar pedido ────────────────────────────────────────────────

    /**
     * Solo se puede rechazar un pedido en estado 'Por aprobar'.
     * El estado pasa a 'Rechazado' y no puede avanzar más.
     */
    public String rechazarPedido(int idPedido) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return "Pedido no encontrado.";

        String bloqueado = verificarNoCalificado(p);
        if (bloqueado != null) return bloqueado;

        if (!PedidoGestion.ESTADO_POR_APROBAR.equals(p.getEstadoPedido()))
            return "Solo se pueden rechazar pedidos en estado 'Por aprobar'.";

        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_RECHAZADO);
        return null;
    }

    // ── Admin: asignar conductor y vehículo ───────────────────────────────────

    public String asignarRecursos(int idPedido, int idConductor, int idVehiculo)
            throws SQLException {

        PedidoGestion pedido = pedidoDAO.buscarPorId(idPedido);
        if (pedido == null) return "Pedido no encontrado.";

        String bloqueado = verificarNoCalificado(pedido);
        if (bloqueado != null) return bloqueado;

        if (!PedidoGestion.ESTADO_APROBADO.equals(pedido.getEstadoPedido()))
            return "Solo se pueden asignar recursos a pedidos 'Aprobados'.";

        Conductor conductor = conductorDAO.buscarPorId(idConductor);
        if (conductor == null) return "Conductor no encontrado.";
        if (!conductor.isDisponible())
            return "El conductor seleccionado no está disponible.";

        Vehiculo vehiculo = vehiculoDAO.buscarPorId(idVehiculo);
        if (vehiculo == null) return "Vehículo no encontrado.";
        if (!vehiculo.isDisponible())
            return "El vehículo seleccionado no está disponible.";

        pedidoDAO.asignarConductor(new PedidoConductor(0, idPedido, idConductor));
        pedidoDAO.asignarVehiculo(new PedidoVehiculo(0, idPedido, idVehiculo));

        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_POR_ENTREGAR);
        conductorDAO.actualizarDisponibilidad(idConductor, Conductor.DISP_OCUPADO);
        vehiculoDAO.actualizarEstado(idVehiculo, Vehiculo.ESTADO_EN_RUTA);

        return null;
    }

    // ── Admin: marcar como entregado ──────────────────────────────────────────

    public String marcarEntregado(int idPedido) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return "Pedido no encontrado.";

        String bloqueado = verificarNoCalificado(p);
        if (bloqueado != null) return bloqueado;

        if (!PedidoGestion.ESTADO_POR_ENTREGAR.equals(p.getEstadoPedido()))
            return "El pedido debe estar en estado 'Por entregar'.";

        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_ENTREGADO);

        PedidoConductor pc = pedidoDAO.obtenerConductorDePedido(idPedido);
        if (pc != null)
            conductorDAO.actualizarDisponibilidad(pc.getIdConductor(), Conductor.DISP_DISPONIBLE);

        PedidoVehiculo pv = pedidoDAO.obtenerVehiculoDePedido(idPedido);
        if (pv != null)
            vehiculoDAO.actualizarEstado(pv.getIdVehiculo(), Vehiculo.ESTADO_DISPONIBLE);

        return null;
    }

    // ── Cliente: calificar pedido ─────────────────────────────────────────────

    public String calificarPedido(int idPedido) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return "Pedido no encontrado.";
        if (!PedidoGestion.ESTADO_ENTREGADO.equals(p.getEstadoPedido()))
            return "Solo se pueden calificar pedidos en estado 'Entregado'.";

        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))
                Desktop.getDesktop().browse(new URI(URL_CALIFICACION_BASE + idPedido));
        } catch (Exception ignored) {}

        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_CALIFICADO);
        return null;
    }

    // ── Conductores y vehículos disponibles ───────────────────────────────────

    public List<Conductor> listarConductoresDisponibles() throws SQLException {
        return conductorDAO.listarDisponibles();
    }

    public List<Vehiculo> listarVehiculosDisponibles() throws SQLException {
        return vehiculoDAO.listarDisponibles();
    }
}
