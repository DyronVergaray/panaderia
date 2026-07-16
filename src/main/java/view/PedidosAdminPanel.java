package panaderia.view;

/**
 * PedidosAdminPanel.java
 * ----------------------
 * Panel de gestion de pedidos del administrador.
 * Muestra todos los pedidos del sistema con filtro por estado y
 * permite ejecutar las acciones del flujo de vida de cada pedido.
 *
 * Acciones disponibles:
 *   - Ver planeacion    : abre el PlaneacionDialog para ver/editar las materias del pedido.
 *   - Rechazar pedido   : solo si esta en "Por aprobar". Accion irreversible.
 *   - Aprobar pedido    : valida planeacion y stock, descuenta stock y aprueba.
 *   - Asignar recursos  : asigna conductor y vehiculo a un pedido "Aprobado".
 *   - Marcar entregado  : libera conductor y vehiculo al completar la entrega.
 *
 * El filtro del ComboBox incluye todos los estados posibles incluyendo "Rechazado".
 */

import panaderia.controller.AdminController;
import panaderia.controller.PedidoController;
import panaderia.model.entities.*;
import panaderia.view.utils.ViewUtils;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.Date;
import java.sql.Time;
import java.util.ArrayList;
import java.util.List;

public class PedidosAdminPanel extends JPanel {

    private final PedidoController pedidoCtrl = new PedidoController();
    private final AdminController  adminCtrl  = new AdminController();

    private JTable            tablaPedidos;
    private DefaultTableModel modeloPedidos;
    private javax.swing.table.TableRowSorter<DefaultTableModel> sorterPedidos;
    private JComboBox<String> cmbFiltro;
    private JComboBox<String> cmbOrden;
    private JButton           btnRefrescar, btnAprobar, btnRechazar,
                              btnAsignarRecursos, btnMarcarEntregado, btnVerPlaneacion,
                              btnInfoUsuario;

    public PedidosAdminPanel() {
        initComponents();
        cargarPedidos(); // cargar todos los pedidos al abrir el panel
    }

    /** Construye la barra de filtro, la tabla y los botones de accion. */
    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        // ── Barra superior con filtro por estado ──────────────────────────────
        JPanel pTop = ViewUtils.panelFondo();
        pTop.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pTop.add(ViewUtils.labelSubtitulo("Pedidos  —  Filtro:"));

        // ComboBox con todos los estados posibles del pedido
        cmbFiltro = new JComboBox<>(new String[]{
            "Todos",
            PedidoGestion.ESTADO_POR_APROBAR,
            PedidoGestion.ESTADO_APROBADO,
            PedidoGestion.ESTADO_POR_ENTREGAR,
            PedidoGestion.ESTADO_ENTREGADO,
            PedidoGestion.ESTADO_CALIFICADO,
            PedidoGestion.ESTADO_RECHAZADO
        });
        cmbFiltro.setFont(ViewUtils.FUENTE_NORMAL);
        pTop.add(cmbFiltro);

        // ComboBox de orden: por ID o alfabetico por cliente
        pTop.add(ViewUtils.label("  Orden:"));
        cmbOrden = new JComboBox<>(new String[]{"Por ID", "Alfabetico (Cliente)"});
        cmbOrden.setFont(ViewUtils.FUENTE_NORMAL);
        pTop.add(cmbOrden);

        btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        pTop.add(btnRefrescar);
        add(pTop, BorderLayout.NORTH);

