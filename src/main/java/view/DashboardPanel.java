package panaderia.view;

/**
 * DashboardPanel.java
 * --------------------
 * Panel del Dashboard de satisfaccion del cliente para el panel del
 * administrador. Muestra tarjetas KPI, graficos de barras y dona, y una
 * tabla de problemas reportados, con dos capas de filtrado:
 *
 *   1. Filtro de fecha (Todos / Dia especifico / Mes / Año / Rango) — dispara
 *      una nueva consulta a MongoDB + SQL Server.
 *   2. Filtros adicionales (Producto, Calidad, Estado del pedido, Problema)
 *      y "cross-filter": un clic en una barra o seccion de dona filtra el
 *      resto de los graficos usando ese valor — todo en memoria, sin volver
 *      a consultar la base de datos, para que sea instantaneo (similar a
 *      Power BI, aunque de forma mas basica: una sola seleccion a la vez).
 *
 * El boton "Refrescar" vuelve a consultar Mongo/SQL Server sin perder el
 * rango de fechas activo (util para traer respuestas nuevas de la encuesta).
 */

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartMouseEvent;
import org.jfree.chart.ChartMouseListener;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.axis.CategoryAxis;
import org.jfree.chart.axis.CategoryLabelPositions;
import org.jfree.chart.axis.ValueAxis;
import org.jfree.chart.entity.CategoryItemEntity;
import org.jfree.chart.entity.ChartEntity;
import org.jfree.chart.entity.PieSectionEntity;
import org.jfree.chart.labels.StandardPieSectionLabelGenerator;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.RingPlot;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.title.TextTitle;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import panaderia.controller.DashboardController;
import panaderia.controller.DashboardController.DashboardData;
import panaderia.controller.DashboardController.FiltroDashboard;
import panaderia.controller.DashboardController.RespuestaEnriquecida;
import panaderia.view.utils.ViewUtils;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.Desktop;
import java.io.File;
import java.sql.SQLException;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;

public class DashboardPanel extends JPanel {

    private final DashboardController controller = new DashboardController();

    // ── Fuentes y colores compactos para los graficos ────────────────────────
    private static final Font FUENTE_TITULO_CHART = new Font("Segoe UI", Font.BOLD, 12);
    private static final Font FUENTE_EJES         = new Font("Segoe UI", Font.PLAIN, 10);
    private static final Font FUENTE_TICKS        = new Font("Segoe UI", Font.PLAIN, 9);
    private static final Font FUENTE_LEYENDA      = new Font("Segoe UI", Font.PLAIN, 10);
    private static final Dimension TAMANO_CHART   = new Dimension(300, 220);

    // Paleta para graficos con mas de 2 categorias (ej. estados de pedido)
    private static final Color[] PALETA_ESTADOS = {
        ViewUtils.COLOR_PRIMARIO, ViewUtils.COLOR_SECUNDARIO, ViewUtils.COLOR_EXITO,
        ViewUtils.COLOR_ADVERTENCIA, ViewUtils.COLOR_PELIGRO, new Color(120, 90, 150)
    };

    // ── Datos en memoria (se recargan de BD solo con "Aplicar filtro"/"Refrescar") ─
    private List<RespuestaEnriquecida> respuestasCargadas = new java.util.ArrayList<>();
    private Map<String, Integer> pedidosPorEstadoSQL = new java.util.LinkedHashMap<>();
    private final FiltroDashboard filtroActivo = new FiltroDashboard();
    private Date fechaDesdeActual;
    private Date fechaHastaActual;
    private boolean actualizandoUI = false; // evita bucles al sincronizar combos con clics

    // ── Componentes del filtro de fecha ──────────────────────────────────────
    private JComboBox<String> comboTipoFiltro;
    private JPanel            panelValoresFiltroFecha;
    private JSpinner          spinnerDiaUnico;
    private JComboBox<String> comboMes;
    private JSpinner          spinnerAñoMes;
    private JSpinner          spinnerAñoUnico;
    private JSpinner          spinnerRangoDesde;
    private JSpinner          spinnerRangoHasta;
    private JLabel            labelCargando;

