package panaderia.model.dao;

/**
 * ProductoDAO.java
 * ----------------
 * Objeto de Acceso a Datos para la tabla Producto.
 * Gestiona el catalogo de productos de la panaderia:
 * listar todos, buscar por ID, insertar, actualizar y eliminar.
 *
 * Los clientes usan listarTodos() para ver el catalogo.
 * El administrador usa todos los metodos para gestionar el catalogo.
 */

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    /**
     * Lista todos los productos del catalogo ordenados alfabeticamente.
     * Lo usan tanto el cliente (para ver el catalogo) como el admin (para gestionarlo).
     */
    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM Producto ORDER BY nombre_producto";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /**
     * Busca un producto por su ID.
     * Usado en CarritoDAO para obtener el precio unitario al agregar al carrito.
     * @return Producto encontrado, o null si no existe
     */
    public Producto buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Producto WHERE id_producto = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    /**
     * Inserta un nuevo producto en el catalogo.
     * @return ID autogenerado del producto, o -1 si fallo
     */
    public int insertar(Producto p) throws SQLException {
        String sql = "INSERT INTO Producto (nombre_producto, descripcion, precio_unitario) "
                   + "VALUES (?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getNombreProducto());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecioUnitario());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Actualiza el nombre, descripcion y precio de un producto existente.
     */
    public void actualizar(Producto p) throws SQLException {
        String sql = "UPDATE Producto SET nombre_producto=?, descripcion=?, precio_unitario=? "
                   + "WHERE id_producto=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, p.getNombreProducto());
            ps.setString(2, p.getDescripcion());
            ps.setBigDecimal(3, p.getPrecioUnitario());
            ps.setInt(4, p.getIdProducto());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un producto del catalogo por su ID.
     * Precaucion: no se debe eliminar si hay carritos con ese producto.
     */
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Producto WHERE id_producto = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Convierte una fila del ResultSet en un objeto Producto. */
    private Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(
            rs.getInt("id_producto"),
            rs.getString("nombre_producto"),
            rs.getString("descripcion"),
            rs.getBigDecimal("precio_unitario")
        );
    }
}
