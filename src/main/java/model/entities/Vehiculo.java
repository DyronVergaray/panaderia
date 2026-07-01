package panaderia.model.entities;

import java.math.BigDecimal;

public class Vehiculo {

    public static final String ESTADO_DISPONIBLE     = "Disponible";
    public static final String ESTADO_EN_RUTA        = "En ruta";
    public static final String ESTADO_EN_MANTENIMIENTO = "En mantenimiento";

    private int        idVehiculo;
    private String     placa;
    private String     marca;
    private String     modelo;
    private BigDecimal capacidadCarga;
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

    public int        getIdVehiculo()              { return idVehiculo; }
    public void       setIdVehiculo(int v)         { this.idVehiculo = v; }

    public String     getPlaca()                   { return placa; }
    public void       setPlaca(String v)           { this.placa = v; }

    public String     getMarca()                   { return marca; }
    public void       setMarca(String v)           { this.marca = v; }

    public String     getModelo()                  { return modelo; }
    public void       setModelo(String v)          { this.modelo = v; }

    public BigDecimal getCapacidadCarga()          { return capacidadCarga; }
    public void       setCapacidadCarga(BigDecimal v) { this.capacidadCarga = v; }

    public String     getEstadoVehiculo()          { return estadoVehiculo; }
    public void       setEstadoVehiculo(String v)  { this.estadoVehiculo = v; }

    public boolean isDisponible() {
        return ESTADO_DISPONIBLE.equals(estadoVehiculo);
    }

    @Override
    public String toString() {
        return placa + " - " + marca + " " + modelo + " (" + estadoVehiculo + ")";
    }
}