    // ── Componentes de filtros adicionales ───────────────────────────────────
    private JComboBox<String> comboProducto;
    private JComboBox<String> comboCalidad;
    private JComboBox<String> comboEstado;
    private JComboBox<String> comboProblema;
    private JLabel            labelFiltroActivo;

    // ── Componentes que se refrescan al filtrar ──────────────────────────────
    private JPanel      panelKpis;
    private JPanel      panelGraficos;
    private JTable       tablaProblemas;
    private DefaultTableModel modeloTablaProblemas;

    private static final String TODOS = "Todos";
    private static final String RUTA_POWER_BI =
        "C:\\Users\\tilac\\OneDrive\\Documentos\\Panaderia_Reseñas.pbix";
    private static final String[] MESES = {
        "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
        "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre"
    };

    public DashboardPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(ViewUtils.COLOR_FONDO);
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(construirEncabezado(), BorderLayout.NORTH);
        add(construirCentro(), BorderLayout.CENTER);

        cargarDesdeBD(null, null); // carga inicial: todas las respuestas
    }

    // ── Encabezado: titulo + filtro de fecha + filtros adicionales ───────────

    private JPanel construirEncabezado() {
        JPanel encabezado = ViewUtils.panelFondo();
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));

        JLabel titulo = ViewUtils.labelTitulo("Dashboard de Satisfaccion del Cliente");
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filaFecha = construirFilaFiltroFecha();
        filaFecha.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel filaExtra = construirFilaFiltrosAdicionales();
        filaExtra.setAlignmentX(Component.LEFT_ALIGNMENT);

        encabezado.add(titulo);
        encabezado.add(Box.createVerticalStrut(6));
        encabezado.add(filaFecha);
        encabezado.add(Box.createVerticalStrut(4));
        encabezado.add(filaExtra);
        return encabezado;
    }

    /**
     * Abre el archivo de Power BI (.pbix) con la aplicacion asociada
     * del sistema operativo (normalmente Power BI Desktop).
     */
    private void abrirPowerBi() {
        try {
            File archivo = new File(RUTA_POWER_BI);
            if (!archivo.exists()) {
                ViewUtils.mostrarError(this, "No se encontro el archivo de Power BI en:\n" + RUTA_POWER_BI);
                return;
            }
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN))
                Desktop.getDesktop().open(archivo);
            else
                ViewUtils.mostrarError(this, "Esta funcion no esta soportada en este sistema.");
        } catch (Exception ex) {
            ViewUtils.mostrarError(this, "Error al abrir el archivo de Power BI: " + ex.getMessage());
        }
    }

    private JPanel construirFilaFiltroFecha() {
        JPanel panel = ViewUtils.panelFondo();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 6));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        panel.add(ViewUtils.label("Fecha:"));

        comboTipoFiltro = new JComboBox<>(new String[]{
            TODOS, "Dia especifico", "Mes", "Año", "Rango de fechas"
        });
        comboTipoFiltro.setFont(ViewUtils.FUENTE_NORMAL);
        comboTipoFiltro.addActionListener(e -> actualizarValoresFiltroFecha());
        panel.add(comboTipoFiltro);

        panelValoresFiltroFecha = ViewUtils.panelFondo();
        panelValoresFiltroFecha.setLayout(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panel.add(panelValoresFiltroFecha);

        JButton btnAplicar = ViewUtils.botonPrimario("Aplicar filtro");
        btnAplicar.addActionListener(e -> aplicarFiltroFecha());
        panel.add(btnAplicar);

        JButton btnRefrescar = ViewUtils.botonSecundario("Refrescar");
        btnRefrescar.addActionListener(e -> cargarDesdeBD(fechaDesdeActual, fechaHastaActual));
        panel.add(btnRefrescar);

        JButton btnAbrirPowerBi = ViewUtils.botonSecundario("Abrir PowerBi");
        btnAbrirPowerBi.addActionListener(e -> abrirPowerBi());
        panel.add(btnAbrirPowerBi);

        labelCargando = ViewUtils.label("");
        panel.add(labelCargando);

        inicializarSpinners();
        actualizarValoresFiltroFecha();

        return panel;
    }

    private JPanel construirFilaFiltrosAdicionales() {
        JPanel panel = ViewUtils.panelFondo();
        panel.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 4));
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO),
            BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        panel.add(ViewUtils.label("Filtros:"));

        comboProducto = new JComboBox<>(new String[]{TODOS});
        comboProducto.setFont(ViewUtils.FUENTE_NORMAL);
        comboProducto.addActionListener(e -> {
            if (actualizandoUI) return;
            filtroActivo.producto = valorOnull(comboProducto);
            aplicarFiltrosYRefrescar();
        });
        panel.add(ViewUtils.label("Producto:"));
        panel.add(comboProducto);

        comboCalidad = new JComboBox<>(new String[]{TODOS, "1", "2", "3", "4", "5"});
        comboCalidad.setFont(ViewUtils.FUENTE_NORMAL);
        comboCalidad.addActionListener(e -> {
            if (actualizandoUI) return;
            String v = valorOnull(comboCalidad);
            filtroActivo.calidad = v != null ? Integer.parseInt(v) : null;
            aplicarFiltrosYRefrescar();
        });
        panel.add(ViewUtils.label("Calidad:"));
        panel.add(comboCalidad);

        comboEstado = new JComboBox<>(new String[]{TODOS});
        comboEstado.setFont(ViewUtils.FUENTE_NORMAL);
        comboEstado.addActionListener(e -> {
            if (actualizandoUI) return;
            filtroActivo.estadoPedido = valorOnull(comboEstado);
            aplicarFiltrosYRefrescar();
        });
        panel.add(ViewUtils.label("Estado del pedido:"));
        panel.add(comboEstado);

        comboProblema = new JComboBox<>(new String[]{TODOS, "Si", "No"});
        comboProblema.setFont(ViewUtils.FUENTE_NORMAL);
        comboProblema.addActionListener(e -> {
            if (actualizandoUI) return;
            String v = valorOnull(comboProblema);
            filtroActivo.tuvoProblema = v != null ? v.equals("Si") : null;
            aplicarFiltrosYRefrescar();
        });
        panel.add(ViewUtils.label("Tuvo problema:"));
        panel.add(comboProblema);

        JButton btnLimpiar = ViewUtils.botonSecundario("Limpiar filtros");
        btnLimpiar.addActionListener(e -> limpiarFiltros());
        panel.add(btnLimpiar);

        labelFiltroActivo = ViewUtils.label("");
        labelFiltroActivo.setForeground(ViewUtils.COLOR_PRIMARIO);
        panel.add(labelFiltroActivo);

        return panel;
    }

    private String valorOnull(JComboBox<String> combo) {
        String v = (String) combo.getSelectedItem();
        return TODOS.equals(v) ? null : v;
    }

    private void inicializarSpinners() {
        spinnerDiaUnico   = crearSpinnerFecha();
        spinnerAñoMes     = crearSpinnerAño();
        spinnerAñoUnico   = crearSpinnerAño();
        spinnerRangoDesde = crearSpinnerFecha();
        spinnerRangoHasta = crearSpinnerFecha();

        comboMes = new JComboBox<>(MESES);
        comboMes.setFont(ViewUtils.FUENTE_NORMAL);
        comboMes.setSelectedIndex(Calendar.getInstance().get(Calendar.MONTH));
    }

    private JSpinner crearSpinnerFecha() {
        JSpinner spinner = new JSpinner(new SpinnerDateModel());
        spinner.setEditor(new JSpinner.DateEditor(spinner, "dd/MM/yyyy"));
        spinner.setFont(ViewUtils.FUENTE_NORMAL);
        return spinner;
    }

    private JSpinner crearSpinnerAño() {
        int añoActual = Calendar.getInstance().get(Calendar.YEAR);
        JSpinner spinner = new JSpinner(new SpinnerNumberModel(añoActual, 2000, 2100, 1));
        spinner.setFont(ViewUtils.FUENTE_NORMAL);
        spinner.setEditor(new JSpinner.NumberEditor(spinner, "#"));
        return spinner;
    }

    private void actualizarValoresFiltroFecha() {
        panelValoresFiltroFecha.removeAll();
        String tipo = (String) comboTipoFiltro.getSelectedItem();

        switch (tipo) {
            case "Dia especifico":
                panelValoresFiltroFecha.add(spinnerDiaUnico);
                break;
            case "Mes":
                panelValoresFiltroFecha.add(comboMes);
                panelValoresFiltroFecha.add(spinnerAñoMes);
                break;
            case "Año":
                panelValoresFiltroFecha.add(spinnerAñoUnico);
                break;
            case "Rango de fechas":
                panelValoresFiltroFecha.add(ViewUtils.label("Desde:"));
                panelValoresFiltroFecha.add(spinnerRangoDesde);
                panelValoresFiltroFecha.add(ViewUtils.label("Hasta:"));
                panelValoresFiltroFecha.add(spinnerRangoHasta);
                break;
            default: // "Todos"
        }
        panelValoresFiltroFecha.revalidate();
        panelValoresFiltroFecha.repaint();
    }

    /** Calcula el rango [desde, hasta] segun el filtro de fecha elegido y recarga desde BD. */
    private void aplicarFiltroFecha() {
        String tipo = (String) comboTipoFiltro.getSelectedItem();
        Date desde = null, hasta = null;
        Calendar cal = Calendar.getInstance();

        switch (tipo) {
            case "Dia especifico":
                cal.setTime((Date) spinnerDiaUnico.getValue());
                desde = iniciarDia(cal); hasta = finalizarDia(cal);
                break;
            case "Mes":
                cal.set((int) spinnerAñoMes.getValue(), comboMes.getSelectedIndex(), 1, 0, 0, 0);
                desde = iniciarDia(cal);
                cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
                hasta = finalizarDia(cal);
                break;
            case "Año":
                int año = (int) spinnerAñoUnico.getValue();
                cal.set(año, Calendar.JANUARY, 1, 0, 0, 0);
                desde = iniciarDia(cal);
                cal.set(año, Calendar.DECEMBER, 31, 0, 0, 0);
                hasta = finalizarDia(cal);
                break;
            case "Rango de fechas":
                cal.setTime((Date) spinnerRangoDesde.getValue());
                desde = iniciarDia(cal);
                cal.setTime((Date) spinnerRangoHasta.getValue());
                hasta = finalizarDia(cal);
                if (desde.after(hasta)) {
                    ViewUtils.mostrarError(this, "La fecha 'Desde' no puede ser posterior a 'Hasta'.");
                    return;
                }
                break;
            default: // "Todos"
        }
        cargarDesdeBD(desde, hasta);
    }

    private Date iniciarDia(Calendar cal) {
        Calendar c = (Calendar) cal.clone();
        c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0);
        return c.getTime();
    }

    private Date finalizarDia(Calendar cal) {
        Calendar c = (Calendar) cal.clone();
        c.set(Calendar.HOUR_OF_DAY, 23); c.set(Calendar.MINUTE, 59);
        c.set(Calendar.SECOND, 59); c.set(Calendar.MILLISECOND, 999);
        return c.getTime();
    }

    // ── Carga de datos (unica operacion que toca Mongo/SQL Server) ──────────

    private void cargarDesdeBD(Date desde, Date hasta) {
        labelCargando.setText("Cargando...");
        fechaDesdeActual = desde;
        fechaHastaActual = hasta;

        SwingWorker<Object[], Void> worker = new SwingWorker<>() {
            @Override
            protected Object[] doInBackground() throws SQLException {
                List<RespuestaEnriquecida> respuestas = controller.cargarRespuestas(desde, hasta);
                Map<String, Integer> estadosSQL = controller.pedidosPorEstadoSQL(desde, hasta);
                return new Object[]{respuestas, estadosSQL};
            }

            @Override
            @SuppressWarnings("unchecked")
            protected void done() {
                try {
                    Object[] resultado = get();
                    respuestasCargadas   = (List<RespuestaEnriquecida>) resultado[0];
                    pedidosPorEstadoSQL  = (Map<String, Integer>) resultado[1];
                    labelCargando.setText("");
                    filtroActivo.limpiar();
                    poblarCombosDinamicos();
                    aplicarFiltrosYRefrescar();
                } catch (Exception e) {
                    labelCargando.setText("");
                    ViewUtils.mostrarError(DashboardPanel.this,
                        "No se pudieron cargar los datos del dashboard.\n"
                        + "Verifica que MongoDB este corriendo en localhost:27017 "
                        + "y que SQL Server este disponible.\n\nDetalle: " + e.getMessage());
                }
            }
        };
        worker.execute();
    }

    /** Repuebla los combos de Producto y Estado con los valores presentes en los datos cargados. */
    private void poblarCombosDinamicos() {
        actualizandoUI = true;
        comboProducto.removeAllItems();
        comboProducto.addItem(TODOS);
        for (String p : controller.listarProductosDisponibles(respuestasCargadas)) comboProducto.addItem(p);

        comboEstado.removeAllItems();
        comboEstado.addItem(TODOS);
        for (String e : controller.listarEstadosDisponibles(respuestasCargadas)) comboEstado.addItem(e);

        comboCalidad.setSelectedItem(TODOS);
        comboProblema.setSelectedItem(TODOS);
        actualizandoUI = false;
    }

    /** Limpia todos los filtros (fecha se conserva) y vuelve a mostrar todos los datos cargados. */
    private void limpiarFiltros() {
        filtroActivo.limpiar();
        actualizandoUI = true;
        comboProducto.setSelectedItem(TODOS);
        comboCalidad.setSelectedItem(TODOS);
        comboEstado.setSelectedItem(TODOS);
        comboProblema.setSelectedItem(TODOS);
        actualizandoUI = false;
        aplicarFiltrosYRefrescar();
    }

    /** Sincroniza los combos visibles con el filtro activo (usado tras un clic en un grafico). */
    private void sincronizarCombosConFiltro() {
        actualizandoUI = true;
        comboProducto.setSelectedItem(filtroActivo.producto != null ? filtroActivo.producto : TODOS);
        comboCalidad.setSelectedItem(filtroActivo.calidad != null ? String.valueOf(filtroActivo.calidad) : TODOS);
        comboEstado.setSelectedItem(filtroActivo.estadoPedido != null ? filtroActivo.estadoPedido : TODOS);
        comboProblema.setSelectedItem(filtroActivo.tuvoProblema != null
            ? (filtroActivo.tuvoProblema ? "Si" : "No") : TODOS);
        actualizandoUI = false;
    }

    /** Aplica los filtros activos en memoria y reconstruye KPIs, graficos y tabla. */
    private void aplicarFiltrosYRefrescar() {
        List<RespuestaEnriquecida> filtradas = controller.filtrar(respuestasCargadas, filtroActivo);
        DashboardData data = controller.agregar(filtradas);
        refrescarVista(data);

        String desc = filtroActivo.describir();
        labelFiltroActivo.setText(desc.isEmpty() ? "" : "Filtro activo:  " + desc);
    }

    // ── Centro: KPIs + graficos + tabla ──────────────────────────────────────

    private JScrollPane construirCentro() {
        JPanel contenedor = ViewUtils.panelFondo();
        contenedor.setLayout(new BoxLayout(contenedor, BoxLayout.Y_AXIS));

        panelKpis = ViewUtils.panelFondo();
        panelKpis.setLayout(new GridLayout(1, 4, 12, 0));
        panelKpis.setAlignmentX(Component.LEFT_ALIGNMENT);
        panelKpis.setMaximumSize(new Dimension(Integer.MAX_VALUE, 90));

        panelGraficos = ViewUtils.panelFondo();
        panelGraficos.setLayout(new GridLayout(0, 2, 10, 10));
        panelGraficos.setAlignmentX(Component.LEFT_ALIGNMENT);

        modeloTablaProblemas = new DefaultTableModel(
            new Object[]{"ID Pedido", "Problema", "Reseña"}, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tablaProblemas = new JTable(modeloTablaProblemas);
        ViewUtils.estilizarTabla(tablaProblemas);
        JScrollPane scrollTabla = new JScrollPane(tablaProblemas);
        scrollTabla.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollTabla.setPreferredSize(new Dimension(100, 200));
        scrollTabla.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));
        scrollTabla.setBorder(BorderFactory.createTitledBorder("Problemas reportados por clientes"));

        contenedor.add(panelKpis);
        contenedor.add(Box.createVerticalStrut(10));
        contenedor.add(panelGraficos);
        contenedor.add(Box.createVerticalStrut(10));
        contenedor.add(scrollTabla);

        JScrollPane scrollGeneral = new JScrollPane(contenedor);
        scrollGeneral.setBorder(null);
        scrollGeneral.getVerticalScrollBar().setUnitIncrement(16);
        return scrollGeneral;
    }

    /** Reconstruye tarjetas KPI, graficos y tabla con los datos ya filtrados/agregados. */
    private void refrescarVista(DashboardData data) {
        panelKpis.removeAll();
        panelKpis.add(tarjetaKpi("Promedio Calidad", String.format("%.2f", data.promedioCalidad), ViewUtils.COLOR_PRIMARIO));
        panelKpis.add(tarjetaKpi("Promedio Delivery", String.format("%.2f", data.promedioDelivery), ViewUtils.COLOR_PRIMARIO));
        panelKpis.add(tarjetaKpi("% Recomendaria", String.format("%.1f%%", data.porcentajeRecomendaria()), ViewUtils.COLOR_EXITO));
        panelKpis.add(tarjetaKpi("Total Respuestas", String.valueOf(data.totalRespuestas), ViewUtils.COLOR_SECUNDARIO.darker()));

        panelGraficos.removeAll();
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoBarrasEnteros("Calidad del Producto", "Calificacion", "Cantidad", data.distribucionCalidad),
            (f, v) -> f.calidad = Integer.parseInt(v)), "Calidad del Producto"));
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoBarrasEnteros("Servicio de Delivery", "Calificacion", "Cantidad", data.distribucionDelivery),
            (f, v) -> f.delivery = Integer.parseInt(v)), "Servicio de Delivery"));
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoDona("Cumplio Expectativas", data.cumplioSiNo),
            (f, v) -> f.cumplioExpectativas = v), "Cumplio Expectativas"));
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoDona("Llego a Tiempo", data.llegoATiempoSiNo),
            (f, v) -> f.llegoATiempo = v), "Llego a Tiempo"));
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoDona("Volveria a Comprar", data.volveriaSiNo),
            (f, v) -> f.volveria = v), "Volveria a Comprar"));
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoDona("Recomendaria la Panaderia", data.recomendariaSiNo),
            (f, v) -> f.recomendaria = v), "Recomendaria la Panaderia"));
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoBarrasTexto("Cantidad Vendida por Producto", "Producto", "Cantidad", data.cantidadPorProducto),
            (f, v) -> f.producto = v), "Cantidad Vendida por Producto"));
        panelGraficos.add(conBotonExpandir(registrarClic(
            graficoDona("Pedidos por Estado (SQL Server)", pedidosPorEstadoSQL),
            (f, v) -> f.estadoPedido = v), "Pedidos por Estado"));

        modeloTablaProblemas.setRowCount(0);
        for (String[] fila : data.problemasReportados) modeloTablaProblemas.addRow(fila);

        panelKpis.revalidate(); panelKpis.repaint();
        panelGraficos.revalidate(); panelGraficos.repaint();
    }

    // ── Construccion de componentes visuales ─────────────────────────────────

    private JPanel tarjetaKpi(String titulo, String valor, Color colorValor) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));

        JLabel labelValor = new JLabel(valor);
        labelValor.setFont(new Font("Segoe UI", Font.BOLD, 22));
        labelValor.setForeground(colorValor);

        JLabel labelTitulo = ViewUtils.label(titulo);
        labelTitulo.setFont(ViewUtils.FUENTE_PEQUEÑA);

        tarjeta.add(labelValor);
        tarjeta.add(labelTitulo);
        return tarjeta;
    }

    /** Interfaz funcional: aplica el valor clicado en un grafico al campo correspondiente del filtro. */
    private interface FiltroSetter {
        void aplicar(FiltroDashboard filtro, String valor);
    }

    /**
     * Envuelve un ChartPanel en un JLayeredPane con un pequeño boton "↗" en
     * la esquina superior derecha, que abre ese mismo grafico en una ventana
     * flotante mas grande (con opcion de pantalla completa).
     */
    private JComponent conBotonExpandir(ChartPanel chartPanel, String tituloVentana) {
        JLayeredPane capas = new JLayeredPane();
        capas.setPreferredSize(TAMANO_CHART);
        capas.setMinimumSize(TAMANO_CHART);
        capas.setMaximumSize(TAMANO_CHART);

        chartPanel.setBounds(0, 0, TAMANO_CHART.width, TAMANO_CHART.height);
        capas.add(chartPanel, JLayeredPane.DEFAULT_LAYER);

        JButton btnExpandir = new JButton("↗");
        btnExpandir.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnExpandir.setMargin(new Insets(0, 0, 0, 0));
        btnExpandir.setFocusPainted(false);
        btnExpandir.setBackground(Color.WHITE);
        btnExpandir.setToolTipText("Ver en ventana grande / pantalla completa");
        btnExpandir.setBounds(TAMANO_CHART.width - 24, 3, 20, 18);
        btnExpandir.addActionListener(e -> mostrarGraficoFlotante(chartPanel.getChart(), tituloVentana));
        capas.add(btnExpandir, JLayeredPane.PALETTE_LAYER);

        return capas;
    }

    /**
     * Abre una ventana (JDialog no modal) mostrando una copia mas grande del
     * grafico indicado, con un boton para alternar a pantalla completa
     * (ocupa toda la pantalla, sin bordes) y volver al tamaño normal.
     * Reutiliza el mismo objeto JFreeChart, asi que siempre refleja los
     * datos actuales del dashboard en el momento en que se abrio.
     */
    private void mostrarGraficoFlotante(JFreeChart chart, String titulo) {
        ChartPanel panelGrande = new ChartPanel(chart);
        panelGrande.setPreferredSize(new Dimension(750, 520));
        panelGrande.setMouseWheelEnabled(true);

        Window ventanaPadre = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(ventanaPadre, titulo, Dialog.ModalityType.MODELESS);
        dialogo.setLayout(new BorderLayout());

        JButton btnPantallaCompleta = ViewUtils.botonSecundario("Pantalla completa");
        boolean[] enPantallaCompleta = {false};
        Rectangle[] bordesPrevios = {null};

        btnPantallaCompleta.addActionListener(e -> {
            if (!enPantallaCompleta[0]) {
                bordesPrevios[0] = dialogo.getBounds();
                dialogo.dispose();
                dialogo.setUndecorated(true);
                Rectangle pantalla = GraphicsEnvironment.getLocalGraphicsEnvironment()
                    .getDefaultScreenDevice().getDefaultConfiguration().getBounds();
                dialogo.setBounds(pantalla);
                dialogo.setVisible(true);
                btnPantallaCompleta.setText("Salir de pantalla completa");
            } else {
                dialogo.dispose();
                dialogo.setUndecorated(false);
                dialogo.setBounds(bordesPrevios[0] != null ? bordesPrevios[0] : new Rectangle(100, 100, 900, 650));
                dialogo.setVisible(true);
                btnPantallaCompleta.setText("Pantalla completa");
            }
            enPantallaCompleta[0] = !enPantallaCompleta[0];
        });

        JButton btnCerrar = ViewUtils.botonSecundario("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());

        JPanel pTop = ViewUtils.panelFondo();
        pTop.setLayout(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        pTop.add(btnPantallaCompleta);
        pTop.add(btnCerrar);

        dialogo.add(pTop, BorderLayout.NORTH);
        dialogo.add(panelGrande, BorderLayout.CENTER);
        dialogo.pack();
        dialogo.setSize(900, 650);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }

    /** Registra un ChartMouseListener que aplica cross-filter al hacer clic en una barra o seccion. */
    private ChartPanel registrarClic(ChartPanel panel, FiltroSetter setter) {
        panel.addChartMouseListener(new ChartMouseListener() {
            @Override
            public void chartMouseClicked(ChartMouseEvent event) {
                ChartEntity entidad = event.getEntity();
                String valor = null;
                if (entidad instanceof CategoryItemEntity cie) {
                    valor = String.valueOf(cie.getColumnKey());
                } else if (entidad instanceof PieSectionEntity pse) {
                    valor = String.valueOf(pse.getSectionKey());
                }
                if (valor != null) {
                    setter.aplicar(filtroActivo, valor);
                    sincronizarCombosConFiltro();
                    aplicarFiltrosYRefrescar();
                }
            }

            @Override
            public void chartMouseMoved(ChartMouseEvent event) {}
        });
        return panel;
    }

    private ChartPanel graficoBarrasEnteros(String titulo, String ejeX, String ejeY, Map<Integer, Integer> datos) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<Integer, Integer> entry : datos.entrySet())
            dataset.addValue(entry.getValue(), ejeY, String.valueOf(entry.getKey()));
        return construirGraficoBarras(titulo, ejeX, ejeY, dataset);
    }

    private ChartPanel graficoBarrasTexto(String titulo, String ejeX, String ejeY, Map<String, Integer> datos) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (Map.Entry<String, Integer> entry : datos.entrySet())
            dataset.addValue(entry.getValue(), ejeY, entry.getKey());
        return construirGraficoBarras(titulo, ejeX, ejeY, dataset);
    }

    private ChartPanel construirGraficoBarras(String titulo, String ejeX, String ejeY, DefaultCategoryDataset dataset) {
        JFreeChart chart = ChartFactory.createBarChart(
            titulo, ejeX, ejeY, dataset, PlotOrientation.VERTICAL, false, true, false
        );
        aplicarEstiloBase(chart);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(new Color(230, 220, 205));
        plot.setOutlineVisible(false);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, ViewUtils.COLOR_PRIMARIO);
        renderer.setShadowVisible(false);
        renderer.setBarPainter(new org.jfree.chart.renderer.category.StandardBarPainter());
        renderer.setMaximumBarWidth(0.12);

        CategoryAxis ejeCategoria = plot.getDomainAxis();
        ejeCategoria.setCategoryLabelPositions(CategoryLabelPositions.UP_45);
        ejeCategoria.setLabelFont(FUENTE_EJES);
        ejeCategoria.setTickLabelFont(FUENTE_TICKS);

        ValueAxis ejeValor = plot.getRangeAxis();
        ejeValor.setLabelFont(FUENTE_EJES);
        ejeValor.setTickLabelFont(FUENTE_TICKS);

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(TAMANO_CHART);
        panel.setBorder(BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO));
        return panel;
    }

    private ChartPanel graficoDona(String titulo, Map<String, Integer> datos) {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        for (Map.Entry<String, Integer> entry : datos.entrySet())
            dataset.setValue(entry.getKey(), entry.getValue());

        JFreeChart chart = ChartFactory.createRingChart(titulo, dataset, true, true, false);
        aplicarEstiloBase(chart);

        RingPlot plot = (RingPlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setLabelFont(FUENTE_TICKS);
        plot.setLabelGenerator(new StandardPieSectionLabelGenerator("{0}: {1} ({2})"));
        plot.setSectionOutlinesVisible(false);
        plot.setSeparatorsVisible(false);
        plot.setOutlineVisible(false);

        // Colores: Si/No fijos, cualquier otra categoria (ej. estados de pedido) usa la paleta
        int idxPaleta = 0;
        for (String clave : datos.keySet()) {
            if ("Si".equals(clave)) plot.setSectionPaint(clave, ViewUtils.COLOR_EXITO);
            else if ("No".equals(clave)) plot.setSectionPaint(clave, ViewUtils.COLOR_PELIGRO);
            else plot.setSectionPaint(clave, PALETA_ESTADOS[idxPaleta++ % PALETA_ESTADOS.length]);
        }

        if (chart.getLegend() != null) chart.getLegend().setItemFont(FUENTE_LEYENDA);

        ChartPanel panel = new ChartPanel(chart);
        panel.setPreferredSize(TAMANO_CHART);
        panel.setBorder(BorderFactory.createLineBorder(ViewUtils.COLOR_SECUNDARIO));
        return panel;
    }

    /** Aplica fuentes y colores consistentes con la paleta de la app a cualquier grafico. */
    private void aplicarEstiloBase(JFreeChart chart) {
        chart.setBackgroundPaint(Color.WHITE);
        TextTitle t = chart.getTitle();
        t.setFont(FUENTE_TITULO_CHART);
        t.setPaint(ViewUtils.COLOR_TEXTO);
    }
}
