package panaderia.model.entities;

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

    public int        getIdProducto()              { return idProducto; }
    public void       setIdProducto(int v)         { this.idProducto = v; }

    public String     getNombreProducto()          { return nombreProducto; }
    public void       setNombreProducto(String v)  { this.nombreProducto = v; }

    public String     getDescripcion()             { return descripcion; }
    public void       setDescripcion(String v)     { this.descripcion = v; }

    public BigDecimal getPrecioUnitario()          { return precioUnitario; }
    public void       setPrecioUnitario(BigDecimal v) { this.precioUnitario = v; }

    @Override
    public String toString() { return nombreProducto; }
}
