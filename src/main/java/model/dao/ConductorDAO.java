package panaderia.model.dao;

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.Conductor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConductorDAO {

    public int insertar(Conductor c) throws SQLException {
        String sql = "INSERT INTO Conductor "
                   + "(primer_nombre, primer_apellido, segundo_apellido, telefono, disponibilidad) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getPrimerNombre());
            ps.setString(2, c.getPrimerApellido());
            ps.setString(3, c.getSegundoApellido());
            ps.setString(4, c.getTelefono());
            ps.setString(5, Conductor.DISP_DISPONIBLE);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    public void actualizar(Conductor c) throws SQLException {
        String sql = "UPDATE Conductor SET primer_nombre=?, primer_apellido=?, "
                   + "segundo_apellido=?, telefono=? WHERE id_conductor=?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, c.getPrimerNombre());
            ps.setString(2, c.getPrimerApellido());
            ps.setString(3, c.getSegundoApellido());
            ps.setString(4, c.getTelefono());
            ps.setInt(5, c.getIdConductor());
            ps.executeUpdate();
        }
    }

    public void actualizarDisponibilidad(int id, String disponibilidad) throws SQLException {
        String sql = "UPDATE Conductor SET disponibilidad = ? WHERE id_conductor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, disponibilidad);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public Conductor buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Conductor WHERE id_conductor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<Conductor> listarTodos() throws SQLException {
        List<Conductor> lista = new ArrayList<>();
        String sql = "SELECT * FROM Conductor ORDER BY primer_apellido, primer_nombre";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Conductor> listarDisponibles() throws SQLException {
        List<Conductor> lista = new ArrayList<>();
        String sql = "SELECT * FROM Conductor WHERE disponibilidad = ? "
                   + "ORDER BY primer_apellido, primer_nombre";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, Conductor.DISP_DISPONIBLE);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Conductor WHERE id_conductor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Conductor mapear(ResultSet rs) throws SQLException {
        return new Conductor(
            rs.getInt("id_conductor"),
            rs.getString("primer_nombre"),
            rs.getString("primer_apellido"),
            rs.getString("segundo_apellido"),
            rs.getString("telefono"),
            rs.getString("disponibilidad")
        );
    }
}
