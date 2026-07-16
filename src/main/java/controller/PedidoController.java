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
 *   - Calificar pedidos: abre el formulario externo y, cuando se detecta
 *     realmente la respuesta en MongoDB, marca el pedido como calificado.
 *   - Garantizar que los pedidos calificados sean inmutables (ningun cambio posterior).
 */

import panaderia.model.dao.ConductorDAO;
import panaderia.model.dao.EncuestaMongoDAO;
import panaderia.model.dao.MateriaPrimaDAO;
import panaderia.model.dao.PedidoDAO;
import panaderia.model.dao.UsuarioDAO;
import panaderia.model.dao.VehiculoDAO;
import panaderia.model.entities.*;
import java.awt.Desktop;
import java.math.BigDecimal;
import java.net.URI;
import java.sql.Date;
import java.sql.SQLException;
import java.sql.Time;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

public class PedidoController {

    // URL del formulario de calificacion con el ID del pedido como parametro
    private static final String URL_CALIFICACION_BASE =
        "https://docs.google.com/forms/d/e/1FAIpQLSdJhoGARdGi1Yl8TbmV4Iarx-n61MqCc63yLvcJrUj6soErDQ/viewform?usp=pp_url&entry.1217124704=";

    // Verificacion periodica de la respuesta en Mongo: cada 5 seg, hasta 30 min
    private static final int INTERVALO_VERIFICACION_SEGUNDOS = 5;
    private static final int MAX_INTENTOS_VERIFICACION       = 360; // 5s x 360 = 30 min

