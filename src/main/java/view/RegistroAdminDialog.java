package panaderia.view;

import panaderia.controller.UsuarioController;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class RegistroAdminDialog extends JDialog {

    private final UsuarioController ctrl = new UsuarioController();

    private JTextField     txtNombre, txtApellido, txtApellido2, txtEmail, txtTelefono;
    private JPasswordField txtPassword, txtConfirm;

    public RegistroAdminDialog(JFrame padre) {
        super(padre, "Registrar nuevo administrador", true);
        initComponents();
        setLocationRelativeTo(padre);
        setVisible(true);
    }

    private void initComponents() {
        setSize(460, 440);
        setResizable(false);

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 36, 24, 36));
        setContentPane(root);

        JLabel lblTitulo = ViewUtils.labelTitulo("Nuevo Administrador");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(lblTitulo, BorderLayout.NORTH);

        JPanel pForm = ViewUtils.panelFondo();
        pForm.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(5, 4, 5, 4);
        g.weightx = 1;

        int row = 0;
        agregarFila(pForm, g, row++, "Primer nombre *",     txtNombre    = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Primer apellido *",   txtApellido  = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Segundo apellido",    txtApellido2 = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Correo *",            txtEmail     = ViewUtils.campoTexto(20));
        agregarFila(pForm, g, row++, "Teléfono",            txtTelefono  = ViewUtils.campoTexto(12));
        agregarFila(pForm, g, row++, "Contraseña *",        txtPassword  = ViewUtils.campoPassword(16));
        agregarFila(pForm, g, row++, "Confirmar contraseña*", txtConfirm = ViewUtils.campoPassword(16));

        root.add(pForm, BorderLayout.CENTER);

        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new GridLayout(1, 2, 12, 0));
        JButton btnCancelar  = ViewUtils.botonSecundario("Cancelar");
        JButton btnRegistrar = ViewUtils.botonPrimario("Registrar Admin");
        pBotones.add(btnCancelar);
        pBotones.add(btnRegistrar);
        root.add(pBotones, BorderLayout.SOUTH);

        btnCancelar.addActionListener(e -> dispose());
        btnRegistrar.addActionListener(e -> registrar());
    }

    private void agregarFila(JPanel p, GridBagConstraints g, int row, String label, JComponent campo) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0.38;
        p.add(ViewUtils.label(label), g);
        g.gridx = 1; g.weightx = 0.62;
        p.add(campo, g);
    }

    private void registrar() {
        try {
            String error = ctrl.registrarAdmin(
                txtNombre.getText(), txtApellido.getText(), txtApellido2.getText(),
                txtEmail.getText(), txtTelefono.getText(),
                new String(txtPassword.getPassword()),
                new String(txtConfirm.getPassword())
            );
            if (error != null) {
                ViewUtils.mostrarError(this, error);
            } else {
                ViewUtils.mostrarExito(this, "Administrador registrado exitosamente.");
                dispose();
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
