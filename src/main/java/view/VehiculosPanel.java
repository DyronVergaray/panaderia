package panaderia.view;

/**
 * VehiculosPanel.java
 * -------------------
 * Panel de gestion de vehiculos dentro del AdminFrame.
 *
 * Funcionalidades:
 *   - Tabla con todos los vehiculos y su estado actual. Se puede ordenar
 *     por cualquier columna (ascendente/descendente) con clic en su encabezado.
 *   - Boton para agregar un nuevo vehiculo (siempre inicia como "Disponible").
 *   - Boton para editar datos de un vehiculo existente.
 *   - Boton para eliminar un vehiculo.
 *   - Boton "Disponible": cambia el estado a "Disponible" (para reactivar
 *     un vehiculo que estaba en mantenimiento).
 *   - Boton "En mantenimiento": marca el vehiculo como no operativo temporalmente.
 *   - Regla de negocio: si el vehiculo esta "En ruta" en una entrega activa,
 *     el admin NO puede cambiarlo manualmente; el sistema lo libera al entregar.
 *   - Boton "Refrescar" para recargar la tabla desde la base de datos.
 */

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

    /** Construye la tabla y los botones de gestion de vehiculos. */
    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(ViewUtils.labelSubtitulo("Gestion de Vehiculos"), BorderLayout.NORTH);

        // Tabla de vehiculos (no editable directamente)
        String[] cols = {"ID", "Placa", "Marca", "Modelo", "Cap. Carga (kg)", "Estado"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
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

        btnMantenimiento = ViewUtils.botonPeligro("En mantenimiento");
        // Boton de refrescar para recargar desde BD
        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargarDatos());
        btnDisponible = ViewUtils.botonExito("Disponible");
        btnEliminar   = ViewUtils.botonPeligro("Eliminar");
        btnEditar     = ViewUtils.botonSecundario("Editar");
        btnAgregar    = ViewUtils.botonPrimario("+ Agregar vehiculo");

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

    /** Carga todos los vehiculos desde la base de datos y los muestra en la tabla. */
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
            ViewUtils.mostrarError(this, "Error al cargar vehiculos: " + ex.getMessage());
        }
    }

    /**
     * Abre un dialogo para agregar un nuevo vehiculo o editar uno existente.
     * Si existente es null, el dialogo es para agregar; si tiene datos, para editar.
     */
    private void dialogoVehiculo(Vehiculo existente) {
        JTextField txtPlaca     = ViewUtils.campoTexto(12);
        JTextField txtMarca     = ViewUtils.campoTexto(16);
        JTextField txtModelo    = ViewUtils.campoTexto(16);
        JTextField txtCapacidad = ViewUtils.campoTexto(10);

        // Pre-cargar datos si es una edicion
        if (existente != null) {
            txtPlaca.setText(existente.getPlaca());
            txtMarca.setText(existente.getMarca());
            txtModelo.setText(existente.getModelo());
            txtCapacidad.setText(existente.getCapacidadCarga().toPlainString());
        }

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridLayout(8, 2, 6, 6));
        dlg.add(ViewUtils.label("Placa *"));            dlg.add(txtPlaca);
        dlg.add(ViewUtils.label("Marca"));              dlg.add(txtMarca);
        dlg.add(ViewUtils.label("Modelo"));             dlg.add(txtModelo);
        dlg.add(ViewUtils.label("Capacidad de carga")); dlg.add(txtCapacidad);

        String titulo = existente == null ? "Agregar vehiculo" : "Editar vehiculo";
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

    /** Obtiene el vehiculo de la fila seleccionada y abre el dialogo de edicion. */
    private void editarVehiculo() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un vehiculo."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista);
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

    /** Elimina el vehiculo seleccionado tras confirmacion del admin. */
    private void eliminarVehiculo() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un vehiculo."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista);
        if (!ViewUtils.confirmar(this, "¿Eliminar este vehiculo?")) return;
        try {
            ctrl.eliminarVehiculo((int) modelo.getValueAt(fila, 0));
            cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    /**
     * Cambia el estado del vehiculo seleccionado.
     * El controlador bloquea el cambio si el vehiculo esta "En ruta" en una entrega.
     */
    private void cambiarEstado(String estado) {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un vehiculo."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista);
        try {
            String error = ctrl.cambiarEstadoVehiculo((int) modelo.getValueAt(fila, 0), estado);
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
