package panaderia.model.entities;

import java.math.BigDecimal;

public class MateriaPrima {

    private int        idMateriaP;
    private int        idMedicion;
    private String     nombreMateria;
    private BigDecimal stock;

    // Campo extra para vistas
    private String nombreMedicion;

    public MateriaPrima() {}

    public MateriaPrima(int idMateriaP, int idMedicion,
                        String nombreMateria, BigDecimal stock) {
        this.idMateriaP    = idMateriaP;
        this.idMedicion    = idMedicion;
        this.nombreMateria = nombreMateria;
        this.stock         = stock;
    }

    public int        getIdMateriaP()             { return idMateriaP; }
    public void       setIdMateriaP(int v)        { this.idMateriaP = v; }

    public int        getIdMedicion()             { return idMedicion; }
    public void       setIdMedicion(int v)        { this.idMedicion = v; }

    public String     getNombreMateria()          { return nombreMateria; }
    public void       setNombreMateria(String v)  { this.nombreMateria = v; }

    public BigDecimal getStock()                  { return stock; }
    public void       setStock(BigDecimal v)      { this.stock = v; }

    public String     getNombreMedicion()         { return nombreMedicion; }
    public void       setNombreMedicion(String v) { this.nombreMedicion = v; }

    @Override
    public String toString() { return nombreMateria; }
}
