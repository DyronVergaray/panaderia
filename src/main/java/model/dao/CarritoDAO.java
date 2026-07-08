package panaderia.model.dao;

/**
 * CarritoDAO.java
 * ---------------
 * Objeto de Acceso a Datos para las tablas Carrito y Carrito_Objetos.
 * Gestiona todo lo relacionado con el carrito de compras del cliente:
 *   - Crear un carrito nuevo (al registrar un cliente o confirmar un pedido).
 *   - Obtener el carrito activo del cliente.
 *   - Cerrar el carrito cuando se confirma un pedido.
 *   - Agregar, actualizar y eliminar items del carrito.
 *   - Recalcular automaticamente el precio total al modificar items.
 *   - Vaciar todos los items del carrito.
 */

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.Carrito;
import panaderia.model.entities.CarritoObjeto;
import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarritoDAO {

    /**
     * Crea un nuevo carrito en estado "activo" para el cliente.
     * Se llama al registrar un cliente o al confirmar un pedido.
     * @return ID del carrito creado, o -1 si fallo
     */
    public int crear(int idCliente) throws SQLException {
        String sql = "INSERT INTO Carrito (id_cliente, estado, precio_total) "
                   + "VALUES (?, 'activo', 0.00)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, idCliente);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Obtiene el carrito en estado "activo" del cliente.
     * Cada cliente tiene exactamente un carrito activo a la vez.
     * @return Carrito activo, o null si no existe
     */
    public Carrito obtenerActivoPorCliente(int idCliente) throws SQLException {
        String sql = "SELECT * FROM Carrito WHERE id_cliente = ? AND estado = 'activo'";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    /**
     * Obtiene un carrito por su ID, independientemente del estado.
     */
    public Carrito obtenerPorId(int idCarrito) throws SQLException {
        String sql = "SELECT * FROM Carrito WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    /**
     * Cambia el estado del carrito a "cerrado".
     * Se llama cuando el cliente confirma un pedido.
     */
    public void cerrar(int idCarrito) throws SQLException {
        String sql = "UPDATE Carrito SET estado = 'cerrado' WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.executeUpdate();
        }
    }

    /**
     * Actualiza manualmente el precio total del carrito.
     * Se usa al vaciarlo (establece 0.00).
     */
    public void actualizarTotal(int idCarrito, BigDecimal total) throws SQLException {
        String sql = "UPDATE Carrito SET precio_total = ? WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, total);
            ps.setInt(2, idCarrito);
            ps.executeUpdate();
        }
    }

    /** Convierte una fila del ResultSet en un objeto Carrito. */
    private Carrito mapear(ResultSet rs) throws SQLException {
        return new Carrito(
            rs.getInt("id_carrito"),
            rs.getInt("id_cliente"),
            rs.getString("estado"),
            rs.getBigDecimal("precio_total")
        );
    }

    // ── Objetos del carrito (tabla Carrito_Objetos) ───────────────────────────

    /**
     * Agrega un producto al carrito. Si el producto ya existe en el carrito,
     * acumula la cantidad en lugar de crear un registro duplicado.
     * Recalcula el total del carrito al finalizar.
     */
    public void agregarObjeto(CarritoObjeto obj) throws SQLException {
        CarritoObjeto existente = buscarObjetoPorProducto(obj.getIdCarrito(), obj.getIdProducto());
        if (existente != null) {
            // El producto ya esta en el carrito: sumar cantidades y recalcular precio de linea
            int nuevaCant = existente.getCantidad() + obj.getCantidad();
            BigDecimal nuevoPrecio = obj.getPrecioUnitario().multiply(BigDecimal.valueOf(nuevaCant));
            actualizarCantidadObjeto(existente.getIdObjetoCarrito(), nuevaCant, nuevoPrecio);
        } else {
            // El producto es nuevo en el carrito: insertar registro
            String sql = "INSERT INTO Carrito_Objetos "
                       + "(id_producto, id_carrito, cantidad, precio) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
                ps.setInt(1, obj.getIdProducto());
                ps.setInt(2, obj.getIdCarrito());
                ps.setInt(3, obj.getCantidad());
                ps.setBigDecimal(4, obj.getPrecio());
                ps.executeUpdate();
            }
        }
        // Recalcular el total del carrito sumando todos sus items
        recalcularTotal(obj.getIdCarrito());
    }

    /**
     * Elimina un item especifico del carrito y recalcula el total.
     */
    public void eliminarObjeto(int idObjetoCarrito, int idCarrito) throws SQLException {
        String sql = "DELETE FROM Carrito_Objetos WHERE id_objeto_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idObjetoCarrito);
            ps.executeUpdate();
        }
        recalcularTotal(idCarrito);
    }

    /**
     * Lista todos los items del carrito con datos del producto (via JOIN).
     * Incluye nombre del producto y precio unitario para mostrar en la vista.
     */
    public List<CarritoObjeto> listarObjetosPorCarrito(int idCarrito) throws SQLException {
        List<CarritoObjeto> lista = new ArrayList<>();
        String sql = "SELECT co.*, p.nombre_producto, p.precio_unitario "
                   + "FROM Carrito_Objetos co "
                   + "JOIN Producto p ON co.id_producto = p.id_producto "
                   + "WHERE co.id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    CarritoObjeto obj = new CarritoObjeto(
                        rs.getInt("id_objeto_carrito"),
                        rs.getInt("id_producto"),
                        rs.getInt("id_carrito"),
                        rs.getInt("cantidad"),
                        rs.getBigDecimal("precio")
                    );
                    obj.setNombreProducto(rs.getString("nombre_producto"));
                    obj.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    lista.add(obj);
                }
            }
        }
        return lista;
    }

    /**
     * Busca si ya existe un item con ese producto en el carrito.
     * Se usa internamente en agregarObjeto para detectar duplicados.
     */
    private CarritoObjeto buscarObjetoPorProducto(int idCarrito, int idProducto) throws SQLException {
        String sql = "SELECT co.*, p.precio_unitario FROM Carrito_Objetos co "
                   + "JOIN Producto p ON co.id_producto = p.id_producto "
                   + "WHERE co.id_carrito = ? AND co.id_producto = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.setInt(2, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    CarritoObjeto obj = new CarritoObjeto(
                        rs.getInt("id_objeto_carrito"),
                        rs.getInt("id_producto"),
                        rs.getInt("id_carrito"),
                        rs.getInt("cantidad"),
                        rs.getBigDecimal("precio")
                    );
                    obj.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
                    return obj;
                }
            }
        }
        return null;
    }

    /**
     * Actualiza la cantidad y el precio de un item existente en el carrito.
     * Se llama cuando el cliente agrega mas unidades de un producto ya en el carrito.
     */
    private void actualizarCantidadObjeto(int id, int cantidad, BigDecimal precio) throws SQLException {
        String sql = "UPDATE Carrito_Objetos SET cantidad = ?, precio = ? WHERE id_objeto_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setBigDecimal(2, precio);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    /**
     * Recalcula el precio total del carrito sumando los precios de todos sus items.
     * Se llama automaticamente al agregar o eliminar un item.
     * Usa ISNULL para devolver 0 si el carrito queda vacio.
     */
    private void recalcularTotal(int idCarrito) throws SQLException {
        String sql = "UPDATE Carrito SET precio_total = "
                   + "(SELECT ISNULL(SUM(precio), 0) FROM Carrito_Objetos WHERE id_carrito = ?) "
                   + "WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.setInt(2, idCarrito);
            ps.executeUpdate();
        }
    }

    /**
     * Elimina todos los items del carrito y pone el total en 0.
     * Se usa si el cliente desea limpiar su carrito completamente.
     */
    public void vaciarCarrito(int idCarrito) throws SQLException {
        String sql = "DELETE FROM Carrito_Objetos WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.executeUpdate();
        }
        actualizarTotal(idCarrito, BigDecimal.ZERO);
    }
}
