package panaderia.model.dao;

/**
 * VehiculoDAO.java
 * ----------------
 * Objeto de Acceso a Datos para la tabla Vehiculo.
 * Gestiona todas las operaciones de base de datos sobre vehiculos:
 * insertar, actualizar datos, cambiar estado, buscar por ID,
 * listar todos, listar solo los disponibles y eliminar.
 *
 * El metodo listarDisponibles() es el que usa el admin al asignar
 * recursos a un pedido aprobado, ya que solo muestra vehiculos
 * con estado_vehiculo = "Disponible".
 */

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.Vehiculo;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    /**
     * Inserta un nuevo vehiculo en la base de datos.
     * El estado inicial siempre es "Disponible".
     * @return ID autogenerado del vehiculo, o -1 si fallo
     */
    public int insertar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO Vehiculo (placa, marca, modelo, capacidad_carga, estado_vehiculo) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setBigDecimal(4, v.getCapacidadCarga());
            ps.setString(5, Vehiculo.ESTADO_DISPONIBLE); // siempre arranca disponible
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Actualiza los datos del vehiculo (placa, marca, modelo, capacidad).
     * No modifica el estado; para eso existe actualizarEstado().
     */
    public void actualizar(Vehiculo v) throws SQLException {
        String sql = "UPDATE Vehiculo SET placa=?, marca=?, modelo=?, capacidad_carga=? "
                   + "WHERE id_vehiculo=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setBigDecimal(4, v.getCapacidadCarga());
            ps.setInt(5, v.getIdVehiculo());
            ps.executeUpdate();
        }
    }

    /**
     * Cambia el estado de un vehiculo.
     * Lo llama el AdminController (cambio manual: Disponible <-> En mantenimiento)
     * y el PedidoController (cambio automatico: Disponible -> En ruta -> Disponible).
     */
    public void actualizarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE Vehiculo SET estado_vehiculo = ? WHERE id_vehiculo = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca un vehiculo por su ID.
     * Usado para validar su estado antes de asignarlo a un pedido.
     * @return Vehiculo encontrado, o null si no existe
     */
    public Vehiculo buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Vehiculo WHERE id_vehiculo = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    /**
     * Lista todos los vehiculos ordenados por placa.
     * Lo usa el panel de gestion de vehiculos del admin.
     */
    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Vehiculo ORDER BY placa";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /**
     * Lista solo los vehiculos con estado = "Disponible".
     * Lo usa el PedidoController al mostrar el combo de vehiculos
     * para asignar a un pedido aprobado.
     */
    public List<Vehiculo> listarDisponibles() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Vehiculo WHERE estado_vehiculo = ? ORDER BY placa";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, Vehiculo.ESTADO_DISPONIBLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    /**
     * Elimina un vehiculo por su ID.
     * Solo debe llamarse si el vehiculo no tiene asignaciones activas.
     */
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Vehiculo WHERE id_vehiculo = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Convierte una fila del ResultSet en un objeto Vehiculo. */
    private Vehiculo mapear(ResultSet rs) throws SQLException {
        return new Vehiculo(
            rs.getInt("id_vehiculo"),
            rs.getString("placa"),
            rs.getString("marca"),
            rs.getString("modelo"),
            rs.getBigDecimal("capacidad_carga"),
            rs.getString("estado_vehiculo")
        );
    }
}
