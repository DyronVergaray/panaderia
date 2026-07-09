package panaderia.controller;

/**
 * DashboardController.java
 * -------------------------
 * Controlador de la capa de negocio para el Dashboard de satisfaccion
 * del cliente que se muestra en el panel del administrador.
 *
 * Se divide en 3 pasos independientes para poder filtrar y hacer
 * cross-filter (clic en un grafico filtra los demas) de forma instantanea,
 * sin volver a consultar Mongo/SQL Server en cada clic:
 *
 *   1. cargarRespuestas(desde, hasta): unica operacion que toca las bases
 *      de datos. Trae las respuestas de MongoDB en el rango de fechas y
 *      las enriquece cruzando con SQL Server (Pedido_Gestion, Carrito,
 *      Carrito_Objetos, Producto) usando el "id_pedido" del formulario.
 *   2. filtrar(lista, filtro): aplica en memoria los filtros activos
 *      (barra de filtros + seleccion de cross-filter en los graficos).
 *   3. agregar(lista): convierte una lista (ya filtrada) en los datos
 *      agregados listos para graficar (promedios, distribuciones, conteos).
 */

import org.bson.Document;
import panaderia.model.dao.CarritoDAO;
import panaderia.model.dao.EncuestaMongoDAO;
import panaderia.model.dao.PedidoDAO;
import panaderia.model.entities.CarritoObjeto;
import panaderia.model.entities.PedidoGestion;

import java.sql.SQLException;
import java.util.*;

import static panaderia.model.dao.EncuestaMongoDAO.*;

public class DashboardController {

    private final EncuestaMongoDAO encuestaDAO = new EncuestaMongoDAO();
    private final PedidoDAO        pedidoDAO   = new PedidoDAO();
    private final CarritoDAO       carritoDAO  = new CarritoDAO();

    /**
     * Carga las respuestas de encuesta del rango de fechas indicado y las
     * enriquece con el estado del pedido y los productos comprados,
     * cruzando con SQL Server via el id_pedido. Es la unica operacion
     * que consulta las bases de datos.
     */
    public List<RespuestaEnriquecida> cargarRespuestas(Date desde, Date hasta) throws SQLException {
        List<Document> respuestas = encuestaDAO.listarPorRangoFecha(desde, hasta);
        List<RespuestaEnriquecida> resultado = new ArrayList<>();

        for (Document r : respuestas) {
            RespuestaEnriquecida re = new RespuestaEnriquecida();
            re.idPedidoTexto        = r.getString(CAMPO_ID_PEDIDO);
            re.calidad               = parseEntero(r.getString(CAMPO_CALIDAD));
            re.delivery               = parseEntero(r.getString(CAMPO_DELIVERY));
            re.cumplioExpectativas = normalizarSiNo(r.getString(CAMPO_EXPECTATIVAS));
            re.llegoATiempo         = normalizarSiNo(r.getString(CAMPO_LLEGO_A_TIEMPO));
            re.volveria               = normalizarSiNo(r.getString(CAMPO_VOLVERIA));
            re.recomendaria         = normalizarSiNo(r.getString(CAMPO_RECOMENDARIA));
            re.problema             = r.getString(CAMPO_PROBLEMA);
            re.resena               = r.getString(CAMPO_RESENA);
            re.fecha                 = r.getDate(CAMPO_CREATED_AT);

            // Cruce con SQL Server: estado del pedido y productos comprados
            Integer idPedido = parseEntero(re.idPedidoTexto);
            if (idPedido != null) {
                PedidoGestion pedido = pedidoDAO.buscarPorId(idPedido);
                if (pedido != null) {
                    re.estadoPedido = pedido.getEstadoPedido();
                    List<CarritoObjeto> items = carritoDAO.listarObjetosPorCarrito(pedido.getIdCarrito());
                    for (CarritoObjeto item : items) {
                        re.productos.merge(item.getNombreProducto(), item.getCantidad(), Integer::sum);
                    }
                }
            }
            resultado.add(re);
        }
        return resultado;
    }

