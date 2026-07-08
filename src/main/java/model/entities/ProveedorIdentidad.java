package panaderia.model.entities;

/**
 * ProveedorIdentidad.java
 * -----------------------
 * Entidad que representa a un proveedor de materias primas.
 * Mapea la tabla Proveedor_Identidad de la base de datos.
 *
 * Los proveedores son gestionados exclusivamente por el administrador.
 * A cada proveedor se le pueden realizar solicitudes de materia prima
 * a traves de la tabla Proveedor_Solicitudes.
 */
public class ProveedorIdentidad {

    private int    idProveedor;
    private String nombreProveedor;
    private String direccionProveedor;
    private String rucProveedor;       // identificador tributario del proveedor

    public ProveedorIdentidad() {}

    public ProveedorIdentidad(int idProveedor, String nombreProveedor,
                              String direccionProveedor, String rucProveedor) {
        this.idProveedor        = idProveedor;
        this.nombreProveedor    = nombreProveedor;
        this.direccionProveedor = direccionProveedor;
        this.rucProveedor       = rucProveedor;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int    getIdProveedor()                { return idProveedor; }
    public void   setIdProveedor(int v)           { this.idProveedor = v; }

    public String getNombreProveedor()            { return nombreProveedor; }
    public void   setNombreProveedor(String v)    { this.nombreProveedor = v; }

    public String getDireccionProveedor()         { return direccionProveedor; }
    public void   setDireccionProveedor(String v) { this.direccionProveedor = v; }

    public String getRucProveedor()               { return rucProveedor; }
    public void   setRucProveedor(String v)       { this.rucProveedor = v; }

    /** Muestra el nombre del proveedor al usarlo en JComboBox. */
    @Override
    public String toString() { return nombreProveedor; }
}
