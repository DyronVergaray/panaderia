package panaderia.model.entities;

/**
 * Medicion.java
 * -------------
 * Entidad que representa una unidad de medida para las materias primas.
 * Mapea la tabla Medicion de la base de datos.
 *
 * El sistema solo acepta exactamente 4 mediciones (insertadas al crear la BD):
 *   1 - Kilogramos  (grupo: peso)
 *   2 - Gramos      (grupo: peso)
 *   3 - Litros      (grupo: volumen)
 *   4 - Mililitros  (grupo: volumen)
 *
 * Regla de compatibilidad:
 *   Una materia prima definida en kg o g SOLO puede usarse con kg o g
 *   en solicitudes de proveedor y en planeacion de pedidos.
 *   Lo mismo aplica para litros y mililitros. El sistema valida esto
 *   automaticamente en el AdminController antes de guardar.
 */
public class Medicion {

    // IDs fijos que corresponden a los registros insertados en la BD
    public static final int ID_KILOGRAMOS = 1;
    public static final int ID_GRAMOS     = 2;
    public static final int ID_LITROS     = 3;
    public static final int ID_MILILITROS = 4;

    private int    idMedicion;
    private String nombreMedicion;

    public Medicion() {}

    public Medicion(int idMedicion, String nombreMedicion) {
        this.idMedicion     = idMedicion;
        this.nombreMedicion = nombreMedicion;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int    getIdMedicion()             { return idMedicion; }
    public void   setIdMedicion(int v)        { this.idMedicion = v; }

    public String getNombreMedicion()         { return nombreMedicion; }
    public void   setNombreMedicion(String v) { this.nombreMedicion = v; }

    /**
     * Indica si esta medicion pertenece al grupo de peso (kg o g).
     * Se usa para validar compatibilidad con otras mediciones del mismo grupo.
     */
    public boolean esPeso() {
        return idMedicion == ID_KILOGRAMOS || idMedicion == ID_GRAMOS;
    }

    /**
     * Indica si esta medicion pertenece al grupo de volumen (L o mL).
     * Se usa para validar compatibilidad con otras mediciones del mismo grupo.
     */
    public boolean esVolumen() {
        return idMedicion == ID_LITROS || idMedicion == ID_MILILITROS;
    }

    /** Muestra el nombre al usarlo en JComboBox. */
    @Override
    public String toString() { return nombreMedicion; }
}
