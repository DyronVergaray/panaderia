package panaderia.controller;

/**
 * AdminController.java
 * --------------------
 * Controlador de la capa de negocio para todas las operaciones
 * exclusivas del administrador. Coordina los DAOs correspondientes
 * y aplica las reglas de negocio antes de persistir datos.
 *
 * Modulos que gestiona:
 *   - Conductores: CRUD y cambio de disponibilidad con validacion de bloqueo
 *     cuando el conductor esta ocupado en una entrega activa.
 *   - Vehiculos: CRUD y cambio de estado con validacion de bloqueo
 *     cuando el vehiculo esta en ruta.
 *   - Proveedores: CRUD de proveedores y gestion de solicitudes de materia prima.
 *     Al marcar una solicitud como "Recibido", suma la cantidad al stock automaticamente.
 *   - Materia Prima: CRUD del inventario con medicion base.
 *     Incluye ajuste manual de stock (sumar o restar) para corregir desfases.
 *   - Planeacion: registro de materias primas por pedido con validacion de compatibilidad.
 *   - Productos: CRUD del catalogo de productos.
 *
 * Validacion de compatibilidad de medidas:
 *   Antes de guardar cualquier planeacion o solicitud, verifica que la medicion
 *   usada sea del mismo grupo que la medicion base de la materia prima
 *   (peso: kg/g  |  volumen: L/mL).
 */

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

    /**
     * Agrega un nuevo conductor con disponibilidad inicial "Disponible".
     * Validacion: nombre y apellido son obligatorios.
     * @return null si fue exitoso, o mensaje de error
     */
    public String agregarConductor(String nombre, String apellido,
                                   String apellido2, String telefono) throws SQLException {
        if (nombre.isBlank() || apellido.isBlank()) return "Nombre y apellido son obligatorios.";
        conductorDAO.insertar(new Conductor(0, nombre.trim(), apellido.trim(),
                apellido2.trim(), telefono.trim(), Conductor.DISP_DISPONIBLE));
        return null;
    }

    /**
     * Edita los datos personales de un conductor existente.
     * Validacion: nombre y apellido son obligatorios.
     * @return null si fue exitoso, o mensaje de error
     */
    public String editarConductor(int id, String nombre, String apellido,
                                  String apellido2, String telefono) throws SQLException {
        if (nombre.isBlank() || apellido.isBlank()) return "Nombre y apellido son obligatorios.";
        conductorDAO.actualizar(new Conductor(id, nombre.trim(), apellido.trim(),
                apellido2.trim(), telefono.trim(), ""));
        return null;
    }

    /**
     * Cambia la disponibilidad de un conductor de forma manual.
     * Regla de negocio: si el conductor esta "Ocupado" (en entrega activa),
     * el admin NO puede cambiarlo manualmente. Su disponibilidad se actualizara
     * automaticamente cuando el pedido sea marcado como entregado.
     * @return null si fue exitoso, o mensaje de error
     */
    public String cambiarDisponibilidadConductor(int id, String disponibilidad) throws SQLException {
        if (!Conductor.DISP_DISPONIBLE.equals(disponibilidad)
                && !Conductor.DISP_NO_DISPONIBLE.equals(disponibilidad)
                && !Conductor.DISP_OCUPADO.equals(disponibilidad))
            return "Disponibilidad invalida.";

        // Verificar el estado actual en BD antes de permitir el cambio
        Conductor actual = conductorDAO.buscarPorId(id);
        if (actual == null) return "Conductor no encontrado.";

        // Bloquear cambio manual si esta ocupado en una entrega
        if (Conductor.DISP_OCUPADO.equals(actual.getDisponibilidad()))
            return "El conductor esta actualmente ocupado en una entrega. "
                 + "Su disponibilidad se actualizara automaticamente cuando el pedido sea entregado.";

        conductorDAO.actualizarDisponibilidad(id, disponibilidad);
        return null;
    }

    /** Lista todos los conductores para el panel de gestion. */
    public List<Conductor> listarConductores() throws SQLException { return conductorDAO.listarTodos(); }

    /** Elimina un conductor por ID. */
    public void eliminarConductor(int id) throws SQLException { conductorDAO.eliminar(id); }

    // ═══════════════════════════════════════════════════════════════════════════
    // VEHICULOS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Agrega un nuevo vehiculo con estado inicial "Disponible".
     * Validaciones: placa obligatoria, capacidad debe ser un numero valido.
     * @return null si fue exitoso, o mensaje de error
     */
    public String agregarVehiculo(String placa, String marca, String modelo,
                                  String capacidad) throws SQLException {
        if (placa.isBlank()) return "La placa es obligatoria.";
        BigDecimal cap;
        try { cap = new BigDecimal(capacidad); }
        catch (NumberFormatException e) { return "Capacidad de carga invalida."; }
        vehiculoDAO.insertar(new Vehiculo(0, placa.toUpperCase().trim(), marca.trim(),
                modelo.trim(), cap, Vehiculo.ESTADO_DISPONIBLE));
        return null;
    }

    /**
     * Edita los datos de un vehiculo existente.
     * Validaciones: placa obligatoria, capacidad debe ser un numero valido.
     * @return null si fue exitoso, o mensaje de error
     */
    public String editarVehiculo(int id, String placa, String marca,
                                 String modelo, String capacidad) throws SQLException {
        if (placa.isBlank()) return "La placa es obligatoria.";
        BigDecimal cap;
        try { cap = new BigDecimal(capacidad); }
        catch (NumberFormatException e) { return "Capacidad de carga invalida."; }
        vehiculoDAO.actualizar(new Vehiculo(id, placa.toUpperCase().trim(), marca.trim(),
                modelo.trim(), cap, ""));
        return null;
    }

    /**
     * Cambia el estado de un vehiculo de forma manual.
     * Regla de negocio: si el vehiculo esta "En ruta" (en entrega activa),
     * el admin NO puede cambiarlo manualmente. Su estado se actualizara
     * automaticamente cuando el pedido sea marcado como entregado.
     * @return null si fue exitoso, o mensaje de error
     */
    public String cambiarEstadoVehiculo(int id, String estado) throws SQLException {
        if (!Vehiculo.ESTADO_DISPONIBLE.equals(estado)
                && !Vehiculo.ESTADO_EN_RUTA.equals(estado)
                && !Vehiculo.ESTADO_EN_MANTENIMIENTO.equals(estado))
            return "Estado de vehiculo invalido.";

        // Verificar el estado actual en BD antes de permitir el cambio
        Vehiculo actual = vehiculoDAO.buscarPorId(id);
        if (actual == null) return "Vehiculo no encontrado.";

        // Bloquear cambio manual si esta en ruta en una entrega activa
        if (Vehiculo.ESTADO_EN_RUTA.equals(actual.getEstadoVehiculo()))
            return "El vehiculo esta actualmente en una entrega. "
                 + "Su estado se actualizara automaticamente cuando el pedido sea entregado.";

        vehiculoDAO.actualizarEstado(id, estado);
        return null;
    }

    /** Lista todos los vehiculos para el panel de gestion. */
    public List<Vehiculo> listarVehiculos() throws SQLException { return vehiculoDAO.listarTodos(); }

    /** Elimina un vehiculo por ID. */
    public void eliminarVehiculo(int id) throws SQLException { vehiculoDAO.eliminar(id); }

    // ═══════════════════════════════════════════════════════════════════════════
    // PROVEEDORES
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Agrega un nuevo proveedor.
     * Validacion: nombre y RUC son obligatorios.
     * @return null si fue exitoso, o mensaje de error
     */
    public String agregarProveedor(String nombre, String direccion, String ruc) throws SQLException {
        if (nombre.isBlank() || ruc.isBlank()) return "Nombre y RUC son obligatorios.";
        proveedorDAO.insertar(new ProveedorIdentidad(0, nombre.trim(), direccion.trim(), ruc.trim()));
        return null;
    }

    /**
     * Edita un proveedor existente.
     * Validacion: nombre y RUC son obligatorios.
     * @return null si fue exitoso, o mensaje de error
     */
    public String editarProveedor(int id, String nombre, String direccion, String ruc) throws SQLException {
        if (nombre.isBlank() || ruc.isBlank()) return "Nombre y RUC son obligatorios.";
        proveedorDAO.actualizar(new ProveedorIdentidad(id, nombre.trim(), direccion.trim(), ruc.trim()));
        return null;
    }

    /** Elimina un proveedor por ID. */
    public void eliminarProveedor(int id) throws SQLException { proveedorDAO.eliminar(id); }

    /** Lista todos los proveedores para el panel de gestion. */
    public List<ProveedorIdentidad> listarProveedores() throws SQLException { return proveedorDAO.listarTodos(); }

    // ═══════════════════════════════════════════════════════════════════════════
    // SOLICITUDES DE MATERIA PRIMA
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Crea una nueva solicitud de materia prima a un proveedor.
     * Validaciones:
     *   - La medicion usada debe ser compatible con la medicion base de la materia.
     *   - El precio debe ser mayor a cero.
     *   - La fecha de solicitud es obligatoria.
     * @return null si fue exitoso, o mensaje de error
     */
    public String crearSolicitud(ProveedorSolicitud s) throws SQLException {
        String err = validarCompatibilidadMedida(s.getIdMateriaP(), s.getIdMedicion());
        if (err != null) return err;
        if (s.getPrecioSolicitud() == null || s.getPrecioSolicitud().compareTo(BigDecimal.ZERO) <= 0)
            return "El precio debe ser mayor a cero.";
        if (s.getFechaSolicitado() == null) return "La fecha de solicitud es obligatoria.";
        proveedorDAO.insertarSolicitud(s);
        return null;
    }

    /** Lista todas las solicitudes de materia prima para el panel de proveedores. */
    public List<ProveedorSolicitud> listarSolicitudes() throws SQLException {
        return proveedorDAO.listarSolicitudes();
    }

    /**
     * Cambia el estado de una solicitud a "Recibido" o "Retrasado".
     *
     * Reglas de negocio:
     *   - "Recibido": suma la cantidad de la solicitud al stock de la materia prima.
     *     La cantidad debe ser un numero valido. La nueva fecha es opcional.
     *     Una solicitud ya recibida no puede volver a procesarse.
     *   - "Retrasado": requiere una nueva fecha estimada de entrega obligatoria.
     *     No suma ni resta stock.
     *
     * @param nuevaFechaEstimada fecha nueva (obligatoria para Retrasado, opcional para Recibido)
     * @return null si fue exitoso, o mensaje de error
     */
    public String cambiarEstadoSolicitud(int idSolicitud, String nuevoEstado,
                                         Date nuevaFechaEstimada) throws SQLException {
        if (!"Recibido".equals(nuevoEstado) && !"Retrasado".equals(nuevoEstado))
            return "Estado invalido. Solo se permite 'Recibido' o 'Retrasado'.";

        ProveedorSolicitud s = proveedorDAO.buscarSolicitudPorId(idSolicitud);
        if (s == null) return "Solicitud no encontrada.";

        // No se puede volver a procesar una solicitud ya recibida
        if ("Recibido".equals(s.getEstadoSolicitud()))
            return "Esta solicitud ya fue marcada como recibida.";

        // Fecha obligatoria al marcar como retrasado
        if ("Retrasado".equals(nuevoEstado) && nuevaFechaEstimada == null)
            return "Debe indicar la nueva fecha estimada de entrega para marcar como retrasado.";

        // Actualizar estado y fecha en la base de datos
        proveedorDAO.actualizarEstadoSolicitud(idSolicitud, nuevoEstado, nuevaFechaEstimada);

        // Si se recibe: sumar la cantidad al stock de la materia prima
        if ("Recibido".equals(nuevoEstado)) {
            try {
                BigDecimal cantidad = new BigDecimal(s.getCantidadProductoSoli().trim());
                materiaDAO.sumarStock(s.getIdMateriaP(), cantidad);
            } catch (NumberFormatException e) {
                return "La cantidad registrada en la solicitud no es un numero valido para actualizar el stock.";
            }
        }

        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // MATERIA PRIMA
    // ═══════════════════════════════════════════════════════════════════════════

    /** Lista todas las materias primas con su medicion base. */
    public List<MateriaPrima> listarMateriasPrimas() throws SQLException { return materiaDAO.listarTodas(); }

    /** Lista las 4 mediciones disponibles en el sistema. */
    public List<Medicion> listarMediciones() throws SQLException { return materiaDAO.listarMediciones(); }

    /**
     * Agrega una nueva materia prima al inventario.
     * Si el stock inicial no es valido, se guarda como 0.
     * Validacion: nombre es obligatorio.
     * @return null si fue exitoso, o mensaje de error
     */
    public String agregarMateriaPrima(String nombre, int idMedicion, String stockStr) throws SQLException {
        if (nombre.isBlank()) return "El nombre de la materia prima es obligatorio.";
        BigDecimal stock;
        try { stock = new BigDecimal(stockStr.isBlank() ? "0" : stockStr.trim()); }
        catch (NumberFormatException e) { return "El stock debe ser un numero valido."; }
        materiaDAO.insertar(new MateriaPrima(0, idMedicion, nombre.trim(), stock));
        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PLANEACION DE MATERIA PRIMA
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Agrega una entrada de materia prima a la planeacion de un pedido.
     * Validaciones:
     *   - Cantidad mayor a cero.
     *   - La medicion usada debe ser compatible con la medicion base de la materia.
     * @return null si fue exitoso, o mensaje de error
     */
    public String agregarPlaneacion(int idPedido, int idMateriaP,
                                    int idMedicion, int cantidad) throws SQLException {
        if (cantidad <= 0) return "La cantidad debe ser mayor a cero.";
        String err = validarCompatibilidadMedida(idMateriaP, idMedicion);
        if (err != null) return err;
        materiaDAO.insertarPlaneacion(new MateriaPPlaneacion(0, idPedido, idMateriaP, idMedicion, cantidad));
        return null;
    }

    /** Lista la planeacion de materia prima de un pedido especifico. */
    public List<MateriaPPlaneacion> listarPlaneacion(int idPedido) throws SQLException {
        return materiaDAO.listarPlaneacionPorPedido(idPedido);
    }

    /** Elimina una entrada de planeacion por su codigo. */
    public void eliminarPlaneacion(int idPlaneacion) throws SQLException {
        materiaDAO.eliminarPlaneacion(idPlaneacion);
    }

    /**
     * Realiza un ajuste manual de stock sobre una materia prima.
     * Permite corregir desfases pequeños en el inventario.
     *
     * Si es una resta, verifica que el stock no quede negativo.
     * Si la resta dejaría el stock en negativo, la operacion se cancela.
     *
     * @param esSuma true para sumar al stock, false para restar
     * @return null si fue exitoso, o mensaje de error
     */
    public String ajustarStock(int idMateriaP, String cantidadStr, boolean esSuma) throws SQLException {
        if (cantidadStr.isBlank()) return "Ingresa una cantidad.";
        BigDecimal cantidad;
        try { cantidad = new BigDecimal(cantidadStr.trim()); }
        catch (NumberFormatException e) { return "La cantidad debe ser un numero valido."; }
        if (cantidad.compareTo(BigDecimal.ZERO) <= 0)
            return "La cantidad debe ser mayor a cero.";

        MateriaPrima materia = materiaDAO.buscarPorId(idMateriaP);
        if (materia == null) return "Materia prima no encontrada.";

        if (!esSuma) {
            // Verificar que la resta no deje el stock negativo
            BigDecimal nuevoStock = materia.getStock().subtract(cantidad);
            if (nuevoStock.compareTo(BigDecimal.ZERO) < 0)
                return "El ajuste dejaria el stock en negativo ("
                     + nuevoStock + " " + materia.getNombreMedicion() + "). Operacion cancelada.";
            materiaDAO.restarStock(idMateriaP, cantidad);
        } else {
            materiaDAO.sumarStock(idMateriaP, cantidad);
        }
        return null;
    }

    // ═══════════════════════════════════════════════════════════════════════════
    // PRODUCTOS
    // ═══════════════════════════════════════════════════════════════════════════

    /** Lista todos los productos del catalogo. */
    public List<Producto> listarProductos() throws SQLException { return productoDAO.listarTodos(); }

    /**
     * Agrega un nuevo producto al catalogo.
     * Validaciones: nombre obligatorio, precio mayor a cero.
     * @return null si fue exitoso, o mensaje de error
     */
    public String agregarProducto(String nombre, String descripcion, String precio) throws SQLException {
        if (nombre.isBlank()) return "El nombre del producto es obligatorio.";
        BigDecimal p;
        try { p = new BigDecimal(precio); }
        catch (NumberFormatException e) { return "Precio invalido."; }
        if (p.compareTo(BigDecimal.ZERO) <= 0) return "El precio debe ser mayor a cero.";
        productoDAO.insertar(new Producto(0, nombre.trim(), descripcion.trim(), p));
        return null;
    }

    /**
     * Edita un producto existente del catalogo.
     * Validaciones: nombre obligatorio, precio valido.
     * @return null si fue exitoso, o mensaje de error
     */
    public String editarProducto(int id, String nombre, String descripcion, String precio) throws SQLException {
        if (nombre.isBlank()) return "El nombre del producto es obligatorio.";
        BigDecimal p;
        try { p = new BigDecimal(precio); }
        catch (NumberFormatException e) { return "Precio invalido."; }
        productoDAO.actualizar(new Producto(id, nombre.trim(), descripcion.trim(), p));
        return null;
    }

    /** Elimina un producto del catalogo por ID. */
    public void eliminarProducto(int id) throws SQLException { productoDAO.eliminar(id); }

    // ═══════════════════════════════════════════════════════════════════════════
    // VALIDACION DE COMPATIBILIDAD DE MEDIDAS
    // ═══════════════════════════════════════════════════════════════════════════

    /**
     * Verifica que la medicion usada en una solicitud o planeacion sea compatible
     * con la medicion base de la materia prima.
     *
     * Regla: kg/g solo puede combinarse con kg/g; L/mL solo con L/mL.
     * Se aplica tanto en solicitudes de proveedor como en planeacion de pedidos.
     *
     * @return mensaje de error si son incompatibles, null si son compatibles
     */
    private String validarCompatibilidadMedida(int idMateriaP, int idMedicionUsada)
            throws SQLException {
        MateriaPrima materia = materiaDAO.buscarPorId(idMateriaP);
        if (materia == null) return "Materia prima no encontrada.";

        // Crear objetos Medicion temporales solo para usar los metodos esPeso/esVolumen
        Medicion medBase  = new Medicion(materia.getIdMedicion(), "");
        Medicion medUsada = new Medicion(idMedicionUsada, "");

        if (medBase.esPeso() && !medUsada.esPeso())
            return "Esta materia prima se mide en peso (kg/g). No puede usarse con volumen (L/mL).";
        if (medBase.esVolumen() && !medUsada.esVolumen())
            return "Esta materia prima se mide en volumen (L/mL). No puede usarse con peso (kg/g).";
        return null;
    }
}