    // Hilo unico en segundo plano (daemon) compartido para todas las verificaciones
    private static final ScheduledExecutorService VERIFICADOR = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "verificador-calificacion");
        t.setDaemon(true);
        return t;
    });

    private final PedidoDAO        pedidoDAO    = new PedidoDAO();
    private final ConductorDAO     conductorDAO = new ConductorDAO();
    private final VehiculoDAO      vehiculoDAO  = new VehiculoDAO();
    private final MateriaPrimaDAO  materiaDAO   = new MateriaPrimaDAO();
    private final EncuestaMongoDAO encuestaDAO  = new EncuestaMongoDAO();
    private final UsuarioDAO       usuarioDAO   = new UsuarioDAO();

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

    /**
     * Obtiene los datos completos del usuario (cliente) dueño de un pedido.
     * Se usa en el panel de admin para mostrar email, telefono y direccion.
     * @return UsuarioPerfil del cliente, o null si el pedido o el cliente no existen
     */
    public UsuarioPerfil obtenerUsuarioDePedido(int idPedido) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return null;
        return usuarioDAO.buscarPorId(p.getIdCliente());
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
        return asignarRecursos(idPedido, idConductor, idVehiculo, true);
    }

    /**
     * Igual que asignarRecursos(idPedido, idConductor, idVehiculo), pero permite
     * indicar si esta es la ULTIMA asignacion de una tanda de varias (parametro
     * actualizarEstado). Esto es necesario cuando el admin quiere asignar mas de
     * un conductor/vehiculo al mismo pedido: si cada asignacion cambiara el
     * estado a "Por entregar" de inmediato, las siguientes fallarian porque el
     * pedido ya no estaria en "Aprobado". Por eso:
     *   - actualizarEstado = false -> registra la asignacion pero deja el pedido
     *     en "Aprobado" para poder seguir asignando mas recursos.
     *   - actualizarEstado = true  -> registra la asignacion y recien ahi cambia
     *     el pedido a "Por entregar" (se usa en la ultima asignacion de la tanda).
     *
     * @return null si la asignacion fue exitosa, o mensaje de error
     */
    public String asignarRecursos(int idPedido, int idConductor, int idVehiculo,
                                  boolean actualizarEstado) throws SQLException {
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

        // El conductor y vehiculo quedan ocupados de inmediato en cualquier caso
        conductorDAO.actualizarDisponibilidad(idConductor, Conductor.DISP_OCUPADO);
        vehiculoDAO.actualizarEstado(idVehiculo, Vehiculo.ESTADO_EN_RUTA);

        // El estado del pedido solo se actualiza cuando se indica explicitamente
        // (es decir, en la ultima asignacion de la tanda)
        if (actualizarEstado)
            pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_POR_ENTREGAR);

        return null;
    }

    /**
     * Revierte una asignacion de conductor/vehiculo ya registrada: elimina las
     * filas en Pedido_Conductor y Pedido_Vehiculo, y regresa al conductor y al
     * vehiculo a "Disponible". El estado del pedido NO se toca aqui, ya que
     * mientras se esta haciendo una tanda de varias asignaciones el pedido se
     * mantiene en "Aprobado" hasta la ultima (ver asignarRecursos con el
     * parametro actualizarEstado).
     *
     * Se usa cuando el admin cancela a mitad de una tanda de varias
     * asignaciones, para que no quede ningun cambio a medias: todo o nada.
     */
    public void revertirAsignacion(int idPedido, int idConductor, int idVehiculo) throws SQLException {
        pedidoDAO.eliminarAsignacionConductor(idPedido, idConductor);
        pedidoDAO.eliminarAsignacionVehiculo(idPedido, idVehiculo);
        conductorDAO.actualizarDisponibilidad(idConductor, Conductor.DISP_DISPONIBLE);
        vehiculoDAO.actualizarEstado(idVehiculo, Vehiculo.ESTADO_DISPONIBLE);
    }

    /**
     * Confirma una tanda de varias asignaciones ya registradas con
     * asignarRecursos(..., false): recien aqui se cambia el pedido de
     * "Aprobado" a "Por entregar". Se llama solo cuando TODAS las
     * asignaciones de la tanda se completaron con exito (si el admin
     * cancela o alguna falla, se usa revertirAsignacion() en su lugar
     * y el pedido se mantiene en "Aprobado" sin necesidad de llamar esto).
     *
     * @return null si se confirmo correctamente, o mensaje de error
     */
    public String confirmarAsignaciones(int idPedido) throws SQLException {
        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null) return "Pedido no encontrado.";
        if (!PedidoGestion.ESTADO_APROBADO.equals(p.getEstadoPedido()))
            return "El pedido ya no esta en estado 'Aprobado'.";
        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_POR_ENTREGAR);
        return null;
    }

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

        // Liberar todos los conductores asignados a este pedido
        List<PedidoConductor> conductoresAsignados = pedidoDAO.obtenerConductoresDePedido(idPedido);
        for (PedidoConductor pc : conductoresAsignados)
            conductorDAO.actualizarDisponibilidad(pc.getIdConductor(), Conductor.DISP_DISPONIBLE);

        // Liberar todos los vehiculos asignados a este pedido
        List<PedidoVehiculo> vehiculosAsignados = pedidoDAO.obtenerVehiculosDePedido(idPedido);
        for (PedidoVehiculo pv : vehiculosAsignados)
            vehiculoDAO.actualizarEstado(pv.getIdVehiculo(), Vehiculo.ESTADO_DISPONIBLE);

        return null;
    }

    // ── Cliente: calificar pedido ─────────────────────────────────────────────

    /**
     * Permite al cliente calificar un pedido entregado.
     * Abre el formulario de Google Forms en el navegador del sistema,
     * pasando el ID del pedido como parametro de la URL para identificar
     * la respuesta.
     *
     * IMPORTANTE: a diferencia de antes, el pedido YA NO se marca como
     * "Calificado" de inmediato al abrir el formulario. En su lugar, se
     * programa una verificacion periodica en segundo plano (cada 5 seg,
     * hasta 30 min) que revisa MongoDB y recien marca el pedido como
     * calificado cuando detecta que la respuesta realmente llego. Esto
     * evita marcar pedidos como calificados cuando el cliente abre el
     * formulario pero no llega a completarlo.
     *
     * @return null si el formulario se abrio correctamente, o mensaje de error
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
            // Si el navegador falla, igual se programa la verificacion:
            // el cliente puede completar el formulario manualmente despues.
        }

        programarVerificacionCalificacion(idPedido);
        return null;
    }

    /**
     * Construye la URL completa del formulario de calificacion para un
     * pedido especifico, con su ID como parametro. Usada por la vista para
     * ofrecer formas adicionales de acceso al formulario (link, QR, codigo
     * de barras), complementando el auto-redirect que ya hace calificarPedido().
     */
    public String obtenerUrlCalificacion(int idPedido) {
        return URL_CALIFICACION_BASE + idPedido;
    }

    /**
     * Revisa AHORA MISMO (sin esperar al ciclo de 5 seg) si ya existe una
     * respuesta en MongoDB para este pedido, y si es asi lo marca como
     * "Calificado". Util para un boton "Verificar calificacion" en la vista,
     * o para revisar manualmente pedidos que quedaron pendientes de una
     * sesion anterior (por ejemplo si se cerro la aplicacion antes de que
     * el verificador en segundo plano detectara la respuesta).
     *
     * @return true si se detecto la respuesta y el pedido quedo calificado
     */
    public boolean verificarYMarcarCalificado(int idPedido) throws SQLException {
        if (!encuestaDAO.existeRespuestaParaPedido(idPedido)) return false;

        PedidoGestion p = pedidoDAO.buscarPorId(idPedido);
        if (p == null || !PedidoGestion.ESTADO_ENTREGADO.equals(p.getEstadoPedido())) return false;

        pedidoDAO.actualizarEstado(idPedido, PedidoGestion.ESTADO_CALIFICADO);
        return true;
    }

    /**
     * Programa la verificacion periodica en segundo plano para un pedido:
     * cada INTERVALO_VERIFICACION_SEGUNDOS consulta MongoDB, y en cuanto
     * detecta la respuesta (o se alcanza el limite de intentos) se detiene
     * sola. No bloquea la interfaz: corre en un hilo daemon compartido.
     */
    private void programarVerificacionCalificacion(int idPedido) {
        final ScheduledFuture<?>[] futuroRef = new ScheduledFuture<?>[1];
        final int[] intentos = {0};

        futuroRef[0] = VERIFICADOR.scheduleAtFixedRate(() -> {
            intentos[0]++;
            try {
                boolean marcado = verificarYMarcarCalificado(idPedido);
                if (marcado || intentos[0] >= MAX_INTENTOS_VERIFICACION) {
                    futuroRef[0].cancel(false);
                }
            } catch (SQLException e) {
                System.err.println("Error verificando calificacion del pedido #" + idPedido
                    + ": " + e.getMessage());
            }
        }, INTERVALO_VERIFICACION_SEGUNDOS, INTERVALO_VERIFICACION_SEGUNDOS, TimeUnit.SECONDS);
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
