package panaderia.model.entities;

/**
 * PedidoGestion.java
 * ------------------
 * Entidad que representa un pedido realizado por un cliente.
 * Mapea la tabla Pedido_Gestion de la base de datos.
 *
 * Flujo de estados del pedido:
 *   Por aprobar --> Aprobado --> Por entregar --> Entregado --> Calificado
 *   Por aprobar --> Rechazado  (fin, no puede avanzar mas)
 *   Calificado               (estado final, ninguna accion puede modificarlo)
 *
 * Reglas clave:
 *   - Solo se puede aprobar si tiene planeacion de materia prima registrada
 *     y hay stock suficiente. Al aprobarse, el stock se descuenta automaticamente.
 *   - Solo se puede rechazar desde "Por aprobar".
 *   - El conductor y vehiculo se asignan despues de ser aprobado.
 *   - Al ser marcado como entregado, el conductor y vehiculo quedan libres.
 *   - Una vez calificado, el pedido es inmutable.
 *
 * Los campos nombreCliente e idCliente no estan en la tabla;
 * se obtienen con JOIN al consultar.
 */

import java.sql.Date;
import java.sql.Time;

public class PedidoGestion {

    // Constantes con los posibles estados del pedido
    public static final String ESTADO_POR_APROBAR  = "Por aprobar";
    public static final String ESTADO_APROBADO     = "Aprobado";
    public static final String ESTADO_POR_ENTREGAR = "Por entregar";
    public static final String ESTADO_ENTREGADO    = "Entregado";
    public static final String ESTADO_CALIFICADO   = "Calificado";
    public static final String ESTADO_RECHAZADO    = "Rechazado";

    private int    idPedido;
    private int    idCarrito;
    private Date   pedidoFecha;      // fecha en que el cliente creo el pedido
    private Date   fechaAsignada;    // fecha de entrega asignada por el admin
    private Time   horaAsignada;     // hora de entrega asignada por el admin
    private int    tiempoEstimado;   // tiempo estimado de preparacion en minutos
    private String estadoPedido;

    // Campos auxiliares obtenidos con JOIN (no estan en la tabla)
    private String nombreCliente;
    private int    idCliente;

    public PedidoGestion() {}

    public PedidoGestion(int idPedido, int idCarrito, Date pedidoFecha,
                         Date fechaAsignada, Time horaAsignada,
                         int tiempoEstimado, String estadoPedido) {
        this.idPedido       = idPedido;
        this.idCarrito      = idCarrito;
        this.pedidoFecha    = pedidoFecha;
        this.fechaAsignada  = fechaAsignada;
        this.horaAsignada   = horaAsignada;
        this.tiempoEstimado = tiempoEstimado;
        this.estadoPedido   = estadoPedido;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int    getIdPedido()                { return idPedido; }
    public void   setIdPedido(int v)           { this.idPedido = v; }

    public int    getIdCarrito()               { return idCarrito; }
    public void   setIdCarrito(int v)          { this.idCarrito = v; }

    public Date   getPedidoFecha()             { return pedidoFecha; }
    public void   setPedidoFecha(Date v)       { this.pedidoFecha = v; }

    public Date   getFechaAsignada()           { return fechaAsignada; }
    public void   setFechaAsignada(Date v)     { this.fechaAsignada = v; }

    public Time   getHoraAsignada()            { return horaAsignada; }
    public void   setHoraAsignada(Time v)      { this.horaAsignada = v; }

    public int    getTiempoEstimado()          { return tiempoEstimado; }
    public void   setTiempoEstimado(int v)     { this.tiempoEstimado = v; }

    public String getEstadoPedido()            { return estadoPedido; }
    public void   setEstadoPedido(String v)    { this.estadoPedido = v; }

    // Campos auxiliares (resultado de JOIN con Carrito y Usuario_Perfil)
    public String getNombreCliente()           { return nombreCliente; }
    public void   setNombreCliente(String v)   { this.nombreCliente = v; }

    public int    getIdCliente()               { return idCliente; }
    public void   setIdCliente(int v)          { this.idCliente = v; }
}
