package panaderia.model.entities;

public class MateriaPPlaneacion {

    private int idPlaneacion;
    private int idPedido;
    private int idMateriaP;
    private int idMedicion;
    private int cantidadMateria;

    // Campos extra para vistas
    private String nombreMateria;
    private String nombreMedicion;
    private String estadoPedido;

    public MateriaPPlaneacion() {}

    public MateriaPPlaneacion(int idPlaneacion, int idPedido, int idMateriaP,
                              int idMedicion, int cantidadMateria) {
        this.idPlaneacion   = idPlaneacion;
        this.idPedido       = idPedido;
        this.idMateriaP     = idMateriaP;
        this.idMedicion     = idMedicion;
        this.cantidadMateria= cantidadMateria;
    }

    public int    getIdPlaneacion()             { return idPlaneacion; }
    public void   setIdPlaneacion(int v)        { this.idPlaneacion = v; }

    public int    getIdPedido()                 { return idPedido; }
    public void   setIdPedido(int v)            { this.idPedido = v; }

    public int    getIdMateriaP()               { return idMateriaP; }
    public void   setIdMateriaP(int v)          { this.idMateriaP = v; }

    public int    getIdMedicion()               { return idMedicion; }
    public void   setIdMedicion(int v)          { this.idMedicion = v; }

    public int    getCantidadMateria()          { return cantidadMateria; }
    public void   setCantidadMateria(int v)     { this.cantidadMateria = v; }

    public String getNombreMateria()            { return nombreMateria; }
    public void   setNombreMateria(String v)    { this.nombreMateria = v; }

    public String getNombreMedicion()           { return nombreMedicion; }
    public void   setNombreMedicion(String v)   { this.nombreMedicion = v; }

    public String getEstadoPedido()             { return estadoPedido; }
    public void   setEstadoPedido(String v)     { this.estadoPedido = v; }
}
