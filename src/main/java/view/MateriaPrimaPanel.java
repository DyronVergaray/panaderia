package panaderia.view;

/**
 * MateriaPrimaPanel.java
 * ----------------------
 * Panel de gestion del inventario de materias primas dentro del AdminFrame.
 *
 * Funcionalidades:
 *   - Tabla con todas las materias primas, su medicion base y stock actual.
 *     Se puede ordenar por cualquier columna (ascendente/descendente)
 *     haciendo clic en su encabezado.
 *   - Boton "Agregar materia prima": registra una nueva materia con medicion base
 *     y stock inicial. La medicion base determina el grupo (peso o volumen)
 *     que restringe las mediciones usables en solicitudes y planeaciones.
 *   - Boton "Ajuste de stock": permite al admin sumar o restar una cantidad
 *     al stock de la materia seleccionada para corregir desfases o errores.
 *     Si la resta dejaria el stock negativo, la operacion se cancela.
 *   - Boton "Refrescar": recarga la tabla desde la base de datos.
 */

import panaderia.controller.AdminController;
import panaderia.model.entities.MateriaPrima;
import panaderia.model.entities.Medicion;
import panaderia.view.utils.ViewUtils;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MateriaPrimaPanel extends JPanel {

    private final AdminController ctrl = new AdminController();

    private JTable            tablaMateria;
    private DefaultTableModel modeloMateria;

    public MateriaPrimaPanel() {
        initComponents();
        cargarDatos();
    }

    /** Construye la tabla y los botones de gestion de materias primas. */
    private void initComponents() {
        setLayout(new BorderLayout(0, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(new EmptyBorder(16, 16, 16, 16));

        add(ViewUtils.labelSubtitulo("Gestion de Materias Primas"), BorderLayout.NORTH);

        // Tabla de materias primas con ID, nombre, medicion base y stock (no editable)
        String[] cols = {"ID", "Nombre", "Medicion base", "Stock"};
        modeloMateria = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (getRowCount() == 0) return Object.class;
                Object valor = getValueAt(0, columnIndex);
                return valor != null ? valor.getClass() : Object.class;
            }
        };
        tablaMateria = new JTable(modeloMateria);
        ViewUtils.estilizarTabla(tablaMateria);
        tablaMateria.setAutoCreateRowSorter(true); // ordenar asc/desc con clic en el encabezado
        tablaMateria.getColumnModel().getColumn(0).setMaxWidth(40);
        tablaMateria.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablaMateria.getColumnModel().getColumn(3).setPreferredWidth(100);
        add(new JScrollPane(tablaMateria), BorderLayout.CENTER);

        // Panel de botones
        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        JButton btnAjuste    = ViewUtils.botonSecundario("Ajuste de stock");
        JButton btnAgregar   = ViewUtils.botonPrimario("+ Agregar materia prima");

        pBotones.add(btnRefrescar);
        pBotones.add(btnAjuste);
        pBotones.add(btnAgregar);
        add(pBotones, BorderLayout.SOUTH);

        btnRefrescar.addActionListener(e -> cargarDatos());
        btnAgregar.addActionListener(e -> dialogoAgregar());
        btnAjuste.addActionListener(e -> dialogoAjuste());
    }

    /** Carga todas las materias primas desde la base de datos y las muestra en la tabla. */
    private void cargarDatos() {
        try {
            List<MateriaPrima> lista = ctrl.listarMateriasPrimas();
            modeloMateria.setRowCount(0);
            for (MateriaPrima m : lista)
                modeloMateria.addRow(new Object[]{
                    m.getIdMateriaP(), m.getNombreMateria(),
                    m.getNombreMedicion(), m.getStock()
                });
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar materias primas: " + ex.getMessage());
        }
    }

    /**
     * Abre un dialogo para registrar una nueva materia prima.
     * El admin selecciona nombre, medicion base y stock inicial.
     * La medicion base define el grupo (peso: kg/g o volumen: L/mL)
     * que se usara para validar compatibilidad en solicitudes y planeaciones.
     */
    private void dialogoAgregar() {
        try {
            List<Medicion> mediciones = ctrl.listarMediciones();
            JTextField txtNombre  = ViewUtils.campoTexto(20);
            JTextField txtStock   = ViewUtils.campoTexto(10);
            txtStock.setText("0"); // stock inicial por defecto
            JComboBox<Medicion> cmbMedicion = new JComboBox<>(mediciones.toArray(new Medicion[0]));
            cmbMedicion.setFont(ViewUtils.FUENTE_NORMAL);

            JPanel dlg = ViewUtils.panelFondo();
            dlg.setLayout(new GridLayout(4, 2, 6, 8));
            dlg.add(ViewUtils.label("Nombre *"));        dlg.add(txtNombre);
            dlg.add(ViewUtils.label("Medicion base *")); dlg.add(cmbMedicion);
            dlg.add(ViewUtils.label("Stock inicial"));   dlg.add(txtStock);
            // Nota explicativa sobre los grupos de medicion
            JLabel nota = ViewUtils.label("<html><i>Peso: kg/g  |  Volumen: L/mL</i></html>");
            nota.setForeground(Color.GRAY);
            dlg.add(nota); dlg.add(new JLabel());

            int res = JOptionPane.showConfirmDialog(this, dlg, "Agregar materia prima",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;

            Medicion med = (Medicion) cmbMedicion.getSelectedItem();
            String error = ctrl.agregarMateriaPrima(
                txtNombre.getText(), med.getIdMedicion(), txtStock.getText());
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarDatos();

        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Abre un dialogo para ajustar manualmente el stock de la materia seleccionada.
     * El admin elige entre sumar o restar una cantidad al stock actual.
     * Si la resta dejaria el stock negativo, el controlador cancela la operacion.
     * Util para corregir desfases pequeños en el inventario.
     */
    private void dialogoAjuste() {
        int filaVista = tablaMateria.getSelectedRow();
        if (filaVista < 0) {
            ViewUtils.mostrarError(this, "Selecciona una materia prima para ajustar su stock.");
            return;
        }
        int fila = tablaMateria.convertRowIndexToModel(filaVista);

        // Obtener datos de la fila seleccionada para mostrarlos en el dialogo
        int    idMateriaP    = (int)    modeloMateria.getValueAt(fila, 0);
        String nombreMateria = (String) modeloMateria.getValueAt(fila, 1);
        Object stockActual   =          modeloMateria.getValueAt(fila, 3);

        JTextField txtCantidad = ViewUtils.campoTexto(12);
        // Radio buttons para elegir operacion: sumar o restar
        JRadioButton rbSumar  = new JRadioButton("Sumar al stock", true);
        JRadioButton rbRestar = new JRadioButton("Restar del stock");
        rbSumar.setFont(ViewUtils.FUENTE_NORMAL);
        rbRestar.setFont(ViewUtils.FUENTE_NORMAL);
        rbSumar.setBackground(ViewUtils.COLOR_FONDO);
        rbRestar.setBackground(ViewUtils.COLOR_FONDO);
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbSumar);
        grupo.add(rbRestar);

        JPanel dlg = ViewUtils.panelFondo();
        dlg.setLayout(new GridLayout(5, 2, 6, 8));
        dlg.add(ViewUtils.label("Materia prima:"));
        dlg.add(ViewUtils.label(nombreMateria));
        dlg.add(ViewUtils.label("Stock actual:"));
        dlg.add(ViewUtils.label(stockActual.toString()));
        dlg.add(ViewUtils.label("Operacion:"));
        JPanel pRadio = ViewUtils.panelFondo();
        pRadio.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 0));
        pRadio.add(rbSumar);
        pRadio.add(rbRestar);
        dlg.add(pRadio);
        dlg.add(new JLabel());
        dlg.add(ViewUtils.label("Cantidad *"));
        dlg.add(txtCantidad);

        int res = JOptionPane.showConfirmDialog(this, dlg,
            "Ajuste de stock — " + nombreMateria,
            JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            boolean esSuma = rbSumar.isSelected();
            String error = ctrl.ajustarStock(idMateriaP, txtCantidad.getText(), esSuma);
            if (error != null) {
                ViewUtils.mostrarError(this, error);
            } else {
                String op = esSuma ? "sumado" : "restado";
                ViewUtils.mostrarExito(this, "Ajuste aplicado: " + txtCantidad.getText()
                    + " " + op + " al stock de " + nombreMateria + ".");
                cargarDatos(); // refrescar tabla para mostrar el nuevo stock
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
