package panaderia.view;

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
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void initComponents() {
        setTitle("Panadería - Iniciar Sesión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);
        setSize(420, 480);

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout());
        root.setBorder(new EmptyBorder(30, 40, 30, 40));
        setContentPane(root);

        // ── Header ────────────────────────────────────────────────────────────
        JPanel pHeader = ViewUtils.panelFondo();
        pHeader.setLayout(new BoxLayout(pHeader, BoxLayout.Y_AXIS));

        JLabel lblIco = new JLabel("🍞", SwingConstants.CENTER);
        lblIco.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        lblIco.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblTitulo = ViewUtils.labelTitulo("Panadería");
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSub = ViewUtils.label("Sistema de Gestión de Pedidos");
        lblSub.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblSub.setForeground(ViewUtils.COLOR_SECUNDARIO.darker());

        pHeader.add(lblIco);
        pHeader.add(Box.createVerticalStrut(6));
        pHeader.add(lblTitulo);
        pHeader.add(Box.createVerticalStrut(4));
        pHeader.add(lblSub);

        // ── Formulario ────────────────────────────────────────────────────────
        JPanel pForm = ViewUtils.panelFondo();
        pForm.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 0, 6, 0);
        gbc.gridx = 0; gbc.weightx = 1;

        gbc.gridy = 0;
        pForm.add(ViewUtils.label("Correo electrónico"), gbc);

        txtEmail = ViewUtils.campoTexto(20);
        gbc.gridy = 1;
        pForm.add(txtEmail, gbc);

        gbc.gridy = 2;
        pForm.add(ViewUtils.label("Contraseña"), gbc);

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
        btnRegistrarse = ViewUtils.botonSecundario("¿No tienes cuenta? Regístrate");
        btnRegistrarse.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        pForm.add(btnRegistrarse, gbc);

        // ── Layout principal ──────────────────────────────────────────────────
        root.add(pHeader, BorderLayout.NORTH);
        root.add(Box.createVerticalStrut(24), BorderLayout.CENTER);
        root.add(pForm, BorderLayout.SOUTH);

        // ── Acciones ──────────────────────────────────────────────────────────
        btnLogin.addActionListener(e -> login());
        btnRegistrarse.addActionListener(e -> abrirRegistro());

        // Enter en password dispara login
        txtPassword.addActionListener(e -> login());
    }

    private void login() {
        String email    = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (email.isEmpty() || password.isEmpty()) {
            ViewUtils.mostrarError(this, "Ingresa tu correo y contraseña.");
            return;
        }

        try {
            UsuarioPerfil usuario = ctrl.login(email, password);
            if (usuario == null) {
                ViewUtils.mostrarError(this, "Correo o contraseña incorrectos.");
                txtPassword.setText("");
                return;
            }

            dispose();
            if (usuario.isAdmin()) {
                new AdminFrame();
            } else {
                new ClienteFrame(usuario);
            }

        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error de conexión: " + ex.getMessage());
        }
    }

    private void abrirRegistro() {
        new RegistroClienteFrame(this);
    }
}
