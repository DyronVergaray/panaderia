package panaderia.view;

/**
 * LoginFrame.java
 * ---------------
 * Ventana de inicio de sesion de la aplicacion.
 * Es la primera pantalla que ve el usuario al abrir el programa.
 *
 * Funcionalidades:
 *   - Formulario de email y contrasena para autenticarse.
 *   - Al hacer login exitoso, redirige al AdminFrame si es admin
 *     o al ClienteFrame si es cliente.
 *   - Enlace para abrir el formulario de registro de nuevo cliente.
 *   - Presionar Enter en el campo de contrasena dispara el login.
 */

import panaderia.controller.UsuarioController;
import panaderia.model.entities.UsuarioPerfil;
import panaderia.view.utils.ViewUtils;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private final UsuarioController ctrl = new UsuarioController();

    private JTextField     txtEmail;
    private JPasswordField txtPassword;
    private JButton        btnLogin;
    private JButton        btnRegistrarse;

    public LoginFrame() {
        initComponents();
        setLocationRelativeTo(null); // centrar en la pantalla
        setVisible(true);
    }

    /** Construye y configura todos los componentes de la ventana. */
    private void initComponents() {
        setTitle("Panaderia - Iniciar Sesion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(420, 480);

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout());
        root.setBorder(new EmptyBorder(30, 40, 30, 40));
        setContentPane(root);

        // ── Header con icono y titulo ─────────────────────────────────────────
        JPanel pHeader = ViewUtils.panelFondo();
        pHeader.setLayout(new BoxLayout(pHeader, BoxLayout.Y_AXIS));

        JLabel lblIco = new JLabel("🍞", SwingConstants.CENTER);
        lblIco.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        lblIco.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = ViewUtils.labelTitulo("Panaderia");
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = ViewUtils.label("Sistema de Gestion de Pedidos");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setForeground(ViewUtils.COLOR_SECUNDARIO.darker());

        pHeader.add(lblIco);
        pHeader.add(Box.createVerticalStrut(6));
        pHeader.add(lblTitulo);
        pHeader.add(Box.createVerticalStrut(4));
        pHeader.add(lblSub);

        // ── Formulario de login ───────────────────────────────────────────────
        JPanel pForm = ViewUtils.panelFondo();
        pForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0; gbc.weightx = 1;

        gbc.gridy = 0;
        pForm.add(ViewUtils.label("Correo electronico"), gbc);

        txtEmail = ViewUtils.campoTexto(20);
        gbc.gridy = 1;
        pForm.add(txtEmail, gbc);

        gbc.gridy = 2;
        pForm.add(ViewUtils.label("Contrasena"), gbc);

        txtPassword = ViewUtils.campoPassword(20);
        gbc.gridy = 3;
        pForm.add(txtPassword, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(18, 0, 4, 0);
        btnLogin = ViewUtils.botonPrimario("Ingresar");
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pForm.add(btnLogin, gbc);

        gbc.gridy = 5;
        gbc.insets = new Insets(4, 0, 0, 0);
        btnRegistrarse = ViewUtils.botonSecundario("¿No tienes cuenta? Registrate");
        btnRegistrarse.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pForm.add(btnRegistrarse, gbc);

        root.add(pHeader, BorderLayout.NORTH);
        root.add(Box.createVerticalStrut(24), BorderLayout.CENTER);
        root.add(pForm, BorderLayout.SOUTH);

        // ── Listeners de eventos ──────────────────────────────────────────────
        btnLogin.addActionListener(e -> login());
        btnRegistrarse.addActionListener(e -> abrirRegistro());
        // Permitir hacer login presionando Enter en el campo de contrasena
        txtPassword.addActionListener(e -> login());
    }

    /**
     * Ejecuta el proceso de autenticacion.
     * Valida que los campos no esten vacios, llama al controlador,
     * y redirige a la pantalla correcta segun el tipo de usuario.
     */
    private void login() {
        String email    = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            ViewUtils.mostrarError(this, "Ingresa tu correo y contrasena.");
            return;
        }

        try {
            UsuarioPerfil usuario = ctrl.login(email, password);
            if (usuario == null) {
                // Credenciales incorrectas: limpiar contrasena y notificar
                ViewUtils.mostrarError(this, "Correo o contrasena incorrectos.");
                txtPassword.setText("");
                return;
            }

            // Login exitoso: cerrar esta ventana y abrir la correspondiente
            dispose();
            if (usuario.isAdmin()) {
                new AdminFrame();   // panel de administracion
            } else {
                new ClienteFrame(usuario); // catalogo y pedidos del cliente
            }

        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error de conexion: " + ex.getMessage());
        }
    }

    /** Abre el formulario de registro de nuevo cliente como dialogo modal. */
    private void abrirRegistro() {
        new RegistroClienteFrame(this);
    }
}
