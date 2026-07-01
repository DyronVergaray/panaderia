package panaderia.model.dao;

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.Vehiculo;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VehiculoDAO {

    public int insertar(Vehiculo v) throws SQLException {
        String sql = "INSERT INTO Vehiculo (placa, marca, modelo, capacidad_carga, estado_vehiculo) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, v.getPlaca());
            ps.setString(2, v.getMarca());
            ps.setString(3, v.getModelo());
            ps.setBigDecimal(4, v.getCapacidadCarga());
            ps.setString(5, Vehiculo.ESTADO_DISPONIBLE);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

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

    public void actualizarEstado(int id, String estado) throws SQLException {
        String sql = "UPDATE Vehiculo SET estado_vehiculo = ? WHERE id_vehiculo = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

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

    public List<Vehiculo> listarTodos() throws SQLException {
        List<Vehiculo> lista = new ArrayList<>();
        String sql = "SELECT * FROM Vehiculo ORDER BY placa";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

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

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Vehiculo WHERE id_vehiculo = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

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
