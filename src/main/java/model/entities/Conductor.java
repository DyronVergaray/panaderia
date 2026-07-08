package panaderia.model.entities;

/**
 * Conductor.java
 * --------------
 * Entidad que representa a un conductor de reparto de la panaderia.
 * Mapea la tabla Conductor de la base de datos.
 *
 * Estados de disponibilidad:
 *   - "Disponible"    : puede ser asignado a un pedido aprobado.
 *   - "Ocupado"       : esta actualmente realizando una entrega.
 *                       Solo el sistema lo libera al marcar el pedido como entregado.
 *                       El admin NO puede cambiarlo manualmente cuando esta ocupado.
 *   - "No disponible" : el admin lo marco como inactivo temporalmente
 *                       (por enfermedad u otra razon). No puede asignarse a entregas.
 */
public class Conductor {

    // Constantes de disponibilidad para evitar errores por cadenas sueltas
    public static final String DISP_DISPONIBLE   = "Disponible";
    public static final String DISP_OCUPADO      = "Ocupado";
    public static final String DISP_NO_DISPONIBLE= "No disponible";

    private int    idConductor;
    private String primerNombre;
    private String primerApellido;
    private String segundoApellido;
    private String telefono;
    private String disponibilidad;

    public Conductor() {}

    public Conductor(int idConductor, String primerNombre, String primerApellido,
                     String segundoApellido, String telefono, String disponibilidad) {
        this.idConductor     = idConductor;
        this.primerNombre    = primerNombre;
        this.primerApellido  = primerApellido;
        this.segundoApellido = segundoApellido;
        this.telefono        = telefono;
        this.disponibilidad  = disponibilidad;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int    getIdConductor()             { return idConductor; }
    public void   setIdConductor(int v)        { this.idConductor = v; }

    public String getPrimerNombre()            { return primerNombre; }
    public void   setPrimerNombre(String v)    { this.primerNombre = v; }

    public String getPrimerApellido()          { return primerApellido; }
    public void   setPrimerApellido(String v)  { this.primerApellido = v; }

    public String getSegundoApellido()         { return segundoApellido; }
    public void   setSegundoApellido(String v) { this.segundoApellido = v; }

    public String getTelefono()                { return telefono; }
    public void   setTelefono(String v)        { this.telefono = v; }

    public String getDisponibilidad()          { return disponibilidad; }
    public void   setDisponibilidad(String v)  { this.disponibilidad = v; }

    /**
     * Indica si el conductor puede ser asignado a una entrega.
     * @return true solo si la disponibilidad es "Disponible"
     */
    public boolean isDisponible() {
        return DISP_DISPONIBLE.equals(disponibilidad);
    }

    /** Muestra nombre y disponibilidad al usarlo en JComboBox. */
    @Override
    public String toString() {
        return primerNombre + " " + primerApellido + " (" + disponibilidad + ")";
    }
}
