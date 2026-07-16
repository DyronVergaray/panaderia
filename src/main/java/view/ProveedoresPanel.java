package panaderia.view;

/**
 * ProveedoresPanel.java
 * ---------------------
 * Panel de gestion de proveedores y solicitudes de materia prima.
 * Dividido verticalmente en dos secciones mediante un JSplitPane:
 *
 *   Seccion superior - Proveedores:
 *     CRUD de proveedores (agregar, editar, eliminar) con tabla de listado.
 *
 *   Seccion inferior - Solicitudes:
 *     Tabla con todas las solicitudes de materia prima y sus estados.
 *     Botones para cambiar el estado de una solicitud seleccionada:
 *       - "Marcar Recibido"  : suma la cantidad al stock de la materia prima automaticamente.
 *                              La nueva fecha de entrega es opcional.
 *       - "Marcar Retrasado" : requiere obligatoriamente una nueva fecha estimada de entrega.
 *     El combo de mediciones en el dialogo de nueva solicitud se filtra
 *     automaticamente segun la materia prima seleccionada (peso o volumen).
 */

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

    /** Construye el panel dividido con proveedores arriba y solicitudes abajo. */
    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(ViewUtils.COLOR_FONDO);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT,
            construirPanelProveedores(), construirPanelSolicitudes());
        split.setDividerLocation(260);
        split.setBackground(ViewUtils.COLOR_FONDO);
        add(split, BorderLayout.CENTER);
    }

    /** Construye la seccion superior con la tabla y CRUD de proveedores. */
    private JPanel construirPanelProveedores() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(12, 16, 8, 16));

        p.add(ViewUtils.labelSubtitulo("Proveedores"), BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Direccion", "RUC"};
        modeloProveedores = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (getRowCount() == 0) return Object.class;
                Object valor = getValueAt(0, columnIndex);
                return valor != null ? valor.getClass() : Object.class;
            }
        };
        tablaProveedores = new JTable(modeloProveedores);
        ViewUtils.estilizarTabla(tablaProveedores);
        tablaProveedores.setAutoCreateRowSorter(true); // ordenar asc/desc con clic en el encabezado
        tablaProveedores.getColumnModel().getColumn(0).setMaxWidth(40);
        tablaProveedores.getColumnModel().getColumn(1).setPreferredWidth(200);
        p.add(new JScrollPane(tablaProveedores), BorderLayout.CENTER);

        JPanel pBtn = ViewUtils.panelFondo();
        pBtn.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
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

    /** Construye la seccion inferior con la tabla y acciones de solicitudes. */
    private JPanel construirPanelSolicitudes() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 8));
        p.setBorder(new EmptyBorder(8, 16, 12, 16));

        p.add(ViewUtils.labelSubtitulo("Solicitudes de Materia Prima"), BorderLayout.NORTH);

        String[] cols = {"ID", "Materia", "Proveedor", "Medicion", "Cantidad",
                         "Precio", "F. Solicitud", "F. Est. Entrega", "Estado"};
        modeloSolicitudes = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (getRowCount() == 0) return Object.class;
                Object valor = getValueAt(0, columnIndex);
                return valor != null ? valor.getClass() : Object.class;
            }
        };
        tablaSolicitudes = new JTable(modeloSolicitudes);
        ViewUtils.estilizarTabla(tablaSolicitudes);
        tablaSolicitudes.setAutoCreateRowSorter(true); // ordenar asc/desc con clic en el encabezado
        tablaSolicitudes.getColumnModel().getColumn(0).setMaxWidth(40);
        tablaSolicitudes.getColumnModel().getColumn(1).setPreferredWidth(150);
        tablaSolicitudes.getColumnModel().getColumn(8).setPreferredWidth(90);
        p.add(new JScrollPane(tablaSolicitudes), BorderLayout.CENTER);

        JPanel pBtn = ViewUtils.panelFondo();
        pBtn.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        JButton btnRetrasado = ViewUtils.botonSecundario("Marcar Retrasado");
        JButton btnRecibido  = ViewUtils.botonExito("Marcar Recibido");
        JButton btnAdd       = ViewUtils.botonPrimario("+ Nueva solicitud");
        pBtn.add(btnRefrescar); pBtn.add(btnRetrasado); pBtn.add(btnRecibido); pBtn.add(btnAdd);
        p.add(pBtn, BorderLayout.SOUTH);

        btnRefrescar.addActionListener(e -> cargarSolicitudes());
        btnRecibido.addActionListener(e -> cambiarEstadoSolicitud("Recibido"));
        btnRetrasado.addActionListener(e -> cambiarEstadoSolicitud("Retrasado"));
        btnAdd.addActionListener(e -> dialogoSolicitud());
        return p;
    }

    /** Carga proveedores y solicitudes al inicializar el panel. */
    private void cargarDatos() {
        cargarProveedores();
        cargarSolicitudes();
    }

    /** Recarga la tabla de proveedores desde la base de datos. */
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

    /** Recarga la tabla de solicitudes desde la base de datos. */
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

    /**
     * Cambia el estado de la solicitud seleccionada a "Recibido" o "Retrasado".
     * Para "Retrasado" la nueva fecha es obligatoria.
     * Para "Recibido" la nueva fecha es opcional pero suma el stock automaticamente.
     */
    private void cambiarEstadoSolicitud(String nuevoEstado) {
        int filaVista = tablaSolicitudes.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona una solicitud."); return; }
        int fila = tablaSolicitudes.convertRowIndexToModel(filaVista); // traducir fila visible (ordenada) a fila real del modelo

        int    idSolicitud  = (int)    modeloSolicitudes.getValueAt(fila, 0);
        String estadoActual = (String) modeloSolicitudes.getValueAt(fila, 8);

        if ("Recibido".equals(estadoActual)) {
            ViewUtils.mostrarError(this, "Esta solicitud ya fue recibida.");
            return;
        }

        // Solicitar nueva fecha (obligatoria para Retrasado, opcional para Recibido)
        JTextField txtFecha = ViewUtils.campoTexto(12);
        txtFecha.setToolTipText("AAAA-MM-DD");
        String mensaje = "Recibido".equals(nuevoEstado)
            ? "Nueva fecha estimada de entrega (opcional, AAAA-MM-DD):"
            : "Nueva fecha estimada de entrega (obligatoria, AAAA-MM-DD):";

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridLayout(1, 2, 6, 6));
        dlg.add(ViewUtils.label(mensaje)); dlg.add(txtFecha);

        int res = JOptionPane.showConfirmDialog(this, dlg,
            "Cambiar estado a: " + nuevoEstado,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        // Procesar la fecha ingresada
        Date nuevaFecha = null;
        String fechaStr = txtFecha.getText().trim();
        if (!fechaStr.isEmpty()) {
            try {
                nuevaFecha = Date.valueOf(fechaStr);
            } catch (IllegalArgumentException e) {
                ViewUtils.mostrarError(this, "Formato de fecha invalido. Usa AAAA-MM-DD.");
                return;
            }
        } else if ("Retrasado".equals(nuevoEstado)) {
            ViewUtils.mostrarError(this, "Debe indicar la nueva fecha para marcar como retrasado.");
            return;
        }

        try {
            String error = ctrl.cambiarEstadoSolicitud(idSolicitud, nuevoEstado, nuevaFecha);
            if (error != null) {
                ViewUtils.mostrarError(this, error);
            } else {
                String msg = "Recibido".equals(nuevoEstado)
                    ? "Solicitud recibida. Stock de materia prima actualizado."
                    : "Solicitud marcada como retrasada.";
                ViewUtils.mostrarExito(this, msg);
                cargarSolicitudes();
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Abre dialogo para agregar o editar un proveedor.
     * Si existente es null, es un alta; si tiene datos, es una edicion.
     */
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
        dlg.add(ViewUtils.label("Direccion")); dlg.add(txtDireccion);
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

    /** Obtiene el proveedor de la fila seleccionada y abre el dialogo de edicion. */
    private void editarProveedor() {
        int filaVista = tablaProveedores.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un proveedor."); return; }
        int fila = tablaProveedores.convertRowIndexToModel(filaVista); // traducir fila visible (ordenada) a fila real del modelo
        dialogoProveedor(new ProveedorIdentidad(
            (int)    modeloProveedores.getValueAt(fila, 0),
            (String) modeloProveedores.getValueAt(fila, 1),
            (String) modeloProveedores.getValueAt(fila, 2),
            (String) modeloProveedores.getValueAt(fila, 3)
        ));
    }

    /** Elimina el proveedor seleccionado tras confirmacion. */
    private void eliminarProveedor() {
        int filaVista = tablaProveedores.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un proveedor."); return; }
        int fila = tablaProveedores.convertRowIndexToModel(filaVista); // traducir fila visible (ordenada) a fila real del modelo
        if (!ViewUtils.confirmar(this, "¿Eliminar este proveedor?")) return;
        try {
            ctrl.eliminarProveedor((int) modeloProveedores.getValueAt(fila, 0));
            cargarProveedores();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    /**
     * Abre un dialogo completo para crear una nueva solicitud de materia prima.
     * El combo de mediciones se filtra automaticamente al cambiar la materia
     * seleccionada para mostrar solo las compatibles (peso o volumen).
     */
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

            // Filtrar mediciones compatibles al cambiar la materia seleccionada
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
            filtrarMed.run(); // aplicar filtro inicial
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
            dlg.add(ViewUtils.label("Medicion *"));      dlg.add(cmbMed);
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
            ViewUtils.mostrarError(this, "Formato de fecha invalido. Usa AAAA-MM-DD");
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
