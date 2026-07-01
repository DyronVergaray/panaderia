package panaderia.view;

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

    private final UsuarioPerfil      usuario;
    private final CarritoController  carritoCtrl = new CarritoController();
    private final PedidoController   pedidoCtrl  = new PedidoController();

    private Carrito carritoActivo;

    // Catálogo
    private JList<Producto>       listaProductos;
    private DefaultListModel<Producto> modeloProductos;
    private JSpinner              spnCantidad;
    private JButton               btnAgregar;

    // Carrito
    private JTable                tablaCarrito;
    private DefaultTableModel     modeloCarrito;
    private JLabel                lblTotal;
    private JButton               btnEliminarItem;
    private JButton               btnConfirmarPedido;

    // Mis pedidos
    private JTable                tablaPedidos;
    private DefaultTableModel     modeloPedidos;
    private JButton               btnCalificar;
    private JButton               btnRefrescarPedidos;

    public ClienteFrame(UsuarioPerfil usuario) {
        this.usuario = usuario;
        initComponents();
        cargarDatos();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initComponents() {
        setTitle("Panadería - Bienvenido, " + usuario.getPrimerNombre());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 680);
        setMinimumSize(new Dimension(900, 600));

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout(0, 0));
        setContentPane(root);

        // ── Barra superior ────────────────────────────────────────────────────
        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setBackground(ViewUtils.COLOR_PRIMARIO);
        pTop.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblBienvenido = new JLabel("🍞  Panadería  |  " + usuario.getPrimerNombre()
                + " " + usuario.getPrimerApellido());
        lblBienvenido.setFont(ViewUtils.FUENTE_SUBTIT);
        lblBienvenido.setForeground(Color.WHITE);

        JButton btnSalir = ViewUtils.botonSecundario("Cerrar sesión");
        btnSalir.addActionListener(e -> {
            UsuarioController.cerrarSesion();
            dispose();
            new LoginFrame();
        });

        pTop.add(lblBienvenido, BorderLayout.WEST);
        pTop.add(btnSalir, BorderLayout.EAST);
        root.add(pTop, BorderLayout.NORTH);

        // ── Pestañas ──────────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(ViewUtils.FUENTE_SUBTIT);
        tabs.setBackground(ViewUtils.COLOR_FONDO);
        tabs.addTab("🛍 Catálogo y Carrito", construirPanelCatalogo());
        tabs.addTab("📦 Mis Pedidos",         construirPanelPedidos());
        root.add(tabs, BorderLayout.CENTER);
    }

    // ═════════════════════════════════════════════════════════════════════════
    // PANEL CATÁLOGO + CARRITO
    // ═════════════════════════════════════════════════════════════════════════

    private JPanel construirPanelCatalogo() {
        JPanel panel = ViewUtils.panelFondo();
        panel.setLayout(new GridLayout(1, 2, 12, 0));
        panel.setBorder(new EmptyBorder(16, 16, 16, 16));
        panel.add(construirPanelProductos());
        panel.add(construirPanelCarrito());
        return panel;
    }

    private JPanel construirPanelProductos() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 10));

        JLabel lbl = ViewUtils.labelSubtitulo("Productos disponibles");
        lbl.setBorder(new EmptyBorder(0, 0, 6, 0));

        modeloProductos = new DefaultListModel<>();
        listaProductos  = new JList<>(modeloProductos);
        listaProductos.setFont(ViewUtils.FUENTE_NORMAL);
        listaProductos.setBackground(ViewUtils.COLOR_TABLA_FILA1);
        listaProductos.setSelectionBackground(ViewUtils.COLOR_SECUNDARIO);
        listaProductos.setCellRenderer(new ProductoCellRenderer());

        JScrollPane scroll = new JScrollPane(listaProductos);
        scroll.setBorder(BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO));

        // Panel inferior: cantidad + botón
        JPanel pBottom = ViewUtils.panelFondo();
        pBottom.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pBottom.add(ViewUtils.label("Cantidad:"));
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 999, 1));
        spnCantidad.setFont(ViewUtils.FUENTE_NORMAL);
        spnCantidad.setPreferredSize(new Dimension(70, 30));
        pBottom.add(spnCantidad);
        btnAgregar = ViewUtils.botonPrimario("Agregar al carrito");
        pBottom.add(btnAgregar);

        p.add(lbl,    BorderLayout.NORTH);
        p.add(scroll, BorderLayout.CENTER);
        p.add(pBottom,BorderLayout.SOUTH);

        btnAgregar.addActionListener(e -> agregarAlCarrito());
        return p;
    }

    private JPanel construirPanelCarrito() {
        JPanel p = ViewUtils.panelFondo();
        p.setLayout(new BorderLayout(0, 10));

        JLabel lbl = ViewUtils.labelSubtitulo("Mi carrito");
        lbl.setBorder(new EmptyBorder(0, 0, 6, 0));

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

        // Total
        lblTotal = ViewUtils.labelSubtitulo("Total: S/ 0.00");
        lblTotal.setHorizontalAlignment(SwingConstants.RIGHT);

        // Botones
        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        btnEliminarItem    = ViewUtils.botonPeligro("Eliminar ítem");
        btnConfirmarPedido = ViewUtils.botonExito("Confirmar pedido");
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

    // ═════════════════════════════════════════════════════════════════════════
    // PANEL MIS PEDIDOS
    // ═════════════════════════════════════════════════════════════════════════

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
        btnRefrescarPedidos = ViewUtils.botonSecundario("Refrescar");
        btnCalificar        = ViewUtils.botonExito("⭐ Calificar pedido");
        btnCalificar.setEnabled(false);
        pBotones.add(btnRefrescarPedidos);
        pBotones.add(btnCalificar);

        p.add(lbl,       BorderLayout.NORTH);
        p.add(scroll,    BorderLayout.CENTER);
        p.add(pBotones,  BorderLayout.SOUTH);

        tablaPedidos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) actualizarBotonCalificar();
        });
        btnCalificar.addActionListener(e -> calificarPedido());
        btnRefrescarPedidos.addActionListener(e -> cargarPedidos());
        return p;
    }

    // ═════════════════════════════════════════════════════════════════════════
    // LÓGICA
    // ═════════════════════════════════════════════════════════════════════════

    private void cargarDatos() {
        cargarProductos();
        cargarCarrito();
        cargarPedidos();
    }

    private void cargarProductos() {
        try {
            List<Producto> productos = carritoCtrl.listarProductos();
            modeloProductos.clear();
            for (Producto pr : productos) modeloProductos.addElement(pr);
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar productos: " + ex.getMessage());
        }
    }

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
            btnCalificar.setEnabled(false);
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar pedidos: " + ex.getMessage());
        }
    }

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
            if (error != null) {
                ViewUtils.mostrarError(this, error);
            } else {
                cargarCarrito();
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al agregar: " + ex.getMessage());
        }
    }

    private void eliminarItemCarrito() {
        int fila = tablaCarrito.getSelectedRow();
        if (fila < 0) {
            ViewUtils.mostrarError(this, "Selecciona un ítem para eliminar.");
            return;
        }
        if (!ViewUtils.confirmar(this, "¿Eliminar este ítem del carrito?")) return;

        try {
            List<CarritoObjeto> items = carritoCtrl.listarItems(carritoActivo.getIdCarrito());
            CarritoObjeto item = items.get(fila);
            carritoCtrl.eliminarItem(item.getIdObjetoCarrito(), carritoActivo.getIdCarrito());
            cargarCarrito();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al eliminar: " + ex.getMessage());
        }
    }

    private void confirmarPedido() {
        if (carritoActivo == null) return;
        if (modeloCarrito.getRowCount() == 0) {
            ViewUtils.mostrarError(this, "El carrito está vacío.");
            return;
        }
        if (!ViewUtils.confirmar(this, "¿Confirmar el pedido? Se enviará para aprobación.")) return;

        try {
            int idPedido = carritoCtrl.confirmarPedido(
                usuario.getIdCliente(), carritoActivo.getIdCarrito());
            if (idPedido <= 0) {
                ViewUtils.mostrarError(this, "No se pudo crear el pedido.");
                return;
            }
            ViewUtils.mostrarExito(this, "¡Pedido #" + idPedido + " creado! Está pendiente de aprobación.");
            cargarCarrito();   // nuevo carrito activo
            cargarPedidos();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al confirmar: " + ex.getMessage());
        }
    }

    private void actualizarBotonCalificar() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila < 0) { btnCalificar.setEnabled(false); return; }
        String estado = (String) modeloPedidos.getValueAt(fila, 5);
        btnCalificar.setEnabled(PedidoGestion.ESTADO_ENTREGADO.equals(estado));
    }

    private void calificarPedido() {
        int fila = tablaPedidos.getSelectedRow();
        if (fila < 0) return;
        int idPedido = (int) modeloPedidos.getValueAt(fila, 0);

        try {
            String error = pedidoCtrl.calificarPedido(idPedido);
            if (error != null) {
                ViewUtils.mostrarError(this, error);
            } else {
                ViewUtils.mostrarExito(this, "¡Gracias por tu calificación!");
                cargarPedidos();
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al calificar: " + ex.getMessage());
        }
    }

    // ── Renderer personalizado para la lista de productos ────────────────────
    private static class ProductoCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value,
                int idx, boolean sel, boolean focus) {
            super.getListCellRendererComponent(list, value, idx, sel, focus);
            if (value instanceof Producto p) {
                setText("<html><b>" + p.getNombreProducto() + "</b>"
                      + " — S/ " + p.getPrecioUnitario()
                      + "<br><small>" + (p.getDescripcion() != null ? p.getDescripcion() : "") + "</small></html>");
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
