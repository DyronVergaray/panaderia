package panaderia.model.entities;

import java.sql.Date;
import java.sql.Time;

public class PedidoGestion {

    // Estados posibles
    public static final String ESTADO_POR_APROBAR = "Por aprobar";
    public static final String ESTADO_APROBADO    = "Aprobado";
    public static final String ESTADO_POR_ENTREGAR= "Por entregar";
    public static final String ESTADO_ENTREGADO   = "Entregado";
    public static final String ESTADO_CALIFICADO  = "Calificado";
    public static final String ESTADO_RECHAZADO   = "Rechazado";

    private int    idPedido;
    private int    idCarrito;
    private Date   pedidoFecha;
    private Date   fechaAsignada;
    private Time   horaAsignada;
    private int    tiempoEstimado;
    private String estadoPedido;

    // Campos extra para vistas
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

    public String getNombreCliente()           { return nombreCliente; }
    public void   setNombreCliente(String v)   { this.nombreCliente = v; }

    public int    getIdCliente()               { return idCliente; }
    public void   setIdCliente(int v)          { this.idCliente = v; }
}
