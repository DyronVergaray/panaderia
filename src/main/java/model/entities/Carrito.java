package panaderia.model.entities;

/**
 * Carrito.java
 * ------------
 * Entidad que representa el carrito de compras de un cliente.
 * Mapea la tabla Carrito de la base de datos.
 *
 * Ciclo de vida del carrito:
 *   1. Se crea en estado "activo" cuando el cliente se registra.
 *   2. El cliente agrega productos al carrito activo.
 *   3. Al confirmar el pedido, el carrito pasa a "cerrado" y queda
 *      vinculado al registro en Pedido_Gestion.
 *   4. El sistema crea automaticamente un nuevo carrito "activo"
 *      para que el cliente pueda hacer otro pedido.
 */

import java.math.BigDecimal;

public class Carrito {

    private int        idCarrito;
    private int        idCliente;
    private String     estado;       // "activo" o "cerrado"
    private BigDecimal precioTotal;  // suma de todos los items; se recalcula automaticamente

    public Carrito() {}

    public Carrito(int idCarrito, int idCliente, String estado, BigDecimal precioTotal) {
        this.idCarrito   = idCarrito;
        this.idCliente   = idCliente;
        this.estado      = estado;
        this.precioTotal = precioTotal;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int        getIdCarrito()               { return idCarrito; }
    public void       setIdCarrito(int v)          { this.idCarrito = v; }

    public int        getIdCliente()               { return idCliente; }
    public void       setIdCliente(int v)          { this.idCliente = v; }

    public String     getEstado()                  { return estado; }
    public void       setEstado(String v)          { this.estado = v; }

    public BigDecimal getPrecioTotal()             { return precioTotal; }
    public void       setPrecioTotal(BigDecimal v) { this.precioTotal = v; }
}
