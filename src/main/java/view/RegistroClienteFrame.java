package panaderia.view;

import panaderia.controller.UsuarioController;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistroClienteFrame extends JDialog {

    private final UsuarioController ctrl = new UsuarioController();

    private JTextField     txtNombre, txtApellido, txtApellido2;
    private JTextField     txtEmail, txtDireccion, txtTelefono;
    private JPasswordField txtPassword, txtConfirm;
    private JButton        btnRegistrar, btnCancelar;

    public RegistroClienteFrame(JFrame padre) {
        super(padre, "Registro de Cliente", true);
        initComponents();
        setLocationRelativeTo(padre);
        setVisible(true);
    }

    private void initComponents() {
        setSize(480, 580);
        setResizable(false);

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 36, 24, 36));
        setContentPane(root);

        // Título
        JLabel lblTitulo = ViewUtils.labelTitulo("Crear cuenta");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(lblTitulo, BorderLayout.NORTH);

        // Formulario
        JPanel pForm = ViewUtils.panelFondo();
        pForm.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 4);
        g.weightx = 1;

        int row = 0;

        agregarFila(pForm, g, row++, "Primer nombre *", txtNombre = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Primer apellido *", txtApellido = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Segundo apellido", txtApellido2 = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Correo electrónico *", txtEmail = ViewUtils.campoTexto(20));
        agregarFila(pForm, g, row++, "Dirección", txtDireccion = ViewUtils.campoTexto(20));
        agregarFila(pForm, g, row++, "Teléfono", txtTelefono = ViewUtils.campoTexto(12));
        agregarFila(pForm, g, row++, "Contraseña *", txtPassword = ViewUtils.campoPassword(16));
        agregarFila(pForm, g, row++, "Confirmar contraseña *", txtConfirm = ViewUtils.campoPassword(16));

        root.add(pForm, BorderLayout.CENTER);

        // Botones
        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new GridLayout(1, 2, 12, 0));
        btnCancelar  = ViewUtils.botonSecundario("Cancelar");
        btnRegistrar = ViewUtils.botonPrimario("Registrarme");
        pBotones.add(btnCancelar);
        pBotones.add(btnRegistrar);
        root.add(pBotones, BorderLayout.SOUTH);

        btnRegistrar.addActionListener(e -> registrar());
        btnCancelar.addActionListener(e -> dispose());
    }

    private void agregarFila(JPanel panel, GridBagConstraints g, int row, String label, JComponent campo) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0.35;
        panel.add(ViewUtils.label(label), g);
        g.gridx = 1; g.weightx = 0.65;
        panel.add(campo, g);
    }

    private void registrar() {
        String error = null;
        try {
            error = ctrl.registrarCliente(
                txtNombre.getText(),
                txtApellido.getText(),
                txtApellido2.getText(),
                txtEmail.getText(),
                txtDireccion.getText(),
                txtTelefono.getText(),
                new String(txtPassword.getPassword()),
                new String(txtConfirm.getPassword())
            );
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al registrar: " + ex.getMessage());
            return;
        }

        if (error != null) {
            ViewUtils.mostrarError(this, error);
        } else {
            ViewUtils.mostrarExito(this, "Cuenta creada exitosamente. Ya puedes iniciar sesión.");
            dispose();
        }
    }
}
