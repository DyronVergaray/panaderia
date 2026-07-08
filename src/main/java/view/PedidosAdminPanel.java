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
import java.util.List;

public class PedidosAdminPanel extends JPanel {

    private final PedidoController pedidoCtrl = new PedidoController();
    private final AdminController  adminCtrl  = new AdminController();

    private JTable            tablaPedidos;
    private DefaultTableModel modeloPedidos;
    private JComboBox<String> cmbFiltro;
    private JButton           btnRefrescar, btnAprobar, btnRechazar,
                              btnAsignarRecursos, btnMarcarEntregado, btnVerPlaneacion;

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

        btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        pTop.add(btnRefrescar);
        add(pTop, BorderLayout.NORTH);

        // ── Tabla de pedidos (no editable) ────────────────────────────────────
        String[] cols = {"#", "Cliente", "Fecha pedido", "Fecha entrega", "Hora", "Tiempo", "Estado"};
        modeloPedidos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaPedidos = new JTable(modeloPedidos);
        ViewUtils.estilizarTabla(tablaPedidos);
        tablaPedidos.getColumnModel().getColumn(0).setMaxWidth(50);
        tablaPedidos.getColumnModel().getColumn(1).setPreferredWidth(160);
        tablaPedidos.getColumnModel().getColumn(6).setPreferredWidth(110);
        add(new JScrollPane(tablaPedidos), BorderLayout.CENTER);

        // ── Botones de accion ─────────────────────────────────────────────────
        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        btnVerPlaneacion   = ViewUtils.botonSecundario("Ver planeacion");
        btnRechazar        = ViewUtils.botonPeligro("Rechazar pedido");
        btnAprobar         = ViewUtils.botonExito("Aprobar pedido");
        btnAsignarRecursos = ViewUtils.botonPrimario("Asignar conductor/vehiculo");
        btnMarcarEntregado = ViewUtils.botonExito("Marcar como entregado");

        pBotones.add(btnVerPlaneacion);
        pBotones.add(btnRechazar);
        pBotones.add(btnAprobar);
        pBotones.add(btnAsignarRecursos);
        pBotones.add(btnMarcarEntregado);
        add(pBotones, BorderLayout.SOUTH);

        // ── Listeners ─────────────────────────────────────────────────────────
        cmbFiltro.addActionListener(e -> cargarPedidos());   // refiltrar al cambiar estado
        btnRefrescar.addActionListener(e -> cargarPedidos());
        btnAprobar.addActionListener(e -> aprobarPedido());
        btnRechazar.addActionListener(e -> rechazarPedido());
        btnAsignarRecursos.addActionListener(e -> asignarRecursos());
        btnMarcarEntregado.addActionListener(e -> marcarEntregado());
        btnVerPlaneacion.addActionListener(e -> verPlaneacion());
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
     * Obtiene el ID del pedido en la fila seleccionada de la tabla.
     * Muestra error y devuelve -1 si no hay ninguna fila seleccionada.
     */
    private int getIdPedidoSeleccionado() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila < 0) {
            ViewUtils.mostrarError(this, "Selecciona un pedido.");
            return -1;
        }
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
     * Muestra combos con conductores y vehiculos disponibles para asignar
     * al pedido seleccionado. El controlador valida que el pedido este "Aprobado".
     */
    private void asignarRecursos() {
        int idPedido = getIdPedidoSeleccionado();
        if (idPedido < 0) return;

        try {
            List<Conductor> conductores = pedidoCtrl.listarConductoresDisponibles();
            List<Vehiculo>  vehiculos   = pedidoCtrl.listarVehiculosDisponibles();

            if (conductores.isEmpty()) {
                ViewUtils.mostrarError(this, "No hay conductores disponibles.");
                return;
            }
            if (vehiculos.isEmpty()) {
                ViewUtils.mostrarError(this, "No hay vehiculos disponibles.");
                return;
            }

            JComboBox<Conductor> cmbCond = new JComboBox<>(conductores.toArray(new Conductor[0]));
            JComboBox<Vehiculo>  cmbVehi = new JComboBox<>(vehiculos.toArray(new Vehiculo[0]));
            cmbCond.setFont(ViewUtils.FUENTE_NORMAL);
            cmbVehi.setFont(ViewUtils.FUENTE_NORMAL);

            JPanel dlg = ViewUtils.panelFondo();
            dlg.setLayout(new GridLayout(2, 2, 8, 8));
            dlg.add(ViewUtils.label("Conductor:")); dlg.add(cmbCond);
            dlg.add(ViewUtils.label("Vehiculo:"));  dlg.add(cmbVehi);

            int result = JOptionPane.showConfirmDialog(this, dlg,
                "Asignar recursos — Pedido #" + idPedido,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (result != JOptionPane.OK_OPTION) return;

            Conductor conductor = (Conductor) cmbCond.getSelectedItem();
            Vehiculo  vehiculo  = (Vehiculo)  cmbVehi.getSelectedItem();

            String error = pedidoCtrl.asignarRecursos(
                idPedido, conductor.getIdConductor(), vehiculo.getIdVehiculo());
            if (error != null) ViewUtils.mostrarError(this, error);
            else {
                ViewUtils.mostrarExito(this, "Recursos asignados. Pedido en estado 'Por entregar'.");
                cargarPedidos();
            }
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
}
