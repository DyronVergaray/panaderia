package panaderia.controller;

/**
 * PedidoController.java
 * ---------------------
 * Controlador de la capa de negocio para la gestion del ciclo de vida
 * de los pedidos. Coordina los DAOs de Pedido, Conductor, Vehiculo y
 * MateriaPrima para aplicar todas las reglas de negocio del sistema.
 *
 * Responsabilidades principales:
 *   - Aprobar pedidos: valida planeacion existente, verifica stock suficiente
 *     para todas las materias planificadas y descuenta el stock automaticamente.
 *   - Rechazar pedidos: solo desde estado "Por aprobar".
 *   - Asignar conductor y vehiculo a pedidos aprobados, cambiando sus estados.
 *   - Marcar pedidos como entregados y liberar conductor y vehiculo asignados.
 *   - Calificar pedidos: abre el formulario externo y marca el pedido como calificado.
 *   - Garantizar que los pedidos calificados sean inmutables (ningun cambio posterior).
 */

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

    // URL del formulario de calificacion con el ID del pedido como parametro
    private static final String URL_CALIFICACION_BASE =
        "https://docs.google.com/forms/d/e/1FAIpQLSdJhoGARdGi1Yl8TbmV4Iarx-n61MqCc63yLvcJrUj6soErDQ/viewform?usp=pp_url&entry.1217124704=";

    private final PedidoDAO       pedidoDAO    = new PedidoDAO();
    private final ConductorDAO    conductorDAO = new ConductorDAO();
    private final VehiculoDAO     vehiculoDAO  = new VehiculoDAO();
    private final MateriaPrimaDAO materiaDAO   = new MateriaPrimaDAO();

    // ── Consultas ─────────────────────────────────────────────────────────────

    /** Lista todos los pedidos sin filtro, ordenados por fecha descendente. */
    public List<PedidoGestion> listarTodos() throws SQLException {
        return pedidoDAO.listarTodos();
    }

    /** Lista pedidos filtrados por un estado especifico. */
    public List<PedidoGestion> listarPorEstado(String estado) throws SQLException {
        return pedidoDAO.listarPorEstado(estado);
    }

    /** Lista todos los pedidos de un cliente, para su historial en ClienteFrame. */
    public List<PedidoGestion> listarPorCliente(int idCliente) throws SQLException {
        return pedidoDAO.listarPorCliente(idCliente);
    }

    /** Busca un pedido por su ID incluyendo datos del cliente. */
    public PedidoGestion buscarPorId(int id) throws SQLException {
        return pedidoDAO.buscarPorId(id);
    }

    // ── Verificacion de estado final ──────────────────────────────────────────

    /**
     * Verifica que el pedido no este en estado "Calificado".
     * Un pedido calificado es inmutable: ninguna operacion puede modificarlo.
     * @return mensaje de error si esta calificado, null si se puede continuar
     */
    private String verificarNoCalificado(PedidoGestion p) {
        if (PedidoGestion.ESTADO_CALIFICADO.equals(p.getEstadoPedido()))
            return "El pedido #" + p.getIdPedido() + " ya fue calificado y no puede modificarse.";
        return null;
    }

    // ── Admin: aprobar pedido ─────────────────────────────────────────────────

    /**
     * Aprueba un pedido aplicando las siguientes validaciones en orden:
     *   1. El pedido existe y no esta calificado.
     *   2. El pedido esta en estado "Por aprobar".
     *   3. Se proporcionaron fecha, hora y tiempo estimado validos.
     *   4. El pedido tiene al menos una materia prima en su planeacion.
     *   5. Hay stock suficiente para TODAS las materias planificadas.
     *
     * Solo si todas las validaciones pasan:
     *   - Se descuenta el stock de cada materia planificada.
     *   - El pedido pasa a estado "Aprobado" con los datos de entrega.
     *
     * Si alguna materia no tiene stock suficiente, el pedido permanece
     * en "Por aprobar" y se retorna un mensaje detallando cuales faltan.
     *
     * @return null si la aprobacion fue exitosa, o mensaje de error detallado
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

        // Verificar que exista planeacion de materia prima registrada
        List<MateriaPPlaneacion> planeacion = materiaDAO.listarPlaneacionPorPedido(idPedido);
        if (planeacion.isEmpty())
            return "No se puede aprobar el pedido #" + idPedido + " porque no se ha registrado "
                 + "ninguna materia prima en su planeacion.";

        // Verificar stock suficiente para TODAS las materias antes de descontar ninguna
        StringBuilder sinStock = new StringBuilder();
        for (MateriaPPlaneacion mp : planeacion) {
            MateriaPrima materia = materiaDAO.buscarPorId(mp.getIdMateriaP());
            if (materia == null) continue;
            BigDecimal requerido = BigDecimal.valueOf(mp.getCantidadMateria());
            if (materia.getStock().compareTo(requerido) < 0) {
                // Acumular detalle de cada materia con stock insuficiente
                sinStock.append("  - ").append(materia.getNombreMateria())
                        .append(" — stock: ").append(materia.getStock())
                        .append(" ").append(materia.getNombreMedicion())
                        .append(", requerido: ").append(requerido)
                        .append(" ").append(materia.getNombreMedicion()).append("\n");
            }
        }
        if (sinStock.length() > 0)
            return "Stock insuficiente para aprobar el pedido. Materias con falta de stock:\n"
                 + sinStock + "\nEl pedido se mantiene en estado 'Por aprobar'.";

        // Descontar el stock de cada materia planificada
        for (MateriaPPlaneacion mp : planeacion)
            materiaDAO.restarStock(mp.getIdMateriaP(), BigDecimal.valueOf(mp.getCantidadMateria()));

        // Actualizar el pedido a "Aprobado" con los datos de entrega
        pedidoDAO.aprobarPedido(idPedido, fechaAsignada, horaAsignada, tiempoEstimado);
        return null;
    }

    // ── Admin: rechazar pedido ────────────────────────────────────────────────

    /**
     * Rechaza un pedido que esta en estado "Por aprobar".
     * El pedido pasa a "Rechazado" de forma definitiva y no puede avanzar mas.
     * No se puede rechazar un pedido que ya fue aprobado o esta en otro estado.
     *
     * @return null si el rechazo fue exitoso, o mensaje de error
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

    // ── Admin: asignar conductor y vehiculo ───────────────────────────────────

    /**
     * Asigna un conductor y un vehiculo a un pedido aprobado.
     * Validaciones:
     *   - El pedido existe, no esta calificado y esta en estado "Aprobado".
     *   - El conductor existe y su disponibilidad es "Disponible".
     *   - El vehiculo existe y su estado es "Disponible".
     *
     * Si todas las validaciones pasan:
     *   - Se registran las asignaciones en Pedido_Conductor y Pedido_Vehiculo.
     *   - El pedido pasa a "Por entregar".
     *   - El conductor pasa a "Ocupado".
     *   - El vehiculo pasa a "En ruta".
     *
     * @return null si la asignacion fue exitosa, o mensaje de error
     */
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
            return "El conductor seleccionado no esta disponible.";

        Vehiculo vehiculo = vehiculoDAO.buscarPorId(idVehiculo);
        if (vehiculo == null) return "Vehiculo no encontrado.";
        if (!vehiculo.isDisponible())
            return "El vehiculo seleccionado no esta disponible.";

        // Registrar asignaciones en las tablas relacionales
        pedidoDAO.asignarConductor(new PedidoConductor(0, idPedido, idConductor));
        pedidoDAO.asignarVehiculo(new PedidoVehiculo(0, idPedido, idVehiculo));

        // Actualizar estados del pedido, conductor y vehiculo
        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_POR_ENTREGAR);
        conductorDAO.actualizarDisponibilidad(idConductor, Conductor.DISP_OCUPADO);
        vehiculoDAO.actualizarEstado(idVehiculo, Vehiculo.ESTADO_EN_RUTA);

        return null;
    }

    // ── Admin: marcar como entregado ──────────────────────────────────────────

    /**
     * Marca un pedido como entregado y libera los recursos asignados.
     * El pedido debe estar en estado "Por entregar".
     * Al marcar como entregado:
     *   - El pedido pasa a "Entregado".
     *   - El conductor asignado vuelve a "Disponible".
     *   - El vehiculo asignado vuelve a "Disponible".
     * Despues de esto, el cliente puede calificar el pedido.
     *
     * @return null si la operacion fue exitosa, o mensaje de error
     */
    public String marcarEntregado(int idPedido) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return "Pedido no encontrado.";

        String bloqueado = verificarNoCalificado(p);
        if (bloqueado != null) return bloqueado;

        if (!PedidoGestion.ESTADO_POR_ENTREGAR.equals(p.getEstadoPedido()))
            return "El pedido debe estar en estado 'Por entregar'.";

        // Actualizar el estado del pedido
        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_ENTREGADO);

        // Liberar el conductor asignado a este pedido
        PedidoConductor pc = pedidoDAO.obtenerConductorDePedido(idPedido);
        if (pc != null)
            conductorDAO.actualizarDisponibilidad(pc.getIdConductor(), Conductor.DISP_DISPONIBLE);

        // Liberar el vehiculo asignado a este pedido
        PedidoVehiculo pv = pedidoDAO.obtenerVehiculoDePedido(idPedido);
        if (pv != null)
            vehiculoDAO.actualizarEstado(pv.getIdVehiculo(), Vehiculo.ESTADO_DISPONIBLE);

        return null;
    }

    // ── Cliente: calificar pedido ─────────────────────────────────────────────

    /**
     * Permite al cliente calificar un pedido entregado.
     * Abre el formulario de Google Forms en el navegador del sistema,
     * pasando el ID del pedido como parametro de la URL para identificar
     * la respuesta. Inmediatamente despues marca el pedido como "Calificado"
     * en la base de datos, sin esperar a que el cliente complete el formulario.
     * El pedido queda en estado final y ya no puede modificarse.
     *
     * @return null si la operacion fue exitosa, o mensaje de error
     */
    public String calificarPedido(int idPedido) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return "Pedido no encontrado.";
        if (!PedidoGestion.ESTADO_ENTREGADO.equals(p.getEstadoPedido()))
            return "Solo se pueden calificar pedidos en estado 'Entregado'.";

        // Abrir el formulario en el navegador con el ID del pedido en la URL
        try {
            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE))
                Desktop.getDesktop().browse(new URI(URL_CALIFICACION_BASE + idPedido));
        } catch (Exception ignored) {
            // Si el navegador falla, igual se marca como calificado
        }

        // Marcar el pedido como calificado (estado final e inmutable)
        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_CALIFICADO);
        return null;
    }

    // ── Listas de recursos disponibles para el admin ──────────────────────────

    /** Devuelve los conductores disponibles para el combo de asignacion. */
    public List<Conductor> listarConductoresDisponibles() throws SQLException {
        return conductorDAO.listarDisponibles();
    }

    /** Devuelve los vehiculos disponibles para el combo de asignacion. */
    public List<Vehiculo> listarVehiculosDisponibles() throws SQLException {
        return vehiculoDAO.listarDisponibles();
    }
}
