package panaderia.controller;

import panaderia.model.dao.*;
import panaderia.model.entities.*;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.util.List;

public class AdminController {

    private final ConductorDAO    conductorDAO = new ConductorDAO();
    private final VehiculoDAO     vehiculoDAO  = new VehiculoDAO();
    private final ProveedorDAO    proveedorDAO = new ProveedorDAO();
    private final MateriaPrimaDAO materiaDAO   = new MateriaPrimaDAO();
    private final ProductoDAO     productoDAO  = new ProductoDAO();

    // ═══════════════════════════════════════════════════════════════════════════
    // CONDUCTORES
    // ═══════════════════════════════════════════════════════════════════════════

    public String agregarConductor(String nombre, String apellido,
                                   String apellido2, String telefono) throws SQLException {
        if (nombre.isBlank() || apellido.isBlank()) return "Nombre y apellido son obligatorios.";
        conductorDAO.insertar(new Conductor(0, nombre.trim(), apellido.trim(),
                apellido2.trim(), telefono.trim(), Conductor.DISP_DISPONIBLE));
        return null;
    }

    public String editarConductor(int id, String nombre, String apellido,
                                  String apellido2, String telefono) throws SQLException {
        if (nombre.isBlank() || apellido.isBlank()) return "Nombre y apellido son obligatorios.";
        conductorDAO.actualizar(new Conductor(id, nombre.trim(), apellido.trim(),
                apellido2.trim(), telefono.trim(), ""));
        return null;
    }

    public String cambiarDisponibilidadConductor(int id, String disponibilidad) throws SQLException {
        if (!Conductor.DISP_DISPONIBLE.equals(disponibilidad)
                && !Conductor.DISP_NO_DISPONIBLE.equals(disponibilidad)
                && !Conductor.DISP_OCUPADO.equals(disponibilidad))
            return "Disponibilidad inválida.";

        Conductor actual = conductorDAO.buscarPorId(id);
        if (actual == null) return "Conductor no encontrado.";

        // Un conductor Ocupado solo puede ser liberado por el sistema al entregar un pedido
        if (Conductor.DISP_OCUPADO.equals(actual.getDisponibilidad()))
            return "El conductor está actualmente ocupado en una entrega. "
                 + "Su disponibilidad se actualizará automáticamente cuando el pedido sea marcado como entregado.";

        conductorDAO.actualizarDisponibilidad(id, disponibilidad);
        return null;
    }

    public List<Conductor> listarConductores() throws SQLException { return conductorDAO.listarTodos(); }
    public void eliminarConductor(int id) throws SQLException { conductorDAO.eliminar(id); }

    // ═══════════════════════════════════════════════════════════════════════════
    // VEHÍCULOS
    // ═══════════════════════════════════════════════════════════════════════════

    public String agregarVehiculo(String placa, String marca, String modelo,
                                  String capacidad) throws SQLException {
        if (placa.isBlank()) return "La placa es obligatoria.";
        BigDecimal cap;
        try { cap = new BigDecimal(capacidad); }
        catch (NumberFormatException e) { return "Capacidad de carga inválida."; }
        vehiculoDAO.insertar(new Vehiculo(0, placa.toUpperCase().trim(), marca.trim(),
                modelo.trim(), cap, Vehiculo.ESTADO_DISPONIBLE));
        return null;
    }

    public String editarVehiculo(int id, String placa, String marca,
                                 String modelo, String capacidad) throws SQLException {
        if (placa.isBlank()) return "La placa es obligatoria.";
        BigDecimal cap;
        try { cap = new BigDecimal(capacidad); }
        catch (NumberFormatException e) { return "Capacidad de carga inválida."; }
        vehiculoDAO.actualizar(new Vehiculo(id, placa.toUpperCase().trim(), marca.trim(),
                modelo.trim(), cap, ""));
        return null;
    }

    public String cambiarEstadoVehiculo(int id, String estado) throws SQLException {
        if (!Vehiculo.ESTADO_DISPONIBLE.equals(estado)
                && !Vehiculo.ESTADO_EN_RUTA.equals(estado)
                && !Vehiculo.ESTADO_EN_MANTENIMIENTO.equals(estado))
            return "Estado de vehículo inválido.";

        Vehiculo actual = vehiculoDAO.buscarPorId(id);
        if (actual == null) return "Vehículo no encontrado.";

        // Un vehículo En ruta solo puede ser liberado por el sistema al entregar un pedido
        if (Vehiculo.ESTADO_EN_RUTA.equals(actual.getEstadoVehiculo()))
            return "El vehículo está actualmente en una entrega. "
                 + "Su estado se actualizará automáticamente cuando el pedido sea marcado como entregado.";

        vehiculoDAO.actualizarEstado(id, estado);
        return null;
    }

