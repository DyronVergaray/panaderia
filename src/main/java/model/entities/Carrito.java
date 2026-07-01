package panaderia.model.entities;

import java.math.BigDecimal;

public class Carrito {

    private int        idCarrito;
    private int        idCliente;
    private String     estado;        // "activo", "cerrado"
    private BigDecimal precioTotal;

    public Carrito() {}

    public Carrito(int idCarrito, int idCliente, String estado, BigDecimal precioTotal) {
        this.idCarrito   = idCarrito;
        this.idCliente   = idCliente;
        this.estado      = estado;
        this.precioTotal = precioTotal;
    }

    public int        getIdCarrito()           { return idCarrito; }
    public void       setIdCarrito(int v)      { this.idCarrito = v; }

    public int        getIdCliente()           { return idCliente; }
    public void       setIdCliente(int v)      { this.idCliente = v; }

    public String     getEstado()              { return estado; }
    public void       setEstado(String v)      { this.estado = v; }

    public BigDecimal getPrecioTotal()         { return precioTotal; }
    public void       setPrecioTotal(BigDecimal v) { this.precioTotal = v; }
}
