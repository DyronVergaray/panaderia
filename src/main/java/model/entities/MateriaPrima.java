package panaderia.model.entities;

/**
 * MateriaPrima.java
 * -----------------
 * Entidad que representa una materia prima del inventario de la panaderia.
 * Mapea la tabla Materia_P de la base de datos.
 *
 * Cada materia prima tiene una medicion base (ej: Harina -> Kilogramos)
 * que determina el grupo al que pertenece (peso o volumen).
 * Esta medicion base es la que restringe con cuales otras unidades
 * puede combinarse en solicitudes y planeaciones.
 *
 * El stock es un valor numerico DECIMAL que:
 *   - Aumenta cuando llega una solicitud de proveedor marcada como "Recibido".
 *   - Disminuye cuando se aprueba un pedido (descuento automatico segun planeacion).
 *   - Puede ajustarse manualmente por el admin con el boton "Ajuste de stock".
 *
 * El campo nombreMedicion no esta en la tabla; se carga con JOIN a Medicion.
 */

import java.math.BigDecimal;

public class MateriaPrima {

    private int        idMateriaP;
    private int        idMedicion;       // FK hacia la tabla Medicion
    private String     nombreMateria;
    private BigDecimal stock;            // cantidad actual en inventario

    // Campo auxiliar cargado con JOIN (no esta en la tabla Materia_P)
    private String nombreMedicion;

    public MateriaPrima() {}

    public MateriaPrima(int idMateriaP, int idMedicion,
                        String nombreMateria, BigDecimal stock) {
        this.idMateriaP    = idMateriaP;
        this.idMedicion    = idMedicion;
        this.nombreMateria = nombreMateria;
        this.stock         = stock;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int        getIdMateriaP()             { return idMateriaP; }
    public void       setIdMateriaP(int v)        { this.idMateriaP = v; }

    public int        getIdMedicion()             { return idMedicion; }
    public void       setIdMedicion(int v)        { this.idMedicion = v; }

    public String     getNombreMateria()          { return nombreMateria; }
    public void       setNombreMateria(String v)  { this.nombreMateria = v; }

    public BigDecimal getStock()                  { return stock; }
    public void       setStock(BigDecimal v)      { this.stock = v; }

    // Campo auxiliar (resultado de JOIN con Medicion)
    public String     getNombreMedicion()         { return nombreMedicion; }
    public void       setNombreMedicion(String v) { this.nombreMedicion = v; }

    /** Muestra el nombre al usarlo en JComboBox. */
    @Override
    public String toString() { return nombreMateria; }
}
