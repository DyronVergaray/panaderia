package panaderia.model.entities;

/**
 * PedidoVehiculo.java
 * -------------------
 * Entidad de relacion entre un Pedido y un Vehiculo.
 * Mapea la tabla Pedido_Vehiculo de la base de datos.
 *
 * Registra que vehiculo fue asignado a un pedido aprobado.
 * Al asignarse, el vehiculo cambia su estado a "En ruta"
 * y al marcar el pedido como entregado vuelve a "Disponible".
 */
public class PedidoVehiculo {

    private int numAsigVehi;  // clave primaria autogenerada de la asignacion
    private int idPedido;
    private int idVehiculo;

    public PedidoVehiculo() {}

    public PedidoVehiculo(int numAsigVehi, int idPedido, int idVehiculo) {
        this.numAsigVehi = numAsigVehi;
        this.idPedido    = idPedido;
        this.idVehiculo  = idVehiculo;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int getNumAsigVehi()        { return numAsigVehi; }
    public void setNumAsigVehi(int v)  { this.numAsigVehi = v; }

    public int getIdPedido()           { return idPedido; }
    public void setIdPedido(int v)     { this.idPedido = v; }

    public int getIdVehiculo()         { return idVehiculo; }
    public void setIdVehiculo(int v)   { this.idVehiculo = v; }
}
