package panaderia.model.entities;

/**
 * Producto.java
 * -------------
 * Entidad que representa un producto del catalogo de la panaderia.
 * Mapea la tabla Producto de la base de datos.
 *
 * Los productos no tienen stock porque se fabrican bajo pedido:
 * el proceso de produccion inicia cuando el administrador aprueba el pedido.
 * El administrador gestiona el catalogo (crear, editar, eliminar productos).
 * Los clientes solo pueden visualizarlos y agregarlos al carrito.
 */

import java.math.BigDecimal;

public class Producto {

    private int        idProducto;
    private String     nombreProducto;
    private String     descripcion;
    private BigDecimal precioUnitario;

    public Producto() {}

    public Producto(int idProducto, String nombreProducto,
                    String descripcion, BigDecimal precioUnitario) {
        this.idProducto     = idProducto;
        this.nombreProducto = nombreProducto;
        this.descripcion    = descripcion;
        this.precioUnitario = precioUnitario;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int        getIdProducto()                 { return idProducto; }
    public void       setIdProducto(int v)            { this.idProducto = v; }

    public String     getNombreProducto()             { return nombreProducto; }
    public void       setNombreProducto(String v)     { this.nombreProducto = v; }

    public String     getDescripcion()                { return descripcion; }
    public void       setDescripcion(String v)        { this.descripcion = v; }

    public BigDecimal getPrecioUnitario()             { return precioUnitario; }
    public void       setPrecioUnitario(BigDecimal v) { this.precioUnitario = v; }

    /** Muestra el nombre del producto al usarlo en JList o JComboBox. */
    @Override
    public String toString() { return nombreProducto; }
}