    /** Aplica en memoria todos los filtros activos sobre la lista ya cargada. */
    public List<RespuestaEnriquecida> filtrar(List<RespuestaEnriquecida> lista, FiltroDashboard filtro) {
        List<RespuestaEnriquecida> resultado = new ArrayList<>();
        for (RespuestaEnriquecida r : lista) {
            if (filtro.calidad != null && !filtro.calidad.equals(r.calidad)) continue;
            if (filtro.delivery != null && !filtro.delivery.equals(r.delivery)) continue;
            if (filtro.estadoPedido != null && !filtro.estadoPedido.equals(r.estadoPedido)) continue;
            if (filtro.producto != null && !r.productos.containsKey(filtro.producto)) continue;
            if (filtro.cumplioExpectativas != null && !filtro.cumplioExpectativas.equals(r.cumplioExpectativas)) continue;
            if (filtro.llegoATiempo != null && !filtro.llegoATiempo.equals(r.llegoATiempo)) continue;
            if (filtro.volveria != null && !filtro.volveria.equals(r.volveria)) continue;
            if (filtro.recomendaria != null && !filtro.recomendaria.equals(r.recomendaria)) continue;
            if (filtro.tuvoProblema != null) {
                boolean tiene = r.problema != null && !r.problema.isBlank();
                if (!filtro.tuvoProblema.equals(tiene)) continue;
            }
            resultado.add(r);
        }
        return resultado;
    }

    /** Agrega una lista (ya filtrada) de respuestas en los datos listos para graficar. */
    public DashboardData agregar(List<RespuestaEnriquecida> lista) {
        DashboardData data = new DashboardData();
        data.totalRespuestas = lista.size();

        int sumaCalidad = 0, countCalidad = 0;
        int sumaDelivery = 0, countDelivery = 0;

        for (RespuestaEnriquecida r : lista) {
            if (r.calidad != null && r.calidad >= 1 && r.calidad <= 5) {
                data.distribucionCalidad.merge(r.calidad, 1, Integer::sum);
                sumaCalidad += r.calidad; countCalidad++;
            }
            if (r.delivery != null && r.delivery >= 1 && r.delivery <= 5) {
                data.distribucionDelivery.merge(r.delivery, 1, Integer::sum);
                sumaDelivery += r.delivery; countDelivery++;
            }
            sumarSiNo(r.cumplioExpectativas, data.cumplioSiNo);
            sumarSiNo(r.llegoATiempo, data.llegoATiempoSiNo);
            sumarSiNo(r.volveria, data.volveriaSiNo);
            sumarSiNo(r.recomendaria, data.recomendariaSiNo);

            if (r.problema != null && !r.problema.isBlank()) {
                data.problemasReportados.add(new String[]{
                    r.idPedidoTexto != null ? r.idPedidoTexto : "-",
                    r.problema,
                    (r.resena != null && !r.resena.isBlank()) ? r.resena : "(sin reseña)"
                });
            }

            if (r.estadoPedido != null) {
                data.pedidosPorEstado.merge(r.estadoPedido, 1, Integer::sum);
            }
            for (Map.Entry<String, Integer> prodEntry : r.productos.entrySet()) {
                data.cantidadPorProducto.merge(prodEntry.getKey(), prodEntry.getValue(), Integer::sum);
            }
        }

        data.promedioCalidad  = countCalidad  > 0 ? (double) sumaCalidad  / countCalidad  : 0.0;
        data.promedioDelivery = countDelivery > 0 ? (double) sumaDelivery / countDelivery : 0.0;
        return data;
    }

    /**
     * Cuenta los pedidos por estado directamente desde SQL Server (tabla
     * Pedido_Gestion), sin pasar por la encuesta de Mongo. A diferencia del
     * resto del dashboard, esto refleja TODOS los pedidos reales del rango
     * de fechas, hayan sido calificados o no.
     */
    public Map<String, Integer> pedidosPorEstadoSQL(Date desde, Date hasta) throws SQLException {
        List<PedidoGestion> todos = pedidoDAO.listarTodos();
        Map<String, Integer> resultado = new LinkedHashMap<>();
        for (PedidoGestion p : todos) {
            java.util.Date fecha = p.getPedidoFecha();
            if (desde != null && fecha.before(desde)) continue;
            if (hasta != null && fecha.after(hasta)) continue;
            resultado.merge(p.getEstadoPedido(), 1, Integer::sum);
        }
        return resultado;
    }

    /** Nombres de producto distintos presentes en la lista, para poblar el combo de filtro. */
    public List<String> listarProductosDisponibles(List<RespuestaEnriquecida> lista) {
        TreeSet<String> set = new TreeSet<>();
        for (RespuestaEnriquecida r : lista) set.addAll(r.productos.keySet());
        return new ArrayList<>(set);
    }

