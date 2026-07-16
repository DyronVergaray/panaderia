package panaderia.view;

/**
 * ProductosPanel.java
 * -------------------
 * Panel de gestion del catalogo de productos dentro del AdminFrame.
 *
 * Funcionalidades:
 *   - Tabla con todos los productos del catalogo (nombre, descripcion, precio).
 *     Se puede ordenar por cualquier columna (ascendente/descendente)
 *     haciendo clic en su encabezado.
 *   - Boton "Agregar producto": abre formulario para crear un nuevo producto.
 *   - Boton "Editar": permite modificar nombre, descripcion y precio.
 *   - Boton "Eliminar": elimina el producto seleccionado tras confirmacion.
 *   - Boton "Refrescar": recarga la tabla desde la base de datos.
 *
 * Los productos son lo que los clientes ven en su catalogo y agregan al carrito.
 * No tienen stock porque se fabrican bajo pedido al aprobarse.
 */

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

    /** Construye la tabla y los botones de gestion del catalogo de productos. */
    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(ViewUtils.labelSubtitulo("Gestion de Productos"), BorderLayout.NORTH);

        // Tabla del catalogo de productos (no editable directamente)
        String[] cols = {"ID", "Nombre", "Descripcion", "Precio (S/)"};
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
        tabla.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(260);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        // Panel de botones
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

    /** Carga todos los productos del catalogo desde la BD y los muestra en la tabla. */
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

    /**
     * Abre un dialogo para agregar un nuevo producto o editar uno existente.
     * El formulario incluye nombre (obligatorio), descripcion y precio (obligatorio).
     * Si existente es null, es un alta; si tiene datos, es una edicion.
     */
    private void dialogoProducto(Producto existente) {
        JTextField txtNombre = ViewUtils.campoTexto(22);
        JTextArea  txtDesc   = ViewUtils.areaTexto(3, 22);
        JTextField txtPrecio = ViewUtils.campoTexto(10);

        // Pre-cargar datos si es una edicion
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
        dlg.add(ViewUtils.label("Descripcion"), g);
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

    /** Obtiene el producto de la fila seleccionada y abre el dialogo de edicion. */
    private void editarProducto() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un producto."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista);
        Producto p = new Producto(
            (int)    modelo.getValueAt(fila, 0),
            (String) modelo.getValueAt(fila, 1),
            (String) modelo.getValueAt(fila, 2),
            new java.math.BigDecimal(modelo.getValueAt(fila, 3).toString())
        );
        dialogoProducto(p);
    }

    /** Elimina el producto seleccionado tras confirmacion del admin. */
    private void eliminarProducto() {
        int filaVista = tabla.getSelectedRow();
        if (filaVista < 0) { ViewUtils.mostrarError(this, "Selecciona un producto."); return; }
        int fila = tabla.convertRowIndexToModel(filaVista);
        if (!ViewUtils.confirmar(this, "¿Eliminar este producto?")) return;
        try {
            ctrl.eliminarProducto((int) modelo.getValueAt(fila, 0));
            cargarDatos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }
}
