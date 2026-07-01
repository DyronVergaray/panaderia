package panaderia.model.entities;

public class PedidoConductor {

    private int numAsigCond;
    private int idPedido;
    private int idConductor;

    public PedidoConductor() {}

    public PedidoConductor(int numAsigCond, int idPedido, int idConductor) {
        this.numAsigCond = numAsigCond;
        this.idPedido    = idPedido;
        this.idConductor = idConductor;
    }

    public int getNumAsigCond()           { return numAsigCond; }
    public void setNumAsigCond(int v)     { this.numAsigCond = v; }

    public int getIdPedido()              { return idPedido; }
    public void setIdPedido(int v)        { this.idPedido = v; }

    public int getIdConductor()           { return idConductor; }
    public void setIdConductor(int v)     { this.idConductor = v; }
}
