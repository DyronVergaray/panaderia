package panaderia.model.dao;

/**
 * ConductorDAO.java
 * -----------------
 * Objeto de Acceso a Datos para la tabla Conductor.
 * Gestiona todas las operaciones de base de datos sobre conductores:
 * insertar, actualizar datos personales, cambiar disponibilidad,
 * buscar por ID, listar todos, listar solo los disponibles y eliminar.
 *
 * El metodo listarDisponibles() es el que usa el admin al asignar
 * recursos a un pedido aprobado, ya que solo muestra conductores
 * con disponibilidad = "Disponible".
 */

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.Conductor;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ConductorDAO {

    /**
     * Inserta un nuevo conductor en la base de datos.
     * La disponibilidad inicial siempre es "Disponible".
     * @return ID autogenerado del conductor, o -1 si fallo
     */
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
            ps.setString(5, Conductor.DISP_DISPONIBLE); // siempre arranca disponible
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Actualiza los datos personales del conductor (nombre, apellidos, telefono).
     * No modifica la disponibilidad; para eso existe actualizarDisponibilidad().
     */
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

    /**
     * Cambia la disponibilidad de un conductor.
     * Lo llama el AdminController (cambio manual: Disponible <-> No disponible)
     * y el PedidoController (cambio automatico: Disponible -> Ocupado -> Disponible).
     */
    public void actualizarDisponibilidad(int id, String disponibilidad) throws SQLException {
        String sql = "UPDATE Conductor SET disponibilidad = ? WHERE id_conductor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, disponibilidad);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    /**
     * Busca un conductor por su ID.
     * Usado para validar su disponibilidad antes de asignarlo a un pedido.
     * @return Conductor encontrado, o null si no existe
     */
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

    /**
     * Lista todos los conductores ordenados por apellido y nombre.
     * Lo usa el panel de gestion de conductores del admin.
     */
    public List<Conductor> listarTodos() throws SQLException {
        List<Conductor> lista = new ArrayList<>();
        String sql = "SELECT * FROM Conductor ORDER BY primer_apellido, primer_nombre";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /**
     * Lista solo los conductores con disponibilidad = "Disponible".
     * Lo usa el PedidoController al mostrar el combo de conductores
     * para asignar a un pedido aprobado.
     */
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

    /**
     * Elimina un conductor por su ID.
     * Solo debe llamarse si el conductor no tiene asignaciones activas.
     */
    public void eliminar(int id) throws SQLException {
        String sql = "DELETE FROM Conductor WHERE id_conductor = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    /** Convierte una fila del ResultSet en un objeto Conductor. */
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