        // ── Tabla de pedidos (no editable) ────────────────────────────────────
        String[] cols = {"#", "Cliente", "Fecha pedido", "Fecha entrega", "Hora", "Tiempo", "Estado"};
        modeloPedidos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            // Solo la columna ID (0) necesita su tipo real para ordenar numericamente.
            // Las demas quedan en Object.class: si se detecta el tipo real de "Hora"
            // (java.sql.Time, que hereda de java.util.Date), Swing usa el renderer
            // de fechas y muestra la fecha interna de Time (siempre 1 ene. 1970),
            // ignorando que solo la hora es un dato valido.
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 && getRowCount() > 0) {
                    Object valor = getValueAt(0, columnIndex);
                    if (valor != null) return valor.getClass();
                }
                return Object.class;
            }
        };
        tablaPedidos = new JTable(modeloPedidos);
        ViewUtils.estilizarTabla(tablaPedidos);

        // Sorter controlado por codigo (no por clic en encabezado), para que el
        // unico punto de entrada al orden sea el ComboBox "Orden" de arriba.
        sorterPedidos = new javax.swing.table.TableRowSorter<>(modeloPedidos);
        tablaPedidos.setRowSorter(sorterPedidos);
        aplicarOrden(); // orden inicial: por ID

        tablaPedidos.getColumnModel().getColumn(0).setMaxWidth(50);
        tablaPedidos.getColumnModel().getColumn(1).setPreferredWidth(160);
        tablaPedidos.getColumnModel().getColumn(6).setPreferredWidth(110);
        add(new JScrollPane(tablaPedidos), BorderLayout.CENTER);

        // ── Botones de accion ─────────────────────────────────────────────────
        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        btnVerPlaneacion   = ViewUtils.botonSecundario("Ver planeacion");
        btnInfoUsuario     = ViewUtils.botonSecundario("Informacion usuario");
        btnRechazar        = ViewUtils.botonPeligro("Rechazar pedido");
        btnAprobar         = ViewUtils.botonExito("Aprobar pedido");
        btnAsignarRecursos = ViewUtils.botonPrimario("Asignar conductor/vehiculo");
        btnMarcarEntregado = ViewUtils.botonExito("Marcar como entregado");

        pBotones.add(btnVerPlaneacion);
        pBotones.add(btnInfoUsuario);
        pBotones.add(btnRechazar);
        pBotones.add(btnAprobar);
        pBotones.add(btnAsignarRecursos);
        pBotones.add(btnMarcarEntregado);
        add(pBotones, BorderLayout.SOUTH);

        // ── Listeners ─────────────────────────────────────────────────────────
        cmbFiltro.addActionListener(e -> cargarPedidos());   // refiltrar al cambiar estado
        cmbOrden.addActionListener(e -> aplicarOrden());     // reordenar al cambiar el orden
        btnRefrescar.addActionListener(e -> cargarPedidos());
        btnAprobar.addActionListener(e -> aprobarPedido());
        btnRechazar.addActionListener(e -> rechazarPedido());
        btnAsignarRecursos.addActionListener(e -> asignarRecursos());
        btnMarcarEntregado.addActionListener(e -> marcarEntregado());
        btnVerPlaneacion.addActionListener(e -> verPlaneacion());
        btnInfoUsuario.addActionListener(e -> verInfoUsuario());
    }

    /**
     * Carga los pedidos segun el filtro seleccionado en el ComboBox.
     * Si el filtro es "Todos", carga todos los pedidos sin restriccion.
     */
    private void cargarPedidos() {
        try {
            String filtro = (String) cmbFiltro.getSelectedItem();
            List<PedidoGestion> lista = "Todos".equals(filtro)
                ? pedidoCtrl.listarTodos()
                : pedidoCtrl.listarPorEstado(filtro);

            modeloPedidos.setRowCount(0);
            for (PedidoGestion p : lista) {
                modeloPedidos.addRow(new Object[]{
                    p.getIdPedido(),
                    p.getNombreCliente(),
                    p.getPedidoFecha(),
                    p.getFechaAsignada(),
                    p.getHoraAsignada(),
                    p.getTiempoEstimado() > 0 ? p.getTiempoEstimado() + " min" : "—",
                    p.getEstadoPedido()
                });
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar pedidos: " + ex.getMessage());
        }
    }

    /**
     * Aplica el orden elegido en el ComboBox "Orden" sobre el sorter de la tabla:
     * columna 0 (#) para "Por ID", columna 1 (Cliente) para "Alfabetico".
     */
    private void aplicarOrden() {
        int col = cmbOrden.getSelectedIndex() == 0 ? 0 : 1;
        sorterPedidos.setSortKeys(List.of(
            new javax.swing.RowSorter.SortKey(col, javax.swing.SortOrder.ASCENDING)));
    }

    /**
     * Obtiene el ID del pedido en la fila seleccionada de la tabla.
     * Muestra error y devuelve -1 si no hay ninguna fila seleccionada.
     */
    private int getIdPedidoSeleccionado() {
        int filaVista = tablaPedidos.getSelectedRow();
        if (filaVista < 0) {
            ViewUtils.mostrarError(this, "Selecciona un pedido.");
            return -1;
        }
        int fila = tablaPedidos.convertRowIndexToModel(filaVista); // traducir fila visible (ordenada) a fila real del modelo
        return (int) modeloPedidos.getValueAt(fila, 0);
    }

    /**
     * Abre un dialogo para que el admin ingrese fecha, hora y tiempo estimado,
     * luego llama al controlador para validar stock y aprobar el pedido.
     * Si hay stock insuficiente, muestra el detalle de las materias que faltan.
     */
    private void aprobarPedido() {
        int idPedido = getIdPedidoSeleccionado();
        if (idPedido < 0) return;

        // Formulario para ingresar los datos de entrega
        JTextField txtFecha  = ViewUtils.campoTexto(12);
        JTextField txtHora   = ViewUtils.campoTexto(8);
        JSpinner   spnTiempo = new JSpinner(new SpinnerNumberModel(30, 1, 1440, 5));
        spnTiempo.setFont(ViewUtils.FUENTE_NORMAL);
        txtFecha.setToolTipText("Formato: AAAA-MM-DD");
        txtHora.setToolTipText("Formato: HH:MM:SS");

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridLayout(3, 2, 8, 8));
        dlg.add(ViewUtils.label("Fecha de entrega (AAAA-MM-DD):")); dlg.add(txtFecha);
        dlg.add(ViewUtils.label("Hora de entrega (HH:MM:SS):"));    dlg.add(txtHora);
        dlg.add(ViewUtils.label("Tiempo estimado (minutos):"));     dlg.add(spnTiempo);

        int result = JOptionPane.showConfirmDialog(this, dlg,
            "Aprobar pedido #" + idPedido, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE);
        if (result != JOptionPane.OK_OPTION) return;

        try {
            Date fecha = Date.valueOf(txtFecha.getText().trim());
            Time hora  = Time.valueOf(txtHora.getText().trim());
            int tiempo = (int) spnTiempo.getValue();

            String error = pedidoCtrl.aprobarPedido(idPedido, fecha, hora, tiempo);
            if (error != null) ViewUtils.mostrarError(this, error);
            else {
                ViewUtils.mostrarExito(this, "Pedido #" + idPedido
                    + " aprobado. Stock de materias primas descontado.");
                cargarPedidos();
            }
        } catch (IllegalArgumentException e) {
            ViewUtils.mostrarError(this, "Formato de fecha/hora invalido. Usa AAAA-MM-DD y HH:MM:SS");
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Solicita confirmacion y rechaza el pedido seleccionado.
     * El controlador verifica que el pedido este en "Por aprobar".
     */
    private void rechazarPedido() {
        int idPedido = getIdPedidoSeleccionado();
        if (idPedido < 0) return;

        if (!ViewUtils.confirmar(this,
                "¿Rechazar el pedido #" + idPedido + "?\nEsta accion no se puede deshacer."))
            return;

        try {
            String error = pedidoCtrl.rechazarPedido(idPedido);
            if (error != null) ViewUtils.mostrarError(this, error);
            else {
                ViewUtils.mostrarExito(this, "Pedido #" + idPedido + " rechazado.");
                cargarPedidos();
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Pregunta primero cuantas asignaciones (parejas conductor/vehiculo) se
     * quieren hacer para el pedido seleccionado, valida que haya suficientes
     * conductores y vehiculos disponibles para cubrir esa cantidad, y luego
     * pide los datos de cada asignacion una por una ("Asignacion 1", "Asignacion 2", ...).
     * En cada paso se descartan de los combos los conductores/vehiculos ya
     * elegidos en asignaciones previas de esta misma tanda, para no repetirlos.
     * El controlador valida que el pedido este "Aprobado".
     */
    private void asignarRecursos() {
        int idPedido = getIdPedidoSeleccionado();
        if (idPedido < 0) return;

        try {
            List<Conductor> conductoresDisp = pedidoCtrl.listarConductoresDisponibles();
            List<Vehiculo>  vehiculosDisp   = pedidoCtrl.listarVehiculosDisponibles();

            if (conductoresDisp.isEmpty()) {
                ViewUtils.mostrarError(this, "No hay conductores disponibles.");
                return;
            }
            if (vehiculosDisp.isEmpty()) {
                ViewUtils.mostrarError(this, "No hay vehiculos disponibles.");
                return;
            }

            int maxAsignaciones = Math.min(conductoresDisp.size(), vehiculosDisp.size());

            // ── Paso 1: preguntar cuantas asignaciones se quieren hacer ───────────
            JSpinner spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, maxAsignaciones, 1));
            spnCantidad.setFont(ViewUtils.FUENTE_NORMAL);

            JPanel dlgCantidad = ViewUtils.panelFondo();
            dlgCantidad.setLayout(new GridLayout(2, 2, 8, 8));
            dlgCantidad.add(ViewUtils.label("Cuantas asignaciones deseas hacer:"));
            dlgCantidad.add(spnCantidad);
            dlgCantidad.add(ViewUtils.label("Disponibles:"));
            dlgCantidad.add(ViewUtils.label(
                conductoresDisp.size() + " conductor(es), " + vehiculosDisp.size() + " vehiculo(s)"));

            int resCantidad = JOptionPane.showConfirmDialog(this, dlgCantidad,
                "Asignar recursos — Pedido #" + idPedido,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (resCantidad != JOptionPane.OK_OPTION) return;

            int cantidad = (int) spnCantidad.getValue();

            // No deberia ocurrir porque el spinner ya limita el maximo, pero se
            // valida igual por seguridad ante datos que hayan cambiado.
            if (cantidad > conductoresDisp.size() || cantidad > vehiculosDisp.size()) {
                ViewUtils.mostrarError(this, "No hay suficientes conductores y/o vehiculos "
                    + "disponibles para " + cantidad + " asignacion(es).");
                return;
            }

            // Listas de trabajo de las que se van descartando los ya asignados
            List<Conductor> conductoresRestantes = new ArrayList<>(conductoresDisp);
            List<Vehiculo>  vehiculosRestantes   = new ArrayList<>(vehiculosDisp);

            // Registro de lo ya asignado en esta tanda, para poder revertirlo
            // completo si el admin cancela o si algo falla a mitad de camino
            // (todo o nada: o se completan todas las asignaciones, o ninguna).
            List<Conductor> conductoresAsignados = new ArrayList<>();
            List<Vehiculo>  vehiculosAsignados   = new ArrayList<>();

            boolean cancelado = false;
            int realizadas = 0;
            for (int i = 1; i <= cantidad; i++) {
                if (conductoresRestantes.isEmpty() || vehiculosRestantes.isEmpty()) {
                    ViewUtils.mostrarError(this, "Ya no hay conductores y/o vehiculos "
                        + "disponibles para continuar con la asignacion " + i + ". "
                        + "Se cancelara toda la operacion.");
                    cancelado = true;
                    break;
                }

                JComboBox<Conductor> cmbCond = new JComboBox<>(conductoresRestantes.toArray(new Conductor[0]));
                JComboBox<Vehiculo>  cmbVehi = new JComboBox<>(vehiculosRestantes.toArray(new Vehiculo[0]));
                cmbCond.setFont(ViewUtils.FUENTE_NORMAL);
                cmbVehi.setFont(ViewUtils.FUENTE_NORMAL);

                JPanel dlg = ViewUtils.panelFondo();
                dlg.setLayout(new GridLayout(2, 2, 8, 8));
                dlg.add(ViewUtils.label("Conductor:")); dlg.add(cmbCond);
                dlg.add(ViewUtils.label("Vehiculo:"));  dlg.add(cmbVehi);

                int result = JOptionPane.showConfirmDialog(this, dlg,
                    "Asignacion " + i + " de " + cantidad + " — Pedido #" + idPedido,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                if (result != JOptionPane.OK_OPTION) {
                    cancelado = true;
                    break;
                }

                Conductor conductor = (Conductor) cmbCond.getSelectedItem();
                Vehiculo  vehiculo  = (Vehiculo)  cmbVehi.getSelectedItem();

                // Mientras se hace la tanda, ninguna asignacion cambia el estado
                // del pedido todavia; recien se actualiza a "Por entregar" al
                // final, una vez confirmado que se completaron todas.
                String error = pedidoCtrl.asignarRecursos(
                    idPedido, conductor.getIdConductor(), vehiculo.getIdVehiculo(), false);
                if (error != null) {
                    ViewUtils.mostrarError(this, "Asignacion " + i + ": " + error
                        + " Se cancelara toda la operacion.");
                    cancelado = true;
                    break;
                }

                // Descartar el conductor y vehiculo ya usados para las siguientes asignaciones
                conductoresRestantes.remove(conductor);
                vehiculosRestantes.remove(vehiculo);
                conductoresAsignados.add(conductor);
                vehiculosAsignados.add(vehiculo);
                realizadas++;
            }

            if (cancelado) {
                // Revertir TODO lo que ya se habia registrado en esta tanda:
                // el pedido no habia cambiado de estado todavia (sigue "Aprobado"),
                // asi que solo hace falta deshacer las asignaciones ya guardadas.
                for (int j = 0; j < conductoresAsignados.size(); j++) {
                    pedidoCtrl.revertirAsignacion(idPedido,
                        conductoresAsignados.get(j).getIdConductor(),
                        vehiculosAsignados.get(j).getIdVehiculo());
                }
                if (realizadas > 0) {
                    ViewUtils.mostrarError(this, "Se cancelo la operacion. Ningun cambio fue "
                        + "aplicado: el pedido se mantiene en 'Aprobado' y los conductores/vehiculos "
                        + "quedaron nuevamente disponibles.");
                } else {
                    ViewUtils.mostrarError(this, "Se cancelo la operacion. El pedido se mantiene en 'Aprobado'.");
                }
                cargarPedidos();
                return;
            }

            // Se completaron todas las asignaciones: recien ahora se marca el
            // pedido como "Por entregar", en una sola actualizacion final.
            String errorFinal = pedidoCtrl.confirmarAsignaciones(idPedido);
            if (errorFinal != null) {
                ViewUtils.mostrarError(this, errorFinal);
            } else {
                ViewUtils.mostrarExito(this, realizadas + " asignacion(es) realizada(s). "
                    + "Pedido en estado 'Por entregar'.");
            }
            cargarPedidos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Marca el pedido seleccionado como entregado tras confirmacion del admin.
     * Libera automaticamente el conductor y el vehiculo asignados.
     */
    private void marcarEntregado() {
        int idPedido = getIdPedidoSeleccionado();
        if (idPedido < 0) return;
        if (!ViewUtils.confirmar(this, "¿Marcar pedido #" + idPedido + " como entregado?")) return;

        try {
            String error = pedidoCtrl.marcarEntregado(idPedido);
            if (error != null) ViewUtils.mostrarError(this, error);
            else {
                ViewUtils.mostrarExito(this, "Pedido marcado como entregado.");
                cargarPedidos();
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Abre el PlaneacionDialog para ver y editar las materias primas
     * planificadas del pedido seleccionado.
     */
    private void verPlaneacion() {
        int idPedido = getIdPedidoSeleccionado();
        if (idPedido < 0) return;
        new PlaneacionDialog(SwingUtilities.getWindowAncestor(this), idPedido, adminCtrl);
    }

    /**
     * Muestra un dialogo con el email, telefono y direccion del cliente
     * dueño del pedido seleccionado.
     */
    private void verInfoUsuario() {
        int idPedido = getIdPedidoSeleccionado();
        if (idPedido < 0) return;

        try {
            UsuarioPerfil u = pedidoCtrl.obtenerUsuarioDePedido(idPedido);
            if (u == null) {
                ViewUtils.mostrarError(this, "No se encontro el usuario de este pedido.");
                return;
            }

            String mensaje = "Cliente: " + u.getPrimerNombre() + " " + u.getPrimerApellido() + "\n"
                            + "Email: " + u.getEmail() + "\n"
                            + "Telefono: " + u.getTelefono() + "\n"
                            + "Direccion: " + u.getDireccion();

            JOptionPane.showMessageDialog(this, mensaje,
                "Informacion del usuario — Pedido #" + idPedido,
                JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al obtener la informacion del usuario: " + ex.getMessage());
        }
    }
}