    /** Estados de pedido distintos presentes en la lista, para poblar el combo de filtro. */
    public List<String> listarEstadosDisponibles(List<RespuestaEnriquecida> lista) {
        TreeSet<String> set = new TreeSet<>();
        for (RespuestaEnriquecida r : lista) if (r.estadoPedido != null) set.add(r.estadoPedido);
        return new ArrayList<>(set);
    }

    private void sumarSiNo(String valor, Map<String, Integer> contador) {
        if (valor != null) contador.merge(valor, 1, Integer::sum);
    }

    private String normalizarSiNo(String valor) {
        if (valor == null) return null;
        String v = valor.trim();
        if (v.equalsIgnoreCase("si")) return "Si";
        if (v.equalsIgnoreCase("no")) return "No";
        return null;
    }

    private Integer parseEntero(String texto) {
        if (texto == null || texto.isBlank()) return null;
        try { return Integer.parseInt(texto.trim()); }
        catch (NumberFormatException e) { return null; }
    }

    // ── DTOs ──────────────────────────────────────────────────────────────────

    /** Una respuesta de encuesta ya cruzada con sus datos de SQL Server. */
    public static class RespuestaEnriquecida {
        public String idPedidoTexto;
        public Date    fecha;
        public Integer calidad;
        public Integer delivery;
        public String  cumplioExpectativas;
        public String  llegoATiempo;
        public String  volveria;
        public String  recomendaria;
        public String  problema;
        public String  resena;
        public String  estadoPedido; // null si el pedido no se encontro en SQL Server
        public Map<String, Integer> productos = new LinkedHashMap<>();
    }

    /** Filtros activos: barra de filtros lateral + seleccion de cross-filter en los graficos. */
    public static class FiltroDashboard {
        public Integer calidad;
        public Integer delivery;
        public String  producto;
        public String  estadoPedido;
        public String  cumplioExpectativas;
        public String  llegoATiempo;
        public String  volveria;
        public String  recomendaria;
        public Boolean tuvoProblema;

        public boolean estaVacio() {
            return calidad == null && delivery == null && producto == null && estadoPedido == null
                && cumplioExpectativas == null && llegoATiempo == null && volveria == null
                && recomendaria == null && tuvoProblema == null;
        }

        public void limpiar() {
            calidad = null; delivery = null; producto = null; estadoPedido = null;
            cumplioExpectativas = null; llegoATiempo = null; volveria = null;
            recomendaria = null; tuvoProblema = null;
        }

        /** Texto legible de los filtros activos, para mostrar como "chip" en la vista. */
        public String describir() {
            List<String> partes = new ArrayList<>();
            if (calidad != null) partes.add("Calidad = " + calidad);
            if (delivery != null) partes.add("Delivery = " + delivery);
            if (producto != null) partes.add("Producto = " + producto);
            if (estadoPedido != null) partes.add("Estado = " + estadoPedido);
            if (cumplioExpectativas != null) partes.add("Cumplio expectativas = " + cumplioExpectativas);
            if (llegoATiempo != null) partes.add("Llego a tiempo = " + llegoATiempo);
            if (volveria != null) partes.add("Volveria a comprar = " + volveria);
            if (recomendaria != null) partes.add("Recomendaria = " + recomendaria);
            if (tuvoProblema != null) partes.add("Tuvo problema = " + (tuvoProblema ? "Si" : "No"));
            return String.join("  |  ", partes);
        }
    }

    /** Contenedor de datos agregados listos para graficar. */
    public static class DashboardData {
        public int totalRespuestas;
        public double promedioCalidad;
        public double promedioDelivery;

        public Map<Integer, Integer> distribucionCalidad  = new TreeMap<>();
        public Map<Integer, Integer> distribucionDelivery = new TreeMap<>();

        public Map<String, Integer> cumplioSiNo      = new LinkedHashMap<>();
        public Map<String, Integer> llegoATiempoSiNo = new LinkedHashMap<>();
        public Map<String, Integer> volveriaSiNo     = new LinkedHashMap<>();
        public Map<String, Integer> recomendariaSiNo = new LinkedHashMap<>();

        public Map<String, Integer> cantidadPorProducto = new LinkedHashMap<>();
        public Map<String, Integer> pedidosPorEstado     = new LinkedHashMap<>();

        public List<String[]> problemasReportados = new ArrayList<>();

        public double porcentajeRecomendaria() {
            int si = recomendariaSiNo.getOrDefault("Si", 0);
            int no = recomendariaSiNo.getOrDefault("No", 0);
            int total = si + no;
            return total > 0 ? (100.0 * si / total) : 0.0;
        }
    }
}
