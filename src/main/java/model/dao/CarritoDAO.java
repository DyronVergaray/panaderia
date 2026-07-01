package panaderia.model.dao;

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.Carrito;
import panaderia.model.entities.CarritoObjeto;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CarritoDAO {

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

    public void cerrar(int idCarrito) throws SQLException {
        String sql = "UPDATE Carrito SET estado = 'cerrado' WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.executeUpdate();
        }
    }

    public void actualizarTotal(int idCarrito, BigDecimal total) throws SQLException {
        String sql = "UPDATE Carrito SET precio_total = ? WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setBigDecimal(1, total);
            ps.setInt(2, idCarrito);
            ps.executeUpdate();
        }
    }

    private Carrito mapear(ResultSet rs) throws SQLException {
        return new Carrito(
            rs.getInt("id_carrito"),
            rs.getInt("id_cliente"),
            rs.getString("estado"),
            rs.getBigDecimal("precio_total")
        );
    }

    // ── Objetos del carrito ──────────────────────────────────────────────────

    public void agregarObjeto(CarritoObjeto obj) throws SQLException {
        // Si ya existe el producto en el carrito, suma la cantidad
        CarritoObjeto existente = buscarObjetoPorProducto(obj.getIdCarrito(), obj.getIdProducto());
        if (existente != null) {
            int nuevaCant = existente.getCantidad() + obj.getCantidad();
            BigDecimal nuevoPrecio = obj.getPrecioUnitario().multiply(BigDecimal.valueOf(nuevaCant));
            actualizarCantidadObjeto(existente.getIdObjetoCarrito(), nuevaCant, nuevoPrecio);
        } else {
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
        recalcularTotal(obj.getIdCarrito());
    }

    public void eliminarObjeto(int idObjetoCarrito, int idCarrito) throws SQLException {
        String sql = "DELETE FROM Carrito_Objetos WHERE id_objeto_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idObjetoCarrito);
            ps.executeUpdate();
        }
        recalcularTotal(idCarrito);
    }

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

    private void actualizarCantidadObjeto(int id, int cantidad, BigDecimal precio) throws SQLException {
        String sql = "UPDATE Carrito_Objetos SET cantidad = ?, precio = ? WHERE id_objeto_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setBigDecimal(2, precio);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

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

    public void vaciarCarrito(int idCarrito) throws SQLException {
        String sql = "DELETE FROM Carrito_Objetos WHERE id_carrito = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, idCarrito);
            ps.executeUpdate();
        }
        actualizarTotal(idCarrito, BigDecimal.ZERO);
    }
}
