package panaderia.controller;

import panaderia.model.dao.CarritoDAO;
import panaderia.model.dao.PedidoDAO;
import panaderia.model.dao.ProductoDAO;
import panaderia.model.entities.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class CarritoController {

    private final CarritoDAO   carritoDAO  = new CarritoDAO();
    private final ProductoDAO  productoDAO = new ProductoDAO();
    private final PedidoDAO    pedidoDAO   = new PedidoDAO();

    public Carrito obtenerCarritoActivo(int idCliente) throws SQLException {
        return carritoDAO.obtenerActivoPorCliente(idCliente);
    }

    public List<CarritoObjeto> listarItems(int idCarrito) throws SQLException {
        return carritoDAO.listarObjetosPorCarrito(idCarrito);
    }

    public List<Producto> listarProductos() throws SQLException {
        return productoDAO.listarTodos();
    }

    /**
     * Agrega un producto al carrito activo del cliente.
     * Si el producto ya está en el carrito, suma la cantidad.
     */
    public String agregarProducto(int idCarrito, int idProducto, int cantidad) throws SQLException {
        if (cantidad <= 0) return "La cantidad debe ser mayor a cero.";

        Producto p = productoDAO.buscarPorId(idProducto);
        if (p == null) return "Producto no encontrado.";

        BigDecimal precioLinea = p.getPrecioUnitario().multiply(BigDecimal.valueOf(cantidad));

        CarritoObjeto obj = new CarritoObjeto();
        obj.setIdCarrito(idCarrito);
        obj.setIdProducto(idProducto);
        obj.setCantidad(cantidad);
        obj.setPrecio(precioLinea);
        obj.setPrecioUnitario(p.getPrecioUnitario());

        carritoDAO.agregarObjeto(obj);
        return null;
    }

    public String eliminarItem(int idObjetoCarrito, int idCarrito) throws SQLException {
        carritoDAO.eliminarObjeto(idObjetoCarrito, idCarrito);
        return null;
    }

    public void vaciarCarrito(int idCarrito) throws SQLException {
        carritoDAO.vaciarCarrito(idCarrito);
    }

    /**
     * Confirma la compra:
     * 1. Cierra el carrito actual.
     * 2. Crea un pedido en estado "Por aprobar".
     * 3. Crea un nuevo carrito activo para el cliente.
     *
     * @return id del pedido creado, o -1 si el carrito está vacío.
     */
    public int confirmarPedido(int idCliente, int idCarrito) throws SQLException {
        List<CarritoObjeto> items = carritoDAO.listarObjetosPorCarrito(idCarrito);
        if (items.isEmpty()) return -1;

        // Cerrar carrito
        carritoDAO.cerrar(idCarrito);

        // Crear pedido con fecha de hoy; el admin llenará fecha_asignada, hora, tiempo
        PedidoGestion pedido = new PedidoGestion();
        pedido.setIdCarrito(idCarrito);
        pedido.setPedidoFecha(Date.valueOf(LocalDate.now()));
        pedido.setFechaAsignada(Date.valueOf(LocalDate.now())); // placeholder
        pedido.setHoraAsignada(java.sql.Time.valueOf("00:00:00")); // placeholder
        pedido.setTiempoEstimado(0);
        pedido.setEstadoPedido(PedidoGestion.ESTADO_POR_APROBAR);

        int idPedido = pedidoDAO.crear(pedido);

        // Crear nuevo carrito para el cliente
        carritoDAO.crear(idCliente);

        return idPedido;
    }
}
