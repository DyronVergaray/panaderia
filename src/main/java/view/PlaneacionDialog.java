package panaderia.view;

/**
 * PlaneacionDialog.java
 * ---------------------
 * Dialogo modal para gestionar la planeacion de materias primas
 * de un pedido especifico.
 *
 * Funcionalidades:
 *   - Muestra en tabla las materias primas ya registradas para el pedido.
 *   - Permite agregar nuevas entradas seleccionando materia, medicion y cantidad.
 *   - Filtra automaticamente las mediciones compatibles al cambiar la materia
 *     seleccionada (peso: kg/g | volumen: L/mL).
 *   - Permite eliminar entradas de planeacion individuales.
 *
 * Este dialogo es clave para la aprobacion de pedidos: el administrador
 * debe registrar aqui las materias necesarias antes de poder aprobar.
 * Si no hay entradas, el sistema bloquea la aprobacion.
 */

import panaderia.controller.AdminController;
import panaderia.model.entities.MateriaPPlaneacion;
import panaderia.model.entities.MateriaPrima;
import panaderia.model.entities.Medicion;
import panaderia.view.utils.ViewUtils;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class PlaneacionDialog extends JDialog {

    private final int             idPedido;
    private final AdminController ctrl;

    private JTable            tablaPlaneacion;
    private DefaultTableModel modeloPlaneacion;
    private JComboBox<MateriaPrima> cmbMateria;
    private JComboBox<Medicion>     cmbMedicion;
    private JSpinner          spnCantidad;
    private JButton           btnAgregar, btnEliminar;

    public PlaneacionDialog(Window padre, int idPedido, AdminController ctrl) {
        super(padre, "Planeacion de materia prima — Pedido #" + idPedido,
              ModalityType.APPLICATION_MODAL);
        this.idPedido = idPedido;
        this.ctrl     = ctrl;
        initComponents();
        cargarDatos(); // cargar materias, mediciones y tabla al abrir
        setLocationRelativeTo(padre);
        setVisible(true);
    }

    /** Construye la tabla de planeacion y el formulario de agregar entrada. */
    private void initComponents() {
        setSize(680, 500);
        setResizable(false);

        JPanel root = ViewUtils.panelFondo();
        root.setLayout(new BorderLayout(0, 12));
        root.setBorder(new EmptyBorder(16, 20, 16, 20));
        setContentPane(root);

        // ── Tabla con las entradas de planeacion del pedido ───────────────────
        String[] cols = {"Cod.", "Materia Prima", "Cantidad", "Medicion"};
        modeloPlaneacion = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaPlaneacion = new JTable(modeloPlaneacion);
        ViewUtils.estilizarTabla(tablaPlaneacion);
        root.add(new JScrollPane(tablaPlaneacion), BorderLayout.CENTER);

        // ── Formulario para agregar nueva entrada de planeacion ───────────────
        JPanel pForm = ViewUtils.panelFondo();
        pForm.setLayout(new GridBagLayout());
        pForm.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO),
            "Agregar materia prima al pedido"));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6, 8, 6, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;

        g.gridy = 0; g.gridx = 0; g.weightx = 0;
        pForm.add(ViewUtils.label("Materia:"), g);
        g.gridx = 1; g.weightx = 1;
        cmbMateria = new JComboBox<>();
        cmbMateria.setFont(ViewUtils.FUENTE_NORMAL);
        pForm.add(cmbMateria, g);

        g.gridy = 1; g.gridx = 0; g.weightx = 0;
        pForm.add(ViewUtils.label("Medicion:"), g);
        g.gridx = 1; g.weightx = 1;
        cmbMedicion = new JComboBox<>();
        cmbMedicion.setFont(ViewUtils.FUENTE_NORMAL);
        pForm.add(cmbMedicion, g);

        g.gridy = 2; g.gridx = 0; g.weightx = 0;
        pForm.add(ViewUtils.label("Cantidad:"), g);
        g.gridx = 1; g.weightx = 0.3;
        spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 99999, 1));
        spnCantidad.setFont(ViewUtils.FUENTE_NORMAL);
        pForm.add(spnCantidad, g);

        g.gridy = 3; g.gridx = 0; g.gridwidth = 2; g.weightx = 1;
        btnAgregar = ViewUtils.botonPrimario("Agregar");
        pForm.add(btnAgregar, g);

        // ── Boton para eliminar la fila seleccionada ──────────────────────────
        JPanel pBotones = ViewUtils.panelFondo();
        pBotones.setLayout(new FlowLayout(FlowLayout.RIGHT));
        btnEliminar = ViewUtils.botonPeligro("Eliminar fila seleccionada");
        pBotones.add(btnEliminar);

        JPanel pSur = ViewUtils.panelFondo();
        pSur.setLayout(new BorderLayout());
        pSur.add(pForm,    BorderLayout.CENTER);
        pSur.add(pBotones, BorderLayout.SOUTH);
        root.add(pSur, BorderLayout.SOUTH);

        // Al cambiar la materia, actualizar las mediciones compatibles en el combo
        cmbMateria.addActionListener(e -> filtrarMediciones());
        btnAgregar.addActionListener(e -> agregarPlaneacion());
        btnEliminar.addActionListener(e -> eliminarPlaneacion());
    }

    /** Carga las materias primas, mediciones y la tabla inicial del pedido. */
    private void cargarDatos() {
        try {
            List<MateriaPrima> materias   = ctrl.listarMateriasPrimas();
            List<Medicion>     mediciones = ctrl.listarMediciones();

            cmbMateria.removeAllItems();
            for (MateriaPrima m : materias) cmbMateria.addItem(m);

            cmbMedicion.removeAllItems();
            for (Medicion m : mediciones) cmbMedicion.addItem(m);

            filtrarMediciones(); // aplicar filtro inicial segun la primera materia
            cargarTabla();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al cargar datos: " + ex.getMessage());
        }
    }

    /**
     * Filtra el combo de mediciones mostrando solo las compatibles con la materia
     * seleccionada (mismo grupo: peso kg/g o volumen L/mL).
     * Se llama automaticamente al cambiar la materia en el combo.
     */
    private void filtrarMediciones() {
        MateriaPrima seleccionada = (MateriaPrima) cmbMateria.getSelectedItem();
        if (seleccionada == null) return;

        try {
            List<Medicion> todasMediciones = ctrl.listarMediciones();
            cmbMedicion.removeAllItems();

            Medicion medBase = new Medicion(seleccionada.getIdMedicion(), "");
            for (Medicion m : todasMediciones) {
                Medicion medCandidata = new Medicion(m.getIdMedicion(), "");
                // Solo agregar mediciones del mismo grupo que la materia
                if ((medBase.esPeso()    && medCandidata.esPeso()) ||
                    (medBase.esVolumen() && medCandidata.esVolumen())) {
                    cmbMedicion.addItem(m);
                }
            }
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al filtrar mediciones: " + ex.getMessage());
        }
    }

    /**
     * Recarga la tabla con las entradas de planeacion actuales del pedido.
     * Se llama despues de cada agregar o eliminar para mantener la vista sincronizada.
     */
    private void cargarTabla() throws Exception {
        List<MateriaPPlaneacion> lista = ctrl.listarPlaneacion(idPedido);
        modeloPlaneacion.setRowCount(0);
        for (MateriaPPlaneacion p : lista) {
            modeloPlaneacion.addRow(new Object[]{
                p.getIdPlaneacion(),
                p.getNombreMateria(),
                p.getCantidadMateria(),
                p.getNombreMedicion()
            });
        }
    }

    /**
     * Agrega una nueva entrada de materia prima a la planeacion del pedido.
     * El controlador valida la compatibilidad de medidas antes de guardar.
     */
    private void agregarPlaneacion() {
        MateriaPrima materia  = (MateriaPrima) cmbMateria.getSelectedItem();
        Medicion     medicion = (Medicion)     cmbMedicion.getSelectedItem();
        if (materia == null || medicion == null) {
            ViewUtils.mostrarError(this, "Selecciona materia y medicion.");
            return;
        }
        int cantidad = (int) spnCantidad.getValue();
        try {
            String error = ctrl.agregarPlaneacion(
                idPedido, materia.getIdMateriaP(), medicion.getIdMedicion(), cantidad);
            if (error != null) ViewUtils.mostrarError(this, error);
            else cargarTabla(); // refrescar tabla al agregar exitosamente
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }

    /**
     * Elimina la entrada de planeacion seleccionada en la tabla tras confirmacion.
     */
    private void eliminarPlaneacion() {
        int fila = tablaPlaneacion.getSelectedRow();
        if (fila < 0) { ViewUtils.mostrarError(this, "Selecciona una fila."); return; }
        if (!ViewUtils.confirmar(this, "¿Eliminar esta entrada de planeacion?")) return;

        int idPlaneacion = (int) modeloPlaneacion.getValueAt(fila, 0);
        try {
            ctrl.eliminarPlaneacion(idPlaneacion);
            cargarTabla();
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error: " + ex.getMessage());
        }
    }
}
