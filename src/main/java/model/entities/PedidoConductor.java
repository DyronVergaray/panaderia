package panaderia.model.entities;

/**
 * PedidoConductor.java
 * --------------------
 * Entidad de relacion entre un Pedido y un Conductor.
 * Mapea la tabla Pedido_Conductor de la base de datos.
 *
 * Registra que conductor fue asignado a un pedido aprobado.
 * Al asignarse, el conductor cambia su disponibilidad a "Ocupado"
 * y al marcar el pedido como entregado vuelve a "Disponible".
 */
public class PedidoConductor {

    private int numAsigCond;  // clave primaria autogenerada de la asignacion
    private int idPedido;
    private int idConductor;

    public PedidoConductor() {}

    public PedidoConductor(int numAsigCond, int idPedido, int idConductor) {
        this.numAsigCond = numAsigCond;
        this.idPedido    = idPedido;
        this.idConductor = idConductor;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int getNumAsigCond()        { return numAsigCond; }
    public void setNumAsigCond(int v)  { this.numAsigCond = v; }

    public int getIdPedido()           { return idPedido; }
    public void setIdPedido(int v)     { this.idPedido = v; }

    public int getIdConductor()        { return idConductor; }
    public void setIdConductor(int v)  { this.idConductor = v; }
}
