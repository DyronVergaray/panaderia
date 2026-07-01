package panaderia.view;

import panaderia.controller.AdminController;
import panaderia.model.entities.Vehiculo;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehiculosPanel extends JPanel {

    private final AdminController ctrl = new AdminController();

    private JTable            tabla;
    private DefaultTableModel modelo;
    private JButton           btnAgregar, btnEditar, btnEliminar,
                              btnMantenimiento, btnDisponible;

    public VehiculosPanel() {
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(ViewUtils.labelSubtitulo("Gestión de Vehículos"), BorderLayout.NORTH);

        String[] cols = {"ID", "Placa", "Marca", "Modelo", "Cap. Carga (kg)", "Estado"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        ViewUtils.estilizarTabla(tabla);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        btnMantenimiento = ViewUtils.botonPeligro("En mantenimiento");
        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargarDatos());
        btnDisponible    = ViewUtils.botonExito("Disponible");
        btnEliminar      = ViewUtils.botonPeligro("Eliminar");
        btnEditar        = ViewUtils.botonSecundario("Editar");
        btnAgregar       = ViewUtils.botonPrimario("+ Agregar vehículo");

        pBotones.add(btnRefrescar);
        pBotones.add(btnMantenimiento);
        pBotones.add(btnDisponible);
        pBotones.add(btnEliminar);
        pBotones.add(btnEditar);
        pBotones.add(btnAgregar);
        add(pBotones, BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> dialogoVehiculo(null));
        btnEditar.addActionListener(e -> editarVehiculo());
        btnEliminar.addActionListener(e -> eliminarVehiculo());
        btnMantenimiento.addActionListener(e -> cambiarEstado(Vehiculo.ESTADO_EN_MANTENIMIENTO));
        btnDisponible.addActionListener(e -> cambiarEstado(Vehiculo.ESTADO_DISPONIBLE));
    }

    private void cargarDatos() {
        try {
            List<Vehiculo> lista = ctrl.listarVehiculos();
            modelo.setRowCount(0);
            for (Vehiculo v : lista) {
                modelo.addRow(new Object[]{
                    v.getIdVehiculo(), v.getPlaca(), v.getMarca(),
                    v.getModelo(), v.getCapacidadCarga(), v.getEstadoVehiculo()
                });
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar vehículos: " + ex.getMessage());
        }
    }

    private void dialogoVehiculo(Vehiculo existente) {
        JTextField txtPlaca    = ViewUtils.campoTexto(12);
        JTextField txtMarca    = ViewUtils.campoTexto(16);
        JTextField txtModelo   = ViewUtils.campoTexto(16);
        JTextField txtCapacidad= ViewUtils.campoTexto(10);

        if (existente != null) {
            txtPlaca.setText(existente.getPlaca());
            txtMarca.setText(existente.getMarca());
            txtModelo.setText(existente.getModelo());
            txtCapacidad.setText(existente.getCapacidadCarga().toPlainString());
        }

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridLayout(8, 2, 6, 6));
        dlg.add(ViewUtils.label("Placa *"));             dlg.add(txtPlaca);
        dlg.add(ViewUtils.label("Marca"));               dlg.add(txtMarca);
        dlg.add(ViewUtils.label("Modelo"));              dlg.add(txtModelo);
        dlg.add(ViewUtils.label("Capacidad de carga")); dlg.add(txtCapacidad);

        String titulo = existente == null ? "Agregar vehículo" : "Editar vehículo";
        int res = JOptionPane.showConfirmDialog(this, dlg, titulo,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String error;
            if (existente == null) {
                error = ctrl.agregarVehiculo(
                    txtPlaca.getText(), txtMarca.getText(),
                    txtModelo.getText(), txtCapacidad.getText());
            } else {
                error = ctrl.editarVehiculo(
                    existente.getIdVehiculo(), txtPlaca.getText(),
                    txtMarca.getText(), txtModelo.getText(), txtCapacidad.getText());
            }
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    private void editarVehiculo() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un vehículo."); return; }
        Vehiculo v = new Vehiculo(
            (int)    modelo.getValueAt(fila, 0),
            (String) modelo.getValueAt(fila, 1),
            (String) modelo.getValueAt(fila, 2),
            (String) modelo.getValueAt(fila, 3),
            new java.math.BigDecimal(modelo.getValueAt(fila, 4).toString()),
            (String) modelo.getValueAt(fila, 5)
        );
        dialogoVehiculo(v);
    }

    private void eliminarVehiculo() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un vehículo."); return; }
        if (!ViewUtils.confirmar(this, "¿Eliminar este vehículo?")) return;
        try {
            ctrl.eliminarVehiculo((int) modelo.getValueAt(fila, 0));
            cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    private void cambiarEstado(String estado) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un vehículo."); return; }
        try {
            String error = ctrl.cambiarEstadoVehiculo((int) modelo.getValueAt(fila, 0), estado);
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
