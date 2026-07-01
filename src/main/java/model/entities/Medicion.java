package panaderia.model.entities;

public class Medicion {

    // IDs fijos según el INSERT de referencia
    public static final int ID_KILOGRAMOS  = 1;
    public static final int ID_GRAMOS      = 2;
    public static final int ID_LITROS      = 3;
    public static final int ID_MILILITROS  = 4;

    private int    idMedicion;
    private String nombreMedicion;

    public Medicion() {}

    public Medicion(int idMedicion, String nombreMedicion) {
        this.idMedicion     = idMedicion;
        this.nombreMedicion = nombreMedicion;
    }

    public int    getIdMedicion()             { return idMedicion; }
    public void   setIdMedicion(int v)        { this.idMedicion = v; }

    public String getNombreMedicion()         { return nombreMedicion; }
    public void   setNombreMedicion(String v) { this.nombreMedicion = v; }

    /** Devuelve true si la medición pertenece al grupo "peso" (kg / g). */
    public boolean esPeso() {
        return idMedicion == ID_KILOGRAMOS || idMedicion == ID_GRAMOS;
    }

    /** Devuelve true si la medición pertenece al grupo "volumen" (L / mL). */
    public boolean esVolumen() {
        return idMedicion == ID_LITROS || idMedicion == ID_MILILITROS;
    }

    @Override
    public String toString() { return nombreMedicion; }
}
