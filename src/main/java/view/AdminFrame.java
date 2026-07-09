package panaderia.view;

/**
 * AdminFrame.java
 * ---------------
 * Ventana principal del panel de administracion.
 * Se abre cuando un usuario con rol "admin" inicia sesion.
 *
 * Estructura de la ventana:
 *   - Barra superior: muestra el nombre del admin, boton para registrar
 *     otro admin y boton para cerrar sesion.
 *   - Panel de pestanas lateral (JTabbedPane): cada pestana carga un
 *     panel de gestion independiente para cada modulo del sistema.
 *
 * Modulos disponibles:
 *   - Pedidos       : ver, aprobar, rechazar y gestionar el flujo de pedidos.
 *   - Conductores   : CRUD de conductores y cambio de disponibilidad.
 *   - Vehiculos     : CRUD de vehiculos y cambio de estado.
 *   - Proveedores   : CRUD de proveedores y solicitudes de materia prima.
 *   - Materia Prima : inventario, ajuste de stock y planeacion.
 *   - Productos     : catalogo de productos que los clientes pueden pedir.
 *   - Dashboard     : graficos de satisfaccion del cliente (encuesta en
 *     MongoDB cruzada con los pedidos de SQL Server), con filtro de fecha.
 */

import panaderia.controller.UsuarioController;
import panaderia.model.entities.UsuarioPerfil;
import panaderia.view.utils.ViewUtils;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminFrame extends JFrame {

    // Usuario administrador actualmente en sesion
    private final UsuarioPerfil admin = UsuarioController.getUsuarioActual();

    public AdminFrame() {
        initComponents();
        setLocationRelativeTo(null); // centrar en la pantalla
        setVisible(true);
    }

    /** Construye la ventana con la barra superior y las pestanas de modulos. */
    private void initComponents() {
        setTitle("Panaderia - Panel de Administracion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(1000, 600));

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Barra superior con nombre del admin y botones ─────────────────────
        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setBackground(ViewUtils.COLOR_PRIMARIO);
        pTop.setBorder(new EmptyBorder(10, 20, 10, 20));

        // Nombre del administrador en sesion
        String nombre = admin != null
            ? admin.getPrimerNombre() + " " + admin.getPrimerApellido()
            : "Admin";
        JLabel lblAdmin = new JLabel("🍞  Panaderia  |  Admin: " + nombre);
        lblAdmin.setFont(ViewUtils.FUENTE_SUBTIT);
        lblAdmin.setForeground(Color.WHITE);

        JPanel pBotonesTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pBotonesTop.setOpaque(false);

        // Boton para registrar otro administrador (solo admins pueden hacerlo)
        JButton btnNuevoAdmin = ViewUtils.botonSecundario("+ Nuevo Admin");
        // Boton para cerrar sesion y volver al login
        JButton btnSalir      = ViewUtils.botonSecundario("Cerrar sesion");

        btnNuevoAdmin.addActionListener(e -> new RegistroAdminDialog(this));
        btnSalir.addActionListener(e -> {
            UsuarioController.cerrarSesion(); // limpiar la sesion activa
            dispose();
            new LoginFrame(); // volver a la pantalla de login
        });

        pBotonesTop.add(btnNuevoAdmin);
        pBotonesTop.add(btnSalir);
        pTop.add(lblAdmin,    BorderLayout.WEST);
        pTop.add(pBotonesTop, BorderLayout.EAST);
        root.add(pTop, BorderLayout.NORTH);

        // ── Pestanas de modulos en panel lateral ──────────────────────────────
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(ViewUtils.FUENTE_NORMAL);
        tabs.setBackground(ViewUtils.COLOR_FONDO);

        tabs.addTab("Pedidos",       new PedidosAdminPanel());  // gestion del flujo de pedidos
        tabs.addTab("Conductores",   new ConductoresPanel());   // CRUD de conductores
        tabs.addTab("Vehiculos",     new VehiculosPanel());     // CRUD de vehiculos
        tabs.addTab("Proveedores",   new ProveedoresPanel());   // proveedores y solicitudes
        tabs.addTab("Materia Prima", new MateriaPrimaPanel());  // inventario de materias primas
        tabs.addTab("Productos",     new ProductosPanel());     // catalogo de productos
        tabs.addTab("Dashboard",     new DashboardPanel());     // satisfaccion del cliente (Mongo + SQL Server)

        root.add(tabs, BorderLayout.CENTER);
    }
}
