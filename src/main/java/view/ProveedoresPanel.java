package panaderia.view;

import panaderia.controller.AdminController;
import panaderia.model.entities.*;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.util.List;

public class ProveedoresPanel extends JPanel {

    private final AdminController ctrl = new AdminController();

    private JTable            tablaProveedores;
    private DefaultTableModel modeloProveedores;

    private JTable            tablaSolicitudes;
    private DefaultTableModel modeloSolicitudes;

    public ProveedoresPanel() {
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(ViewUtils.COLOR_FONDO);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            construirPanelProveedores(), construirPanelSolicitudes());
        split.setDividerLocation(260);
        split.setBackground(ViewUtils.COLOR_FONDO);
        add(split, BorderLayout.CENTER);
    }

    // ── Panel Proveedores ─────────────────────────────────────────────────────

    private JPanel construirPanelProveedores() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(12, 16, 8, 16));

        p.add(ViewUtils.labelSubtitulo("Proveedores"), BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Dirección", "RUC"};
        modeloProveedores = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaProveedores = new JTable(modeloProveedores);
        ViewUtils.estilizarTabla(tablaProveedores);
        tablaProveedores.getColumnModel().getColumn(0).setMaxWidth(40);
        tablaProveedores.getColumnModel().getColumn(1).setPreferredWidth(200);
        p.add(new JScrollPane(tablaProveedores), BorderLayout.CENTER);

        JPanel pBtn = ViewUtils.panelFondo();
        pBtn.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefrescar = ViewUtils.botonSecundario("↻ Refrescar");
        JButton btnElim      = ViewUtils.botonPeligro("Eliminar");
        JButton btnEdit      = ViewUtils.botonSecundario("Editar");
        JButton btnAdd       = ViewUtils.botonPrimario("+ Agregar proveedor");
        pBtn.add(btnRefrescar); pBtn.add(btnElim); pBtn.add(btnEdit); pBtn.add(btnAdd);
        p.add(pBtn, BorderLayout.SOUTH);

        btnRefrescar.addActionListener(e -> cargarProveedores());
        btnAdd.addActionListener(e -> dialogoProveedor(null));
        btnEdit.addActionListener(e -> editarProveedor());
        btnElim.addActionListener(e -> eliminarProveedor());
        return p;
    }

    // ── Panel Solicitudes ─────────────────────────────────────────────────────

    private JPanel construirPanelSolicitudes() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(8, 16, 12, 16));

        p.add(ViewUtils.labelSubtitulo("Solicitudes de Materia Prima"), BorderLayout.NORTH);

        String[] cols = {"ID", "Materia", "Proveedor", "Medición", "Cantidad",
                         "Precio", "F. Solicitud", "F. Est. Entrega", "Estado"};
        modeloSolicitudes = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaSolicitudes = new JTable(modeloSolicitudes);
        ViewUtils.estilizarTabla(tablaSolicitudes);
        tablaSolicitudes.getColumnModel().getColumn(0).setMaxWidth(40);
        tablaSolicitudes.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablaSolicitudes.getColumnModel().getColumn(8).setPreferredWidth(90);
        p.add(new JScrollPane(tablaSolicitudes), BorderLayout.CENTER);

        JPanel pBtn = ViewUtils.panelFondo();
        pBtn.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefrescar = ViewUtils.botonSecundario("↻ Refrescar");
        JButton btnRetrasado = ViewUtils.botonSecundario("Marcar Retrasado");
        JButton btnRecibido  = ViewUtils.botonExito("✔ Marcar Recibido");
        JButton btnAdd       = ViewUtils.botonPrimario("+ Nueva solicitud");
        pBtn.add(btnRefrescar); pBtn.add(btnRetrasado); pBtn.add(btnRecibido); pBtn.add(btnAdd);
        p.add(pBtn, BorderLayout.SOUTH);

        btnRefrescar.addActionListener(e -> cargarSolicitudes());
        btnRecibido.addActionListener(e -> cambiarEstadoSolicitud("Recibido"));
        btnRetrasado.addActionListener(e -> cambiarEstadoSolicitud("Retrasado"));
        btnAdd.addActionListener(e -> dialogoSolicitud());
        return p;
    }

    // ── Carga de datos ────────────────────────────────────────────────────────

    private void cargarDatos() {
        cargarProveedores();
        cargarSolicitudes();
    }

    private void cargarProveedores() {
        try {
            List<ProveedorIdentidad> lista = ctrl.listarProveedores();
            modeloProveedores.setRowCount(0);
            for (ProveedorIdentidad pr : lista)
                modeloProveedores.addRow(new Object[]{
                    pr.getIdProveedor(), pr.getNombreProveedor(),
                    pr.getDireccionProveedor(), pr.getRucProveedor()
                });
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar proveedores: " + ex.getMessage());
        }
    }

    private void cargarSolicitudes() {
        try {
            List<ProveedorSolicitud> lista = ctrl.listarSolicitudes();
            modeloSolicitudes.setRowCount(0);
            for (ProveedorSolicitud s : lista)
                modeloSolicitudes.addRow(new Object[]{
                    s.getIdSolicitud(), s.getNombreMateria(), s.getNombreProveedor(),
                    s.getNombreMedicion(), s.getCantidadProductoSoli(),
                    "S/ " + s.getPrecioSolicitud(), s.getFechaSolicitado(),
                    s.getFechaEstimadaEntrega(), s.getEstadoSolicitud()
                });
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar solicitudes: " + ex.getMessage());
        }
    }

    // ── Acciones ──────────────────────────────────────────────────────────────

    private void cambiarEstadoSolicitud(String nuevoEstado) {
        int fila = tablaSolicitudes.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona una solicitud."); return; }

        int    idSolicitud    = (int)    modeloSolicitudes.getValueAt(fila, 0);
        String estadoActual   = (String) modeloSolicitudes.getValueAt(fila, 8);

        if ("Recibido".equals(estadoActual)) {
            ViewUtils.mostrarError(this, "Esta solicitud ya fue recibida.");
            return;
        }

        Date nuevaFecha = null;

        // Para "Retrasado" la nueva fecha es obligatoria; para "Recibido" es opcional
        if ("Retrasado".equals(nuevoEstado) || "Recibido".equals(nuevoEstado)) {
            JTextField txtFecha = ViewUtils.campoTexto(12);
            txtFecha.setToolTipText("AAAA-MM-DD");

            String mensaje = "Recibido".equals(nuevoEstado)
                ? "Nueva fecha estimada de entrega (opcional, AAAA-MM-DD):"
                : "Nueva fecha estimada de entrega (obligatoria, AAAA-MM-DD):";

            JPanel dlg = ViewUtils.panelFondo();
            dlg.setLayout(new GridLayout(2, 2, 6, 6));
            dlg.add(ViewUtils.label(mensaje)); dlg.add(txtFecha);

            int res = JOptionPane.showConfirmDialog(this, dlg,
                "Cambiar estado a: " + nuevoEstado,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;

            String fechaStr = txtFecha.getText().trim();
            if (!fechaStr.isEmpty()) {
                try {
                    nuevaFecha = Date.valueOf(fechaStr);
                } catch (IllegalArgumentException e) {
                    ViewUtils.mostrarError(this, "Formato de fecha inválido. Usa AAAA-MM-DD.");
                    return;
                }
            } else if ("Retrasado".equals(nuevoEstado)) {
                ViewUtils.mostrarError(this, "Debe indicar la nueva fecha para marcar como retrasado.");
                return;
            }
        }

        try {
            String error = ctrl.cambiarEstadoSolicitud(idSolicitud, nuevoEstado, nuevaFecha);
            if (error != null) {
                ViewUtils.mostrarError(this, error);
            } else {
                String msg = "Recibido".equals(nuevoEstado)
                    ? "Solicitud marcada como recibida. Stock actualizado."
                    : "Solicitud marcada como retrasada.";
                ViewUtils.mostrarExito(this, msg);
                cargarSolicitudes();
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    private void dialogoProveedor(ProveedorIdentidad existente) {
        JTextField txtNombre    = ViewUtils.campoTexto(20);
        JTextField txtDireccion = ViewUtils.campoTexto(25);
        JTextField txtRuc       = ViewUtils.campoTexto(15);

        if (existente != null) {
            txtNombre.setText(existente.getNombreProveedor());
            txtDireccion.setText(existente.getDireccionProveedor());
            txtRuc.setText(existente.getRucProveedor());
        }

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridLayout(6, 2, 6, 6));
        dlg.add(ViewUtils.label("Nombre *")); dlg.add(txtNombre);
        dlg.add(ViewUtils.label("Dirección")); dlg.add(txtDireccion);
        dlg.add(ViewUtils.label("RUC *")); dlg.add(txtRuc);

        int res = JOptionPane.showConfirmDialog(this, dlg,
            existente == null ? "Agregar proveedor" : "Editar proveedor",
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String error = existente == null
                ? ctrl.agregarProveedor(txtNombre.getText(), txtDireccion.getText(), txtRuc.getText())
                : ctrl.editarProveedor(existente.getIdProveedor(),
                    txtNombre.getText(), txtDireccion.getText(), txtRuc.getText());
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarProveedores();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    private void editarProveedor() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un proveedor."); return; }
        dialogoProveedor(new ProveedorIdentidad(
            (int)    modeloProveedores.getValueAt(fila, 0),
            (String) modeloProveedores.getValueAt(fila, 1),
            (String) modeloProveedores.getValueAt(fila, 2),
            (String) modeloProveedores.getValueAt(fila, 3)
        ));
    }

    private void eliminarProveedor() {
        int fila = tablaProveedores.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un proveedor."); return; }
        if (!ViewUtils.confirmar(this, "¿Eliminar este proveedor?")) return;
        try {
            ctrl.eliminarProveedor((int) modeloProveedores.getValueAt(fila, 0));
            cargarProveedores();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    private void dialogoSolicitud() {
        try {
            List<MateriaPrima>       materias    = ctrl.listarMateriasPrimas();
            List<ProveedorIdentidad> proveedores = ctrl.listarProveedores();
            List<Medicion>           mediciones  = ctrl.listarMediciones();

            if (materias.isEmpty())    { ViewUtils.mostrarError(this, "No hay materias primas."); return; }
            if (proveedores.isEmpty()) { ViewUtils.mostrarError(this, "No hay proveedores."); return; }

            JComboBox<MateriaPrima>       cmbMat  = new JComboBox<>(materias.toArray(new MateriaPrima[0]));
            JComboBox<ProveedorIdentidad> cmbProv = new JComboBox<>(proveedores.toArray(new ProveedorIdentidad[0]));
            JComboBox<Medicion>           cmbMed  = new JComboBox<>();
            cmbMat.setFont(ViewUtils.FUENTE_NORMAL);
            cmbProv.setFont(ViewUtils.FUENTE_NORMAL);
            cmbMed.setFont(ViewUtils.FUENTE_NORMAL);

            Runnable filtrarMed = () -> {
                MateriaPrima sel = (MateriaPrima) cmbMat.getSelectedItem();
                if (sel == null) return;
                cmbMed.removeAllItems();
                Medicion base = new Medicion(sel.getIdMedicion(), "");
                for (Medicion m : mediciones) {
                    Medicion c = new Medicion(m.getIdMedicion(), "");
                    if ((base.esPeso() && c.esPeso()) || (base.esVolumen() && c.esVolumen()))
                        cmbMed.addItem(m);
                }
            };
            filtrarMed.run();
            cmbMat.addActionListener(e -> filtrarMed.run());

            JTextField txtCantidad = ViewUtils.campoTexto(10);
            JTextField txtPrecio   = ViewUtils.campoTexto(10);
            JTextField txtFechaSol = ViewUtils.campoTexto(12);
            JTextField txtFechaEst = ViewUtils.campoTexto(12);
            JTextField txtEstado   = ViewUtils.campoTexto(16);
            txtFechaSol.setToolTipText("AAAA-MM-DD");
            txtFechaEst.setToolTipText("AAAA-MM-DD");
            txtEstado.setText("Pendiente");

            JPanel dlg = ViewUtils.panelFondo();
            dlg.setLayout(new GridLayout(8, 2, 6, 6));
            dlg.add(ViewUtils.label("Materia prima *")); dlg.add(cmbMat);
            dlg.add(ViewUtils.label("Proveedor *"));     dlg.add(cmbProv);
            dlg.add(ViewUtils.label("Medición *"));      dlg.add(cmbMed);
            dlg.add(ViewUtils.label("Cantidad *"));      dlg.add(txtCantidad);
            dlg.add(ViewUtils.label("Precio (S/) *"));   dlg.add(txtPrecio);
            dlg.add(ViewUtils.label("F. solicitud *"));  dlg.add(txtFechaSol);
            dlg.add(ViewUtils.label("F. est. entrega")); dlg.add(txtFechaEst);
            dlg.add(ViewUtils.label("Estado *"));        dlg.add(txtEstado);

            int res = JOptionPane.showConfirmDialog(this, dlg, "Nueva solicitud",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;

            MateriaPrima       mat  = (MateriaPrima)       cmbMat.getSelectedItem();
            ProveedorIdentidad prov = (ProveedorIdentidad) cmbProv.getSelectedItem();
            Medicion           med  = (Medicion)           cmbMed.getSelectedItem();

            Date fechaSol = Date.valueOf(txtFechaSol.getText().trim());
            Date fechaEst = txtFechaEst.getText().trim().isEmpty()
                ? null : Date.valueOf(txtFechaEst.getText().trim());

            ProveedorSolicitud s = new ProveedorSolicitud(0,
                mat.getIdMateriaP(), prov.getIdProveedor(), med.getIdMedicion(),
                txtCantidad.getText().trim(),
                new BigDecimal(txtPrecio.getText().trim()),
                fechaSol, fechaEst, txtEstado.getText().trim());

            String error = ctrl.crearSolicitud(s);
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarSolicitudes();

        } catch (IllegalArgumentException e) {
            ViewUtils.mostrarError(this, "Formato de fecha inválido. Usa AAAA-MM-DD");
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
