package panaderia.view;

/**
 * RegistroClienteFrame.java
 * -------------------------
 * Dialogo modal para el registro de nuevos clientes.
 * Se abre desde LoginFrame cuando el usuario no tiene cuenta.
 *
 * Muestra un formulario con los campos requeridos para crear
 * una cuenta de cliente. Las validaciones de negocio (contrasenas
 * coincidentes, email unico, campos obligatorios) las realiza
 * el UsuarioController antes de persistir el registro.
 *
 * Al registrarse exitosamente, el dialogo se cierra y el usuario
 * puede iniciar sesion desde el LoginFrame.
 */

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
        super(padre, "Registro de Cliente", true); // modal
        initComponents();
        setLocationRelativeTo(padre);
        setVisible(true);
    }

    /** Construye el formulario de registro con todos sus campos. */
    private void initComponents() {
        setSize(480, 580);
        setResizable(false);

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout(0, 14));
        root.setBorder(new EmptyBorder(24, 36, 24, 36));
        setContentPane(root);

        // Titulo del dialogo
        JLabel lblTitulo = ViewUtils.labelTitulo("Crear cuenta");
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);
        root.add(lblTitulo, BorderLayout.NORTH);

        // Formulario de campos usando GridBagLayout para alineacion label-campo
        JPanel pForm = ViewUtils.panelFondo();
        pForm.setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(4, 4, 4, 4);
        g.weightx = 1;

        int row = 0;
        // Campos obligatorios marcados con *
        agregarFila(pForm, g, row++, "Primer nombre *",        txtNombre    = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Primer apellido *",      txtApellido  = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Segundo apellido",       txtApellido2 = ViewUtils.campoTexto(16));
        agregarFila(pForm, g, row++, "Correo electronico *",   txtEmail     = ViewUtils.campoTexto(20));
        agregarFila(pForm, g, row++, "Direccion",              txtDireccion = ViewUtils.campoTexto(20));
        agregarFila(pForm, g, row++, "Telefono",               txtTelefono  = ViewUtils.campoTexto(12));
        agregarFila(pForm, g, row++, "Contrasena *",           txtPassword  = ViewUtils.campoPassword(16));
        agregarFila(pForm, g, row++, "Confirmar contrasena *", txtConfirm   = ViewUtils.campoPassword(16));

        root.add(pForm, BorderLayout.CENTER);

        // Botones de accion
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

    /**
     * Agrega una fila label-campo al formulario usando GridBagLayout.
     * El label ocupa el 35% del ancho y el campo el 65% restante.
     */
    private void agregarFila(JPanel panel, GridBagConstraints g, int row,
                              String label, JComponent campo) {
        g.gridy = row;
        g.gridx = 0; g.weightx = 0.35;
        panel.add(ViewUtils.label(label), g);
        g.gridx = 1; g.weightx = 0.65;
        panel.add(campo, g);
    }

    /**
     * Envia los datos del formulario al controlador para registrar el cliente.
     * Si el controlador devuelve un error, lo muestra en un dialogo.
     * Si el registro es exitoso, cierra este dialogo.
     */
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
            ViewUtils.mostrarError(this, error); // mostrar mensaje de validacion
        } else {
            ViewUtils.mostrarExito(this, "Cuenta creada exitosamente. Ya puedes iniciar sesion.");
            dispose(); // cerrar el dialogo al registrarse correctamente
        }
    }
}
