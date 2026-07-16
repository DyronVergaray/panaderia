package panaderia.controller;

/**
 * CarritoController.java
 * ----------------------
 * Controlador de la capa de negocio para el carrito de compras del cliente.
 * Se encarga de:
 *   - Obtener el carrito activo del cliente (y crearlo automaticamente si
 *     por alguna razon no existe, por ejemplo clientes insertados
 *     directamente por SQL sin pasar por el registro de la aplicacion).
 *   - Listar los items del carrito y los productos del catalogo.
 *   - Agregar productos al carrito con validaciones (cantidad > 0, producto existe).
 *   - Eliminar items del carrito.
 *   - Confirmar el pedido: cierra el carrito, crea el pedido en "Por aprobar"
 *     y abre un nuevo carrito activo para el cliente.
 */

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

    private final CarritoDAO  carritoDAO  = new CarritoDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();
    private final PedidoDAO   pedidoDAO   = new PedidoDAO();

    /**
     * Obtiene el carrito en estado "activo" del cliente.
     * Si el cliente no tiene ninguno (por ejemplo porque fue insertado
     * directamente en SQL Server sin pasar por registrarCliente()), se le
     * crea uno automaticamente en este momento, de forma transparente.
     * @return Carrito activo (nunca null)
     */
    public Carrito obtenerCarritoActivo(int idCliente) throws SQLException {
        Carrito carrito = carritoDAO.obtenerActivoPorCliente(idCliente);
        if (carrito == null) {
            // Auto-reparacion: el cliente no tenia carrito activo, se crea uno ahora
            int idNuevoCarrito = carritoDAO.crear(idCliente);
            carrito = carritoDAO.obtenerPorId(idNuevoCarrito);
        }
        return carrito;
    }

    /**
     * Lista los items del carrito con nombre y precio unitario del producto.
     */
    public List<CarritoObjeto> listarItems(int idCarrito) throws SQLException {
        return carritoDAO.listarObjetosPorCarrito(idCarrito);
    }

    /**
     * Lista todos los productos del catalogo para mostrar al cliente.
     */
    public List<Producto> listarProductos() throws SQLException {
        return productoDAO.listarTodos();
    }

    /**
     * Agrega un producto al carrito activo del cliente.
     * Si el producto ya esta en el carrito, acumula la cantidad.
     * Validaciones: cantidad mayor a cero y producto existente.
     *
     * @return null si el item fue agregado correctamente, o mensaje de error
     */
    public String agregarProducto(int idCarrito, int idProducto, int cantidad) throws SQLException {
        if (cantidad <= 0) return "La cantidad debe ser mayor a cero.";

        // Verificar que el producto exista y obtener su precio unitario
        Producto p = productoDAO.buscarPorId(idProducto);
        if (p == null) return "Producto no encontrado.";

        // Calcular el precio total de la linea (unitario x cantidad)
        BigDecimal precioLinea = p.getPrecioUnitario().multiply(BigDecimal.valueOf(cantidad));

        CarritoObjeto obj = new CarritoObjeto();
        obj.setIdCarrito(idCarrito);
        obj.setIdProducto(idProducto);
        obj.setCantidad(cantidad);
        obj.setPrecio(precioLinea);
        obj.setPrecioUnitario(p.getPrecioUnitario()); // necesario para acumular si ya existe

        carritoDAO.agregarObjeto(obj);
        return null; // null indica exito
    }

    /**
     * Elimina un item del carrito y recalcula el total automaticamente.
     * @return null siempre (la eliminacion no falla silenciosamente)
     */
    public String eliminarItem(int idObjetoCarrito, int idCarrito) throws SQLException {
        carritoDAO.eliminarObjeto(idObjetoCarrito, idCarrito);
        return null;
    }

    /**
     * Vacia todos los items del carrito y establece el total en 0.
     */
    public void vaciarCarrito(int idCarrito) throws SQLException {
        carritoDAO.vaciarCarrito(idCarrito);
    }

    /**
     * Confirma la compra del cliente siguiendo estos pasos:
     *   1. Verifica que el carrito no este vacio.
     *   2. Cierra el carrito actual (estado -> "cerrado").
     *   3. Crea el pedido en estado "Por aprobar" con la fecha actual.
     *      (El admin completara fecha de entrega, hora y tiempo al aprobarlo.)
     *   4. Crea un nuevo carrito "activo" para el cliente.
     *
     * @return ID del pedido creado, o -1 si el carrito estaba vacio
     */
    public int confirmarPedido(int idCliente, int idCarrito) throws SQLException {
        // Verificar que haya al menos un item antes de continuar
        List<CarritoObjeto> items = carritoDAO.listarObjetosPorCarrito(idCarrito);
        if (items.isEmpty()) return -1;

        // Paso 1: cerrar el carrito actual
        carritoDAO.cerrar(idCarrito);

        // Paso 2: crear el pedido con fecha de hoy y valores placeholder
        // que el admin reemplazara al aprobar
        PedidoGestion pedido = new PedidoGestion();
        pedido.setIdCarrito(idCarrito);
        pedido.setPedidoFecha(Date.valueOf(LocalDate.now()));
        pedido.setFechaAsignada(Date.valueOf(LocalDate.now())); // placeholder temporal
        pedido.setHoraAsignada(java.sql.Time.valueOf("00:00:00")); // placeholder temporal
        pedido.setTiempoEstimado(0);
        pedido.setEstadoPedido(PedidoGestion.ESTADO_POR_APROBAR);

        int idPedido = pedidoDAO.crear(pedido);

        // Paso 3: crear un nuevo carrito activo para el siguiente pedido
        carritoDAO.crear(idCliente);

        return idPedido;
    }
}