    public List<Vehiculo> listarVehiculos() throws SQLException { return vehiculoDAO.listarTodos(); }
    public void eliminarVehiculo(int id) throws SQLException { vehiculoDAO.eliminar(id); }

    // ═══════════════════════════════════════════════════════════════════════════
    // PROVEEDORES
    // ═══════════════════════════════════════════════════════════════════════════

    public String agregarProveedor(String nombre, String direccion, String ruc) throws SQLException {
        if (nombre.isBlank() || ruc.isBlank()) return "Nombre y RUC son obligatorios.";
        proveedorDAO.insertar(new ProveedorIdentidad(0, nombre.trim(), direccion.trim(), ruc.trim()));
        return null;
    }

    public String editarProveedor(int id, String nombre, String direccion, String ruc) throws SQLException {
        if (nombre.isBlank() || ruc.isBlank()) return "Nombre y RUC son obligatorios.";
        proveedorDAO.actualizar(new ProveedorIdentidad(id, nombre.trim(), direccion.trim(), ruc.trim()));
        return null;
    }

    public void eliminarProveedor(int id) throws SQLException { proveedorDAO.eliminar(id); }
    public List<ProveedorIdentidad> listarProveedores() throws SQLException { return proveedorDAO.listarTodos(); }

    // ═══════════════════════════════════════════════════════════════════════════
    // SOLICITUDES DE MATERIA PRIMA
    // ═══════════════════════════════════════════════════════════════════════════

    public String crearSolicitud(ProveedorSolicitud s) throws SQLException {
        String err = validarCompatibilidadMedida(s.getIdMateriaP(), s.getIdMedicion());
        if (err != null) return err;
        if (s.getPrecioSolicitud() == null || s.getPrecioSolicitud().compareTo(BigDecimal.ZERO) <= 0)
            return "El precio debe ser mayor a cero.";
        if (s.getFechaSolicitado() == null) return "La fecha de solicitud es obligatoria.";
        proveedorDAO.insertarSolicitud(s);
        return null;
    }

    public List<ProveedorSolicitud> listarSolicitudes() throws SQLException {
        return proveedorDAO.listarSolicitudes();
    }

