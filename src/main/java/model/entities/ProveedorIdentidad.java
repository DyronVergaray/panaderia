package panaderia.model.entities;

public class ProveedorIdentidad {

    private int    idProveedor;
    private String nombreProveedor;
    private String direccionProveedor;
    private String rucProveedor;

    public ProveedorIdentidad() {}

    public ProveedorIdentidad(int idProveedor, String nombreProveedor,
                              String direccionProveedor, String rucProveedor) {
        this.idProveedor       = idProveedor;
        this.nombreProveedor   = nombreProveedor;
        this.direccionProveedor= direccionProveedor;
        this.rucProveedor      = rucProveedor;
    }

    public int    getIdProveedor()               { return idProveedor; }
    public void   setIdProveedor(int v)          { this.idProveedor = v; }

    public String getNombreProveedor()           { return nombreProveedor; }
    public void   setNombreProveedor(String v)   { this.nombreProveedor = v; }

    public String getDireccionProveedor()        { return direccionProveedor; }
    public void   setDireccionProveedor(String v){ this.direccionProveedor = v; }

    public String getRucProveedor()              { return rucProveedor; }
    public void   setRucProveedor(String v)      { this.rucProveedor = v; }

    @Override
    public String toString() { return nombreProveedor; }
}
