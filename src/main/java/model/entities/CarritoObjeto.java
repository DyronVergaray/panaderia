package panaderia.model.entities;

/**
 * CarritoObjeto.java
 * ------------------
 * Entidad que representa un item dentro del carrito de compras.
 * Mapea la tabla Carrito_Objetos de la base de datos.
 *
 * Cada objeto vincula un Producto con un Carrito, almacenando la
 * cantidad seleccionada y el precio total de esa linea
 * (precio_unitario x cantidad).
 *
 * Si el cliente agrega el mismo producto dos veces, el CarritoDAO
 * acumula la cantidad en el mismo registro en lugar de crear uno nuevo.
 *
 * Los campos nombreProducto y precioUnitario no existen en la tabla;
 * se obtienen mediante JOIN con Producto al consultar el carrito.
 */

import java.math.BigDecimal;

public class CarritoObjeto {

    private int        idObjetoCarrito;
    private int        idProducto;
    private int        idCarrito;
    private int        cantidad;
    private BigDecimal precio;           // precio total de la linea (unitario x cantidad)

    // Campos auxiliares cargados con JOIN (no estan en la tabla Carrito_Objetos)
    private String     nombreProducto;
    private BigDecimal precioUnitario;

    public CarritoObjeto() {}

    public CarritoObjeto(int idObjetoCarrito, int idProducto, int idCarrito,
                         int cantidad, BigDecimal precio) {
        this.idObjetoCarrito = idObjetoCarrito;
        this.idProducto      = idProducto;
        this.idCarrito       = idCarrito;
        this.cantidad        = cantidad;
        this.precio          = precio;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int        getIdObjetoCarrito()            { return idObjetoCarrito; }
    public void       setIdObjetoCarrito(int v)       { this.idObjetoCarrito = v; }

    public int        getIdProducto()                 { return idProducto; }
    public void       setIdProducto(int v)            { this.idProducto = v; }

    public int        getIdCarrito()                  { return idCarrito; }
    public void       setIdCarrito(int v)             { this.idCarrito = v; }

    public int        getCantidad()                   { return cantidad; }
    public void       setCantidad(int v)              { this.cantidad = v; }

    public BigDecimal getPrecio()                     { return precio; }
    public void       setPrecio(BigDecimal v)         { this.precio = v; }

    // Campos auxiliares obtenidos por JOIN con la tabla Producto
    public String     getNombreProducto()             { return nombreProducto; }
    public void       setNombreProducto(String v)     { this.nombreProducto = v; }

    public BigDecimal getPrecioUnitario()             { return precioUnitario; }
    public void       setPrecioUnitario(BigDecimal v) { this.precioUnitario = v; }
}
