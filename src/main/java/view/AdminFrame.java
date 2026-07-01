package panaderia.view;

import panaderia.controller.UsuarioController;
import panaderia.model.entities.UsuarioPerfil;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class AdminFrame extends JFrame {

    private final UsuarioPerfil admin = UsuarioController.getUsuarioActual();

    public AdminFrame() {
        initComponents();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initComponents() {
        setTitle("Panadería - Panel de Administración");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(1000, 600));

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout());
        setContentPane(root);

        // ── Barra superior ────────────────────────────────────────────────────
        JPanel pTop = new JPanel(new BorderLayout());
        pTop.setBackground(ViewUtils.COLOR_PRIMARIO);
        pTop.setBorder(new EmptyBorder(10, 20, 10, 20));

        String nombre = admin != null ? admin.getPrimerNombre() + " " + admin.getPrimerApellido() : "Admin";
        JLabel lblAdmin = new JLabel("🍞  Panadería  |  Admin: " + nombre);
        lblAdmin.setFont(ViewUtils.FUENTE_SUBTIT);
        lblAdmin.setForeground(Color.WHITE);

        JPanel pBotonesTop = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        pBotonesTop.setOpaque(false);

        JButton btnNuevoAdmin = ViewUtils.botonSecundario("+ Nuevo Admin");
        JButton btnSalir      = ViewUtils.botonSecundario("Cerrar sesión");

        btnNuevoAdmin.addActionListener(e -> new RegistroAdminDialog(this));
        btnSalir.addActionListener(e -> {
            UsuarioController.cerrarSesion();
            dispose();
            new LoginFrame();
        });

        pBotonesTop.add(btnNuevoAdmin);
        pBotonesTop.add(btnSalir);
        pTop.add(lblAdmin,    BorderLayout.WEST);
        pTop.add(pBotonesTop, BorderLayout.EAST);
        root.add(pTop, BorderLayout.NORTH);

        // ── Pestañas ──────────────────────────────────────────────────────────
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.LEFT);
        tabs.setFont(ViewUtils.FUENTE_NORMAL);
        tabs.setBackground(ViewUtils.COLOR_FONDO);

        tabs.addTab("📋 Pedidos",          new PedidosAdminPanel());
        tabs.addTab("🚗 Conductores",       new ConductoresPanel());
        tabs.addTab("🚛 Vehículos",         new VehiculosPanel());
        tabs.addTab("🏭 Proveedores",       new ProveedoresPanel());
        tabs.addTab("📦 Materia Prima",     new MateriaPrimaPanel());
        tabs.addTab("🛒 Productos",         new ProductosPanel());

        root.add(tabs, BorderLayout.CENTER);
    }
}
