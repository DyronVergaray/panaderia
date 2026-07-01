package panaderia.model.entities;

import java.math.BigDecimal;

public class CarritoObjeto {

    private int        idObjetoCarrito;
    private int        idProducto;
    private int        idCarrito;
    private int        cantidad;
    private BigDecimal precio;

    // Campos extra para mostrar en vista (join con Producto)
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

    public int        getIdObjetoCarrito()             { return idObjetoCarrito; }
    public void       setIdObjetoCarrito(int v)        { this.idObjetoCarrito = v; }

    public int        getIdProducto()                  { return idProducto; }
    public void       setIdProducto(int v)             { this.idProducto = v; }

    public int        getIdCarrito()                   { return idCarrito; }
    public void       setIdCarrito(int v)              { this.idCarrito = v; }

    public int        getCantidad()                    { return cantidad; }
    public void       setCantidad(int v)               { this.cantidad = v; }

    public BigDecimal getPrecio()                      { return precio; }
    public void       setPrecio(BigDecimal v)          { this.precio = v; }

    public String     getNombreProducto()              { return nombreProducto; }
    public void       setNombreProducto(String v)      { this.nombreProducto = v; }

    public BigDecimal getPrecioUnitario()              { return precioUnitario; }
    public void       setPrecioUnitario(BigDecimal v)  { this.precioUnitario = v; }
}
