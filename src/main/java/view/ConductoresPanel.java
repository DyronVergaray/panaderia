package panaderia.view;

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

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(ViewUtils.labelSubtitulo("Gestión de Conductores"), BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Apellido", "Apellido 2", "Teléfono", "Disponibilidad"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        ViewUtils.estilizarTabla(tabla);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        btnNoDisponible = ViewUtils.botonPeligro("No disponible");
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

    private void dialogoConductor(Conductor existente) {
        JTextField txtNombre   = ViewUtils.campoTexto(16);
        JTextField txtApellido = ViewUtils.campoTexto(16);
        JTextField txtApell2   = ViewUtils.campoTexto(16);
        JTextField txtTel      = ViewUtils.campoTexto(12);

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
        dlg.add(ViewUtils.label("Teléfono")); dlg.add(txtTel);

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

    private void editarConductor() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un conductor."); return; }
        Conductor c = new Conductor(
            (int) modelo.getValueAt(fila, 0),
            (String) modelo.getValueAt(fila, 1),
            (String) modelo.getValueAt(fila, 2),
            (String) modelo.getValueAt(fila, 3),
            (String) modelo.getValueAt(fila, 4),
            (String) modelo.getValueAt(fila, 5)
        );
        dialogoConductor(c);
    }

    private void eliminarConductor() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un conductor."); return; }
        if (!ViewUtils.confirmar(this, "¿Eliminar este conductor?")) return;
        try {
            ctrl.eliminarConductor((int) modelo.getValueAt(fila, 0));
            cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    private void cambiarDisponibilidad(String disponibilidad) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un conductor."); return; }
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
