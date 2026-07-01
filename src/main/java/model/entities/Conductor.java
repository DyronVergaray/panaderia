package panaderia.model.entities;

public class Conductor {

    public static final String DISP_DISPONIBLE    = "Disponible";
    public static final String DISP_OCUPADO        = "Ocupado";
    public static final String DISP_NO_DISPONIBLE  = "No disponible";

    private int    idConductor;
    private String primerNombre;
    private String primerApellido;
    private String segundoApellido;
    private String telefono;
    private String disponibilidad;

    public Conductor() {}

    public Conductor(int idConductor, String primerNombre, String primerApellido,
                     String segundoApellido, String telefono, String disponibilidad) {
        this.idConductor    = idConductor;
        this.primerNombre   = primerNombre;
        this.primerApellido = primerApellido;
        this.segundoApellido= segundoApellido;
        this.telefono       = telefono;
        this.disponibilidad = disponibilidad;
    }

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

    public boolean isDisponible() {
        return DISP_DISPONIBLE.equals(disponibilidad);
    }

    @Override
    public String toString() {
        return primerNombre + " " + primerApellido + " (" + disponibilidad + ")";
    }
}
