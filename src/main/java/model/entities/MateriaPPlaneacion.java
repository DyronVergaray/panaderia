package panaderia.model.entities;

/**
 * MateriaPPlaneacion.java
 * -----------------------
 * Entidad que representa la planeacion de materias primas para un pedido.
 * Mapea la tabla Materia_P_Planeacion de la base de datos.
 *
 * Antes de aprobar un pedido, el administrador registra que materias
 * primas y en que cantidades se van a necesitar para prepararlo.
 * Esta planeacion es obligatoria: no se puede aprobar un pedido sin ella.
 *
 * Al momento de aprobar el pedido, el sistema verifica que haya
 * stock suficiente para todas las materias planificadas. Si alguna
 * falta, el pedido permanece en "Por aprobar" y se notifica al admin.
 * Si todo esta bien, el stock se descuenta automaticamente.
 *
 * La medicion usada debe ser compatible con la medicion base de la
 * materia prima (mismo grupo: peso o volumen).
 *
 * Los campos nombreMateria, nombreMedicion y estadoPedido son auxiliares
 * cargados mediante JOINs para mostrarlos en las vistas.
 */
public class MateriaPPlaneacion {

    private int idPlaneacion;
    private int idPedido;
    private int idMateriaP;
    private int idMedicion;
    private int cantidadMateria;

    // Campos auxiliares cargados con JOINs (no estan en la tabla)
    private String nombreMateria;
    private String nombreMedicion;
    private String estadoPedido;   // estado del pedido asociado, para vistas de consulta

    public MateriaPPlaneacion() {}

    public MateriaPPlaneacion(int idPlaneacion, int idPedido, int idMateriaP,
                              int idMedicion, int cantidadMateria) {
        this.idPlaneacion    = idPlaneacion;
        this.idPedido        = idPedido;
        this.idMateriaP      = idMateriaP;
        this.idMedicion      = idMedicion;
        this.cantidadMateria = cantidadMateria;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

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

    // Campos auxiliares obtenidos por JOIN con Materia_P, Medicion y Pedido_Gestion
    public String getNombreMateria()            { return nombreMateria; }
    public void   setNombreMateria(String v)    { this.nombreMateria = v; }

    public String getNombreMedicion()           { return nombreMedicion; }
    public void   setNombreMedicion(String v)   { this.nombreMedicion = v; }

    public String getEstadoPedido()             { return estadoPedido; }
    public void   setEstadoPedido(String v)     { this.estadoPedido = v; }
}
