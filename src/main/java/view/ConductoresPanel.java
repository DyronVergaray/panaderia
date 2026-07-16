package panaderia.view;

/**
 * ConductoresPanel.java
 * ---------------------
 * Panel de gestion de conductores dentro del AdminFrame.
 *
 * Funcionalidades:
 *   - Tabla con todos los conductores y su disponibilidad actual.
 *     Se puede ordenar por cualquier columna (ascendente/descendente)
 *     haciendo clic en su encabezado.
 *   - Boton para agregar un nuevo conductor (siempre inicia como "Disponible").
 *   - Boton para editar datos personales de un conductor existente.
 *   - Boton para eliminar un conductor.
 *   - Boton "Disponible": cambia la disponibilidad a "Disponible" (para reactivar
 *     un conductor marcado como "No disponible").
 *   - Boton "No disponible": marca al conductor como inactivo temporalmente
 *     (por enfermedad u otra razon).
 *   - Regla de negocio: si el conductor esta "Ocupado" en una entrega activa,
 *     el admin NO puede cambiarlo manualmente; el sistema lo libera al entregar.
 *   - Boton "Refrescar" para recargar la tabla desde la base de datos.
 */

import panaderia.controller.AdminController;
import panaderia.model.entities.Conductor;
import panaderia.view.utils.ViewUtils;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ConductoresPanel extends JPanel {

    private final AdminController ctrl = new AdminController();

    private JTable            tabla;
    private DefaultTableModel modelo;
    private JButton           btnAgregar, btnEditar, btnEliminar,
                              btnDisponible, btnNoDisponible;

    public ConductoresPanel() {
        initComponents();
        cargarDatos();
    }

    /** Construye la tabla y los botones de gestion de conductores. */
    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(ViewUtils.labelSubtitulo("Gestion de Conductores"), BorderLayout.NORTH);

        // Tabla de conductores (no editable directamente)
        String[] cols = {"ID", "Nombre", "Apellido", "Apellido 2", "Telefono", "Disponibilidad"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            // Devuelve el tipo real de cada columna (segun el valor de la fila 0)
            // para que el ordenamiento de la tabla sea numerico y no alfabetico
            // en columnas como el ID.
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (getRowCount() == 0) return Object.class;
                Object valor = getValueAt(0, columnIndex);
                return valor != null ? valor.getClass() : Object.class;
            }
        };
        tabla = new JTable(modelo);
        ViewUtils.estilizarTabla(tabla);
        tabla.setAutoCreateRowSorter(true); // ordenar asc/desc con clic en el encabezado
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Panel de botones
        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        btnNoDisponible = ViewUtils.botonPeligro("No disponible");
        // Boton de refrescar para recargar desde BD
        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargarDatos());
        btnDisponible   = ViewUtils.botonExito("Disponible");
        btnEliminar     = ViewUtils.botonPeligro("Eliminar");
        btnEditar       = ViewUtils.botonSecundario("Editar");
        btnAgregar      = ViewUtils.botonPrimario("+ Agregar conductor");

        pBotones.add(btnRefrescar);
        pBotones.add(btnNoDisponible);
        pBotones.add(btnDisponible);
        pBotones.add(ViewUtils.separador());
        pBotones.add(btnEliminar);
        pBotones.add(btnEditar);
        pBotones.add(btnAgregar);
        add(pBotones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> dialogoConductor(null));
        btnEditar.addActionListener(e -> editarConductor());
        btnEliminar.addActionListener(e -> eliminarConductor());
        btnDisponible.addActionListener(e -> cambiarDisponibilidad(Conductor.DISP_DISPONIBLE));
        btnNoDisponible.addActionListener(e -> cambiarDisponibilidad(Conductor.DISP_NO_DISPONIBLE));
    }

    /** Carga todos los conductores desde la base de datos y los muestra en la tabla. */
    private void cargarDatos() {
        try {
            List<Conductor> lista = ctrl.listarConductores();
            modelo.setRowCount(0);
            for (Conductor c : lista) {
                modelo.addRow(new Object[]{
                    c.getIdConductor(), c.getPrimerNombre(), c.getPrimerApellido(),
                    c.getSegundoApellido(), c.getTelefono(), c.getDisponibilidad()
                });
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar conductores: " + ex.getMessage());
        }
    }

    /**
     * Abre un dialogo para agregar un nuevo conductor o editar uno existente.
     * Si existente es null, el dialogo es para agregar; si tiene datos, para editar.
     */
    private void dialogoConductor(Conductor existente) {
        JTextField txtNombre   = ViewUtils.campoTexto(16);
        JTextField txtApellido = ViewUtils.campoTexto(16);
        JTextField txtApell2   = ViewUtils.campoTexto(16);
        JTextField txtTel      = ViewUtils.campoTexto(12);

        // Pre-cargar datos si es una edicion
        if (existente != null) {
            txtNombre.setText(existente.getPrimerNombre());
            txtApellido.setText(existente.getPrimerApellido());
            txtApell2.setText(existente.getSegundoApellido());
            txtTel.setText(existente.getTelefono());
        }

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridLayout(8, 2, 6, 6));
        dlg.add(ViewUtils.label("Primer nombre *")); dlg.add(txtNombre);
        dlg.add(ViewUtils.label("Primer apellido *")); dlg.add(txtApellido);
        dlg.add(ViewUtils.label("Segundo apellido")); dlg.add(txtApell2);
        dlg.add(ViewUtils.label("Telefono")); dlg.add(txtTel);

        String titulo = existente == null ? "Agregar conductor" : "Editar conductor";
        int res = JOptionPane.showConfirmDialog(this, dlg, titulo,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String error;
            if (existente == null) {
                error = ctrl.agregarConductor(
                    txtNombre.getText(), txtApellido.getText(),
                    txtApell2.getText(), txtTel.getText());
            } else {
                error = ctrl.editarConductor(
                    existente.getIdConductor(), txtNombre.getText(),
                    txtApellido.getText(), txtApell2.getText(), txtTel.getText());
            }
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /** Obtiene el conductor de la fila seleccionada y abre el dialogo de edicion. */
    private void editarConductor() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un conductor."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista); // traducir fila visible (ordenada) a fila real del modelo
        Conductor c = new Conductor(
            (int)    modelo.getValueAt(fila, 0),
            (String) modelo.getValueAt(fila, 1),
            (String) modelo.getValueAt(fila, 2),
            (String) modelo.getValueAt(fila, 3),
            (String) modelo.getValueAt(fila, 4),
            (String) modelo.getValueAt(fila, 5)
        );
        dialogoConductor(c);
    }

    /** Elimina el conductor seleccionado tras confirmacion del admin. */
    private void eliminarConductor() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un conductor."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista);
        if (!ViewUtils.confirmar(this, "¿Eliminar este conductor?")) return;
        try {
            ctrl.eliminarConductor((int) modelo.getValueAt(fila, 0));
            cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    /**
     * Cambia la disponibilidad del conductor seleccionado.
     * El controlador bloquea el cambio si el conductor esta "Ocupado" en una entrega.
     */
    private void cambiarDisponibilidad(String disponibilidad) {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un conductor."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista);
        try {
            String error = ctrl.cambiarDisponibilidadConductor(
                (int) modelo.getValueAt(fila, 0), disponibilidad);
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
