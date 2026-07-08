package panaderia.model.entities;

/**
 * ProveedorSolicitud.java
 * -----------------------
 * Entidad que representa una solicitud de materia prima a un proveedor.
 * Mapea la tabla Proveedor_Solicitudes de la base de datos.
 *
 * El administrador crea solicitudes para reponer el inventario de materias primas.
 * Cada solicitud tiene un estado que el admin puede actualizar:
 *   - "Pendiente"  : recien creada, esperando respuesta del proveedor.
 *   - "Retrasado"  : el proveedor no llego a tiempo; requiere nueva fecha estimada.
 *   - "Recibido"   : la materia prima llego; el sistema suma la cantidad al stock
 *                    automaticamente al marcar este estado.
 *
 * La medicion usada debe ser compatible con la medicion base de la materia
 * prima solicitada (mismo grupo: peso o volumen).
 *
 * Los campos nombreMateria, nombreProveedor y nombreMedicion son auxiliares
 * cargados con JOINs para mostrarlos en la vista.
 */

import java.math.BigDecimal;
import java.sql.Date;

public class ProveedorSolicitud {

    private int        idSolicitud;
    private int        idMateriaP;
    private int        idProveedor;
    private int        idMedicion;
    private String     cantidadProductoSoli;  // cantidad pedida como texto (ej: "50")
    private BigDecimal precioSolicitud;
    private Date       fechaSolicitado;
    private Date       fechaEstimadaEntrega;
    private String     estadoSolicitud;       // Pendiente / Retrasado / Recibido

    // Campos auxiliares cargados con JOINs (no estan en la tabla)
    private String nombreMateria;
    private String nombreProveedor;
    private String nombreMedicion;

    public ProveedorSolicitud() {}

    public ProveedorSolicitud(int idSolicitud, int idMateriaP, int idProveedor,
                              int idMedicion, String cantidadProductoSoli,
                              BigDecimal precioSolicitud, Date fechaSolicitado,
                              Date fechaEstimadaEntrega, String estadoSolicitud) {
        this.idSolicitud          = idSolicitud;
        this.idMateriaP           = idMateriaP;
        this.idProveedor          = idProveedor;
        this.idMedicion           = idMedicion;
        this.cantidadProductoSoli = cantidadProductoSoli;
        this.precioSolicitud      = precioSolicitud;
        this.fechaSolicitado      = fechaSolicitado;
        this.fechaEstimadaEntrega = fechaEstimadaEntrega;
        this.estadoSolicitud      = estadoSolicitud;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int        getIdSolicitud()                   { return idSolicitud; }
    public void       setIdSolicitud(int v)              { this.idSolicitud = v; }

    public int        getIdMateriaP()                    { return idMateriaP; }
    public void       setIdMateriaP(int v)               { this.idMateriaP = v; }

    public int        getIdProveedor()                   { return idProveedor; }
    public void       setIdProveedor(int v)              { this.idProveedor = v; }

    public int        getIdMedicion()                    { return idMedicion; }
    public void       setIdMedicion(int v)               { this.idMedicion = v; }

    public String     getCantidadProductoSoli()          { return cantidadProductoSoli; }
    public void       setCantidadProductoSoli(String v)  { this.cantidadProductoSoli = v; }

    public BigDecimal getPrecioSolicitud()               { return precioSolicitud; }
    public void       setPrecioSolicitud(BigDecimal v)   { this.precioSolicitud = v; }

    public Date       getFechaSolicitado()               { return fechaSolicitado; }
    public void       setFechaSolicitado(Date v)         { this.fechaSolicitado = v; }

    public Date       getFechaEstimadaEntrega()          { return fechaEstimadaEntrega; }
    public void       setFechaEstimadaEntrega(Date v)    { this.fechaEstimadaEntrega = v; }

    public String     getEstadoSolicitud()               { return estadoSolicitud; }
    public void       setEstadoSolicitud(String v)       { this.estadoSolicitud = v; }

    // Campos auxiliares obtenidos por JOIN con Materia_P, Proveedor_Identidad y Medicion
    public String     getNombreMateria()                 { return nombreMateria; }
    public void       setNombreMateria(String v)         { this.nombreMateria = v; }

    public String     getNombreProveedor()               { return nombreProveedor; }
    public void       setNombreProveedor(String v)       { this.nombreProveedor = v; }

    public String     getNombreMedicion()                { return nombreMedicion; }
    public void       setNombreMedicion(String v)        { this.nombreMedicion = v; }
}
