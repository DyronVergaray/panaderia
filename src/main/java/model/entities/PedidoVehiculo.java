package panaderia.model.entities;

public class PedidoVehiculo {

    private int numAsigVehi;
    private int idPedido;
    private int idVehiculo;

    public PedidoVehiculo() {}

    public PedidoVehiculo(int numAsigVehi, int idPedido, int idVehiculo) {
        this.numAsigVehi = numAsigVehi;
        this.idPedido    = idPedido;
        this.idVehiculo  = idVehiculo;
    }

    public int getNumAsigVehi()          { return numAsigVehi; }
    public void setNumAsigVehi(int v)    { this.numAsigVehi = v; }

    public int getIdPedido()             { return idPedido; }
    public void setIdPedido(int v)       { this.idPedido = v; }

    public int getIdVehiculo()           { return idVehiculo; }
    public void setIdVehiculo(int v)     { this.idVehiculo = v; }
}
