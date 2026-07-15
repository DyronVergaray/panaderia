package panaderia.view;

/**
 * ClienteFrame.java
 * -----------------
 * Ventana principal del cliente. Se abre al iniciar sesion un usuario
 * con rol "cliente".
 *
 * Contiene dos pestanas:
 *
 *   1. Catalogo y Carrito:
 *      - Panel izquierdo: lista de productos disponibles con cantidad
 *        seleccionable y boton para agregar al carrito.
 *      - Panel derecho: tabla con los items del carrito activo,
 *        precio total, boton para eliminar items y boton para
 *        confirmar el pedido.
 *      Al confirmar, el carrito se cierra, se crea el pedido en
 *      estado "Por aprobar" y se abre un nuevo carrito activo.
 *
 *   2. Mis Pedidos:
 *      - Tabla con el historial de pedidos del cliente y su estado actual.
 *      - Boton "Calificar pedido" que aparece habilitado solo cuando
 *        el pedido seleccionado esta en estado "Entregado".
 *      - Boton "Refrescar" para recargar la lista de pedidos.
 */

import panaderia.controller.CarritoController;
import panaderia.controller.PedidoController;
import panaderia.controller.UsuarioController;
import panaderia.model.entities.*;
import panaderia.view.utils.ViewUtils;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ClienteFrame extends JFrame {

    private final UsuarioPerfil     usuario;
    private final CarritoController carritoCtrl = new CarritoController();
    private final PedidoController  pedidoCtrl  = new PedidoController();

    private Carrito carritoActivo; // carrito activo del cliente en sesion

    // Componentes del panel de catalogo
    private JList<Producto>       listaProductos;
    private DefaultListModel<Producto> modeloProductos;
    private JSpinner              spnCantidad;

    // Componentes del panel de carrito
    private JTable            tablaCarrito;
    private DefaultTableModel modeloCarrito;
    private JLabel            lblTotal;

    // Componentes del panel de pedidos
    private JTable            tablaPedidos;
    private DefaultTableModel modeloPedidos;
    private JButton           btnCalificar;

    public ClienteFrame(UsuarioPerfil usuario) {
        this.usuario = usuario;
        initComponents();
        cargarDatos(); // cargar productos, carrito y pedidos al abrir
        setLocationRelativeTo(null);
        setVisible(true);
    }

    /** Construye la ventana con barra superior y pestanas. */
    private void initComponents() {
        setTitle("Panaderia - Bienvenido, " + usuario.getPrimerNombre());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(900, 600));

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Barra superior con nombre del cliente y cerrar sesion ─────────────
        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setBackground(ViewUtils.COLOR_PRIMARIO);
        pTop.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblBienvenido = new JLabel("🍞  Panaderia  |  "
                + usuario.getPrimerNombre() + " " + usuario.getPrimerApellido());
        lblBienvenido.setFont(ViewUtils.FUENTE_SUBTIT);
        lblBienvenido.setForeground(Color.WHITE);

        JButton btnSalir = ViewUtils.botonSecundario("Cerrar sesion");
        btnSalir.addActionListener(e -> {
            UsuarioController.cerrarSesion();
            dispose();
            new LoginFrame();
        });

        pTop.add(lblBienvenido, BorderLayout.WEST);
        pTop.add(btnSalir, BorderLayout.EAST);
        root.add(pTop, BorderLayout.NORTH);

        // ── Pestanas de catalogo y pedidos ────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(ViewUtils.FUENTE_SUBTIT);
        tabs.setBackground(ViewUtils.COLOR_FONDO);
        tabs.addTab("Catalogo y Carrito", construirPanelCatalogo());
        tabs.addTab("Mis Pedidos",        construirPanelPedidos());
        root.add(tabs, BorderLayout.CENTER);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // CONSTRUCCION DE PANELES
    // ═════════════════════════════════════════════════════════════════════════

    /** Construye el panel dividido en catalogo (izq) y carrito (der). */
    private JPanel construirPanelCatalogo() {
        JPanel panel = ViewUtils.panelFondo();
        panel.setLayout(new GridLayout(1, 2, 12, 0));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.add(construirPanelProductos());
        panel.add(construirPanelCarrito());
        return panel;
    }

    /** Construye el panel izquierdo con la lista de productos y selector de cantidad. */
    private JPanel construirPanelProductos() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 10));

        JLabel lbl = ViewUtils.labelSubtitulo("Productos disponibles");
        lbl.setBorder(new EmptyBorder(0, 0, 6, 0));

        // Lista de productos con renderer personalizado que muestra nombre, precio y descripcion
        modeloProductos = new DefaultListModel<>();
        listaProductos  = new JList<>(modeloProductos);
        listaProductos.setFont(ViewUtils.FUENTE_NORMAL);
        listaProductos.setBackground(ViewUtils.COLOR_TABLA_FILA1);
        listaProductos.setSelectionBackground(ViewUtils.COLOR_SECUNDARIO);
        listaProductos.setCellRenderer(new ProductoCellRenderer());

        JScrollPane scroll = new JScrollPane(listaProductos);
        scroll.setBorder(BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO));

        // Panel inferior con selector de cantidad y boton agregar
        JPanel pBottom = ViewUtils.panelFondo();
        pBottom.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pBottom.add(ViewUtils.label("Cantidad:"));
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spnCantidad.setFont(ViewUtils.FUENTE_NORMAL);
        spnCantidad.setPreferredSize(new Dimension(70, 30));
        pBottom.add(spnCantidad);
        JButton btnAgregar = ViewUtils.botonPrimario("Agregar al carrito");
        pBottom.add(btnAgregar);

        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(pBottom,BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarAlCarrito());
        return p;
    }

    /** Construye el panel derecho con la tabla del carrito y botones de accion. */
    private JPanel construirPanelCarrito() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 10));

        JLabel lbl = ViewUtils.labelSubtitulo("Mi carrito");
        lbl.setBorder(new EmptyBorder(0, 0, 6, 0));

        // Tabla con los items del carrito (no editable)
        String[] cols = {"Producto", "Cant.", "Precio"};
        modeloCarrito = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaCarrito = new JTable(modeloCarrito);
        ViewUtils.estilizarTabla(tablaCarrito);
        tablaCarrito.getColumnModel().getColumn(0).setPreferredWidth(200);
        tablaCarrito.getColumnModel().getColumn(1).setPreferredWidth(50);
        tablaCarrito.getColumnModel().getColumn(2).setPreferredWidth(80);

        JScrollPane scroll = new JScrollPane(tablaCarrito);
        scroll.setBorder(BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO));

        // Label con el precio total del carrito
        lblTotal = ViewUtils.labelSubtitulo("Total: S/ 0.00");
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnEliminarItem    = ViewUtils.botonPeligro("Eliminar item");
        JButton btnConfirmarPedido = ViewUtils.botonExito("Confirmar pedido");
        pBotones.add(btnEliminarItem);
        pBotones.add(btnConfirmarPedido);

        JPanel pSur = ViewUtils.panelFondo();
        pSur.setLayout(new BorderLayout());
        pSur.add(lblTotal,  BorderLayout.NORTH);
        pSur.add(pBotones,  BorderLayout.SOUTH);

        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(pSur,   BorderLayout.SOUTH);

        btnEliminarItem.addActionListener(e -> eliminarItemCarrito());
        btnConfirmarPedido.addActionListener(e -> confirmarPedido());
        return p;
    }

    /** Construye el panel de historial de pedidos del cliente. */
    private JPanel construirPanelPedidos() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 10));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));

        JLabel lbl = ViewUtils.labelSubtitulo("Mis pedidos");

        String[] cols = {"# Pedido", "Fecha pedido", "Fecha entrega", "Hora", "Tiempo (min)", "Estado"};
        modeloPedidos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaPedidos = new JTable(modeloPedidos);
        ViewUtils.estilizarTabla(tablaPedidos);

        JScrollPane scroll = new JScrollPane(tablaPedidos);

        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        // Boton de calificacion: solo se habilita cuando el pedido esta en "Entregado"
        btnCalificar = ViewUtils.botonExito("Calificar pedido");
        btnCalificar.setEnabled(false);
        pBotones.add(btnRefrescar);
        pBotones.add(btnCalificar);

        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(pBotones, BorderLayout.SOUTH);

        // Habilitar boton calificar solo si el pedido seleccionado esta "Entregado"
        tablaPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarBotonCalificar();
        });
        btnCalificar.addActionListener(e -> calificarPedido());
        btnRefrescar.addActionListener(e -> cargarPedidos());
        return p;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // CARGA DE DATOS
    // ═════════════════════════════════════════════════════════════════════════

    /** Carga todos los datos iniciales al abrir la ventana. */
    private void cargarDatos() {
        cargarProductos();
        cargarCarrito();
        cargarPedidos();
    }

    /** Carga el catalogo de productos en la lista izquierda. */
    private void cargarProductos() {
        try {
            List<Producto> productos = carritoCtrl.listarProductos();
            modeloProductos.clear();
            for (Producto pr : productos) modeloProductos.addElement(pr);
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar productos: " + ex.getMessage());
        }
    }

    /** Carga los items del carrito activo del cliente en la tabla derecha. */
    private void cargarCarrito() {
        try {
            carritoActivo = carritoCtrl.obtenerCarritoActivo(usuario.getIdCliente());
            if (carritoActivo == null) return;

            List<CarritoObjeto> items = carritoCtrl.listarItems(carritoActivo.getIdCarrito());
            modeloCarrito.setRowCount(0);
            for (CarritoObjeto it : items) {
                modeloCarrito.addRow(new Object[]{
                    it.getNombreProducto(),
                    it.getCantidad(),
                    "S/ " + it.getPrecio()
                });
            }
            lblTotal.setText("Total: S/ " + carritoActivo.getPrecioTotal());
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar carrito: " + ex.getMessage());
        }
    }

    /** Carga el historial de pedidos del cliente en la tabla de Mis Pedidos. */
    private void cargarPedidos() {
        try {
            List<PedidoGestion> pedidos = pedidoCtrl.listarPorCliente(usuario.getIdCliente());
            modeloPedidos.setRowCount(0);
            for (PedidoGestion p : pedidos) {
                modeloPedidos.addRow(new Object[]{
                    p.getIdPedido(),
                    p.getPedidoFecha(),
                    p.getFechaAsignada(),
                    p.getHoraAsignada(),
                    p.getTiempoEstimado() > 0 ? p.getTiempoEstimado() + " min" : "—",
                    p.getEstadoPedido()
                });
            }
            btnCalificar.setEnabled(false); // resetear boton al refrescar
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar pedidos: " + ex.getMessage());
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // ACCIONES DEL CARRITO
    // ═════════════════════════════════════════════════════════════════════════

    /** Agrega el producto seleccionado al carrito con la cantidad indicada en el spinner. */
    private void agregarAlCarrito() {
        Producto seleccionado = listaProductos.getSelectedValue();
        if (seleccionado == null) {
            ViewUtils.mostrarError(this, "Selecciona un producto.");
            return;
        }
        if (carritoActivo == null) {
            ViewUtils.mostrarError(this, "No tienes un carrito activo.");
            return;
        }
        int cantidad = (int) spnCantidad.getValue();
        try {
            String error = carritoCtrl.agregarProducto(
                carritoActivo.getIdCarrito(), seleccionado.getIdProducto(), cantidad);
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarCarrito(); // refrescar la tabla del carrito
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al agregar: " + ex.getMessage());
        }
    }

    /** Elimina el item seleccionado en la tabla del carrito. */
    private void eliminarItemCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            ViewUtils.mostrarError(this, "Selecciona un item para eliminar.");
            return;
        }
        if (!ViewUtils.confirmar(this, "¿Eliminar este item del carrito?")) return;

        try {
            List<CarritoObjeto> items = carritoCtrl.listarItems(carritoActivo.getIdCarrito());
            CarritoObjeto item = items.get(fila);
            carritoCtrl.eliminarItem(item.getIdObjetoCarrito(), carritoActivo.getIdCarrito());
            cargarCarrito();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    /**
     * Confirma el pedido del cliente:
     * cierra el carrito, crea el pedido en "Por aprobar" y abre uno nuevo.
     */
    private void confirmarPedido() {
        if (carritoActivo == null) return;
        if (modeloCarrito.getRowCount() == 0) {
            ViewUtils.mostrarError(this, "El carrito esta vacio.");
            return;
        }
        if (!ViewUtils.confirmar(this, "¿Confirmar el pedido? Se enviara para aprobacion.")) return;

        try {
            int idPedido = carritoCtrl.confirmarPedido(
                usuario.getIdCliente(), carritoActivo.getIdCarrito());
            if (idPedido <= 0) {
                ViewUtils.mostrarError(this, "No se pudo crear el pedido.");
                return;
            }
            ViewUtils.mostrarExito(this, "Pedido #" + idPedido + " creado. Pendiente de aprobacion.");
            cargarCarrito();  // mostrar el nuevo carrito activo
            cargarPedidos();  // mostrar el nuevo pedido en la lista
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al confirmar: " + ex.getMessage());
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // ACCIONES DE PEDIDOS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Habilita o deshabilita el boton "Calificar pedido" segun el estado
     * del pedido seleccionado en la tabla. Solo se habilita si esta "Entregado".
     */
    private void actualizarBotonCalificar() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila < 0) { btnCalificar.setEnabled(false); return; }
        String estado = (String) modeloPedidos.getValueAt(fila, 5);
        btnCalificar.setEnabled(PedidoGestion.ESTADO_ENTREGADO.equals(estado));
    }

    /**
     * Califica el pedido seleccionado: abre el Google Form en el navegador
     * y marca el pedido como "Calificado" en la base de datos.
     */
    private void calificarPedido() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila < 0) return;
        int idPedido = (int) modeloPedidos.getValueAt(fila, 0);

        try {
            String error = pedidoCtrl.calificarPedido(idPedido);
            if (error != null) {
                ViewUtils.mostrarError(this, error);
            } else {
                // Extra: ademas del auto-redirect ya hecho por calificarPedido(),
                // mostramos un dialogo con formas adicionales de acceder al formulario.
                new CalificacionDialog(this, pedidoCtrl.obtenerUrlCalificacion(idPedido)).setVisible(true);
                ViewUtils.mostrarExito(this, "Gracias por tu calificacion.");
                cargarPedidos(); // actualizar tabla para reflejar el nuevo estado
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al calificar: " + ex.getMessage());
        }
    }

    // ═════════════════════════════════════════════════════════════════════════
    // RENDERER DE LA LISTA DE PRODUCTOS
    // ═════════════════════════════════════════════════════════════════════════

    /**
     * Renderer personalizado para la JList de productos.
     * Muestra nombre en negrita, precio y descripcion en formato HTML
     * con filas alternadas en colores crema para mejor legibilidad.
     */
    private static class ProductoCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int idx, boolean sel, boolean focus) {
            super.getListCellRendererComponent(list, value, idx, sel, focus);
            if (value instanceof Producto p) {
                setText("<html><b>" + p.getNombreProducto() + "</b>"
                      + " — S/ " + p.getPrecioUnitario()
                      + "<br><small>" + (p.getDescripcion() != null ? p.getDescripcion() : "")
                      + "</small></html>");
            }
            setBorder(new EmptyBorder(6, 10, 6, 10));
            if (!sel) {
                setBackground(idx % 2 == 0 ? ViewUtils.COLOR_TABLA_FILA1 : ViewUtils.COLOR_TABLA_FILA2);
                setForeground(ViewUtils.COLOR_TEXTO);
            }
            return this;
        }
    }
}
