package panaderia.view;

import panaderia.controller.AdminController;
import panaderia.model.entities.Producto;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProductosPanel extends JPanel {

    private final AdminController ctrl = new AdminController();

    private JTable            tabla;
    private DefaultTableModel modelo;

    public ProductosPanel() {
        initComponents();
        cargarDatos();
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(ViewUtils.labelSubtitulo("Gestión de Productos"), BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Descripción", "Precio (S/)"};
        modelo = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        ViewUtils.estilizarTabla(tabla);
        tabla.getColumnModel().getColumn(0).setMaxWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(260);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        JButton btnElim = ViewUtils.botonPeligro("Eliminar");
        btnRefrescar.addActionListener(e -> cargarDatos());
        JButton btnEdit = ViewUtils.botonSecundario("Editar");
        JButton btnAdd  = ViewUtils.botonPrimario("+ Agregar producto");
        pBotones.add(btnRefrescar); pBotones.add(btnElim); pBotones.add(btnEdit); pBotones.add(btnAdd);
        add(pBotones, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> dialogoProducto(null));
        btnEdit.addActionListener(e -> editarProducto());
        btnElim.addActionListener(e -> eliminarProducto());
    }

    private void cargarDatos() {
        try {
            List<Producto> lista = ctrl.listarProductos();
            modelo.setRowCount(0);
            for (Producto p : lista) {
                modelo.addRow(new Object[]{
                    p.getIdProducto(), p.getNombreProducto(),
                    p.getDescripcion(), p.getPrecioUnitario()
                });
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar productos: " + ex.getMessage());
        }
    }

    private void dialogoProducto(Producto existente) {
        JTextField txtNombre  = ViewUtils.campoTexto(22);
        JTextArea  txtDesc    = ViewUtils.areaTexto(3, 22);
        JTextField txtPrecio  = ViewUtils.campoTexto(10);

        if (existente != null) {
            txtNombre.setText(existente.getNombreProducto());
            txtDesc.setText(existente.getDescripcion());
            txtPrecio.setText(existente.getPrecioUnitario().toPlainString());
        }

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(5, 6, 5, 6);
        g.fill   = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.gridx = 0; g.weightx = 0.3;
        dlg.add(ViewUtils.label("Nombre *"), g);
        g.gridx = 1; g.weightx = 0.7;
        dlg.add(txtNombre, g);

        g.gridy = 1; g.gridx = 0; g.weightx = 0.3;
        dlg.add(ViewUtils.label("Descripción"), g);
        g.gridx = 1; g.weightx = 0.7;
        dlg.add(new JScrollPane(txtDesc), g);

        g.gridy = 2; g.gridx = 0; g.weightx = 0.3;
        dlg.add(ViewUtils.label("Precio (S/) *"), g);
        g.gridx = 1; g.weightx = 0.7;
        dlg.add(txtPrecio, g);

        String titulo = existente == null ? "Agregar producto" : "Editar producto";
        int res = JOptionPane.showConfirmDialog(this, dlg, titulo,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            String error;
            if (existente == null) {
                error = ctrl.agregarProducto(
                    txtNombre.getText(), txtDesc.getText(), txtPrecio.getText());
            } else {
                error = ctrl.editarProducto(existente.getIdProducto(),
                    txtNombre.getText(), txtDesc.getText(), txtPrecio.getText());
            }
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    private void editarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un producto."); return; }
        Producto p = new Producto(
            (int)    modelo.getValueAt(fila, 0),
            (String) modelo.getValueAt(fila, 1),
            (String) modelo.getValueAt(fila, 2),
            new java.math.BigDecimal(modelo.getValueAt(fila, 3).toString())
        );
        dialogoProducto(p);
    }

    private void eliminarProducto() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona un producto."); return; }
        if (!ViewUtils.confirmar(this, "¿Eliminar este producto?")) return;
        try {
            ctrl.eliminarProducto((int) modelo.getValueAt(fila, 0));
            cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }
}