    /**
     * Cambia el estado de una solicitud a "Recibido" o "Retrasado".
     * - "Recibido": suma la cantidad al stock de la materia prima. Requiere nueva fecha opcional.
     * - "Retrasado": actualiza la fecha estimada (obligatoria).
     */
    public String cambiarEstadoSolicitud(int idSolicitud, String nuevoEstado,
                                         Date nuevaFechaEstimada) throws SQLException {
        if (!"Recibido".equals(nuevoEstado) && !"Retrasado".equals(nuevoEstado))
            return "Estado inválido. Solo se permite 'Recibido' o 'Retrasado'.";

        ProveedorSolicitud s = proveedorDAO.buscarSolicitudPorId(idSolicitud);
        if (s == null) return "Solicitud no encontrada.";

        if ("Recibido".equals(s.getEstadoSolicitud()))
            return "Esta solicitud ya fue marcada como recibida.";

        if ("Retrasado".equals(nuevoEstado) && nuevaFechaEstimada == null)
            return "Debe indicar la nueva fecha estimada de entrega para marcar como retrasado.";

        // Actualizar estado (y fecha si aplica)
        proveedorDAO.actualizarEstadoSolicitud(idSolicitud, nuevoEstado, nuevaFechaEstimada);

        // Si se recibe: sumar cantidad al stock de la materia prima
        if ("Recibido".equals(nuevoEstado)) {
            try {
                BigDecimal cantidad = new BigDecimal(s.getCantidadProductoSoli().trim());
                materiaDAO.sumarStock(s.getIdMateriaP(), cantidad);
            } catch (NumberFormatException e) {
                return "La cantidad registrada en la solicitud no es un número válido para actualizar el stock.";
            }
        }

        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MATERIA PRIMA
    // ═══════════════════════════════════════════════════════════════════════════

    public List<MateriaPrima> listarMateriasPrimas() throws SQLException { return materiaDAO.listarTodas(); }
    public List<Medicion>     listarMediciones()     throws SQLException { return materiaDAO.listarMediciones(); }

    public String agregarMateriaPrima(String nombre, int idMedicion, String stockStr) throws SQLException {
        if (nombre.isBlank()) return "El nombre de la materia prima es obligatorio.";
        BigDecimal stock;
        try { stock = new BigDecimal(stockStr.isBlank() ? "0" : stockStr.trim()); }
        catch (NumberFormatException e) { return "El stock debe ser un número válido."; }
        materiaDAO.insertar(new MateriaPrima(0, idMedicion, nombre.trim(), stock));
        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PLANEACIÓN DE MATERIA PRIMA
    // ═══════════════════════════════════════════════════════════════════════════

    public String agregarPlaneacion(int idPedido, int idMateriaP,
                                    int idMedicion, int cantidad) throws SQLException {
        if (cantidad <= 0) return "La cantidad debe ser mayor a cero.";
        String err = validarCompatibilidadMedida(idMateriaP, idMedicion);
        if (err != null) return err;
        materiaDAO.insertarPlaneacion(new MateriaPPlaneacion(0, idPedido, idMateriaP, idMedicion, cantidad));
        return null;
    }

    public List<MateriaPPlaneacion> listarPlaneacion(int idPedido) throws SQLException {
        return materiaDAO.listarPlaneacionPorPedido(idPedido);
    }

    public void eliminarPlaneacion(int idPlaneacion) throws SQLException {
        materiaDAO.eliminarPlaneacion(idPlaneacion);
    }

    /**
     * Ajuste manual de stock: suma o resta una cantidad a una materia prima.
     * @param essuma true = sumar, false = restar
     */
    public String ajustarStock(int idMateriaP, String cantidadStr, boolean esSuma) throws SQLException {
        if (cantidadStr.isBlank()) return "Ingresa una cantidad.";
        BigDecimal cantidad;
        try {
            cantidad = new BigDecimal(cantidadStr.trim());
        } catch (NumberFormatException e) {
            return "La cantidad debe ser un número válido.";
        }
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0)
            return "La cantidad debe ser mayor a cero.";

        MateriaPrima materia = materiaDAO.buscarPorId(idMateriaP);
        if (materia == null) return "Materia prima no encontrada.";

        if (!esSuma) {
            BigDecimal nuevoStock = materia.getStock().subtract(cantidad);
            if (nuevoStock.compareTo(BigDecimal.ZERO) < 0)
                return "El ajuste dejaría el stock en negativo ("
                     + nuevoStock + " " + materia.getNombreMedicion() + "). Operación cancelada.";
            materiaDAO.restarStock(idMateriaP, cantidad);
        } else {
            materiaDAO.sumarStock(idMateriaP, cantidad);
        }
        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PRODUCTOS
    // ═══════════════════════════════════════════════════════════════════════════

    public List<Producto> listarProductos() throws SQLException { return productoDAO.listarTodos(); }

    public String agregarProducto(String nombre, String descripcion, String precio) throws SQLException {
        if (nombre.isBlank()) return "El nombre del producto es obligatorio.";
        BigDecimal p;
        try { p = new BigDecimal(precio); }
        catch (NumberFormatException e) { return "Precio inválido."; }
        if (p.compareTo(BigDecimal.ZERO) <= 0) return "El precio debe ser mayor a cero.";
        productoDAO.insertar(new Producto(0, nombre.trim(), descripcion.trim(), p));
        return null;
    }

    public String editarProducto(int id, String nombre, String descripcion, String precio) throws SQLException {
        if (nombre.isBlank()) return "El nombre del producto es obligatorio.";
        BigDecimal p;
        try { p = new BigDecimal(precio); }
        catch (NumberFormatException e) { return "Precio inválido."; }
        productoDAO.actualizar(new Producto(id, nombre.trim(), descripcion.trim(), p));
        return null;
    }

    public void eliminarProducto(int id) throws SQLException { productoDAO.eliminar(id); }

    // ═══════════════════════════════════════════════════════════════════════════
    // VALIDACIÓN DE COMPATIBILIDAD DE MEDIDAS
    // ═══════════════════════════════════════════════════════════════════════════

    private String validarCompatibilidadMedida(int idMateriaP, int idMedicionUsada)
            throws SQLException {
        MateriaPrima materia = materiaDAO.buscarPorId(idMateriaP);
        if (materia == null) return "Materia prima no encontrada.";
        Medicion medBase  = new Medicion(materia.getIdMedicion(), "");
        Medicion medUsada = new Medicion(idMedicionUsada, "");
        if (medBase.esPeso()    && !medUsada.esPeso())
            return "Esta materia prima es de peso (kg/g). No puede usarse con volumen (L/mL).";
        if (medBase.esVolumen() && !medUsada.esVolumen())
            return "Esta materia prima es de volumen (L/mL). No puede usarse con peso (kg/g).";
        return null;
    }
}
