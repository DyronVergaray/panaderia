package panaderia.model.entities;

/**
 * Vehiculo.java
 * -------------
 * Entidad que representa un vehiculo de reparto de la panaderia.
 * Mapea la tabla Vehiculo de la base de datos.
 *
 * Estados posibles del vehiculo:
 *   - "Disponible"      : puede ser asignado a un pedido aprobado.
 *   - "En ruta"         : esta realizando una entrega actualmente.
 *                         Solo el sistema lo libera al marcar el pedido como entregado.
 *   - "En mantenimiento": el admin lo marcó como no operativo temporalmente.
 *                         No puede asignarse a entregas hasta que vuelva a "Disponible".
 */

import java.math.BigDecimal;

public class Vehiculo {

    // Constantes de estado para evitar errores por cadenas sueltas
    public static final String ESTADO_DISPONIBLE       = "Disponible";
    public static final String ESTADO_EN_RUTA          = "En ruta";
    public static final String ESTADO_EN_MANTENIMIENTO = "En mantenimiento";

    private int        idVehiculo;
    private String     placa;
    private String     marca;
    private String     modelo;
    private BigDecimal capacidadCarga;  // en kilogramos
    private String     estadoVehiculo;

    public Vehiculo() {}

    public Vehiculo(int idVehiculo, String placa, String marca, String modelo,
                    BigDecimal capacidadCarga, String estadoVehiculo) {
        this.idVehiculo     = idVehiculo;
        this.placa          = placa;
        this.marca          = marca;
        this.modelo         = modelo;
        this.capacidadCarga = capacidadCarga;
        this.estadoVehiculo = estadoVehiculo;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int        getIdVehiculo()                 { return idVehiculo; }
    public void       setIdVehiculo(int v)            { this.idVehiculo = v; }

    public String     getPlaca()                      { return placa; }
    public void       setPlaca(String v)              { this.placa = v; }

    public String     getMarca()                      { return marca; }
    public void       setMarca(String v)              { this.marca = v; }

    public String     getModelo()                     { return modelo; }
    public void       setModelo(String v)             { this.modelo = v; }

    public BigDecimal getCapacidadCarga()             { return capacidadCarga; }
    public void       setCapacidadCarga(BigDecimal v) { this.capacidadCarga = v; }

    public String     getEstadoVehiculo()             { return estadoVehiculo; }
    public void       setEstadoVehiculo(String v)     { this.estadoVehiculo = v; }

    /**
     * Indica si el vehiculo puede ser asignado a una entrega.
     * @return true solo si el estado es "Disponible"
     */
    public boolean isDisponible() {
        return ESTADO_DISPONIBLE.equals(estadoVehiculo);
    }

    /** Muestra placa, marca, modelo y estado al usarlo en JComboBox. */
    @Override
    public String toString() {
        return placa + " - " + marca + " " + modelo + " (" + estadoVehiculo + ")";
    }
}
