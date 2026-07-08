package panaderia.model.dao;

/**
 * UsuarioDAO.java
 * ---------------
 * Objeto de Acceso a Datos para la tabla Usuario_Perfil.
 * Provee todas las operaciones de base de datos relacionadas con usuarios:
 * registro, autenticacion por email y hash de contrasena, busqueda por ID,
 * verificacion de email duplicado y listado de administradores.
 *
 * El metodo registrar usa IDENTITY de SQL Server para autogenerar el ID
 * y recupera el valor generado con RETURN_GENERATED_KEYS.
 */

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.UsuarioPerfil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    /**
     * Inserta un nuevo usuario en la base de datos.
     * Usa IDENTITY para el id_cliente; devuelve el ID generado.
     * @return ID del nuevo usuario, o -1 si fallo la insercion
     */
    public int registrar(UsuarioPerfil u) throws SQLException {
        String sqlIdentity = "INSERT INTO Usuario_Perfil "
                + "(tipo_usuario, primer_nombre, primer_apellido, "
                + "segundo_apellido, email, direccion, telefono, password) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = ConnectionManager.getConnection()
                .prepareStatement(sqlIdentity, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getTipoUsuario());
            ps.setString(2, u.getPrimerNombre());
            ps.setString(3, u.getPrimerApellido());
            ps.setString(4, u.getSegundoApellido());
            ps.setString(5, u.getEmail());
            ps.setString(6, u.getDireccion());
            ps.setString(7, u.getTelefono());
            ps.setString(8, u.getPassword());
            ps.executeUpdate();
            // Recuperar el ID autogenerado por IDENTITY
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    /**
     * Autentica al usuario buscando por email y hash MD5 de la contrasena.
     * @return UsuarioPerfil si las credenciales son correctas, null si no coinciden
     */
    public UsuarioPerfil login(String email, String passwordHash) throws SQLException {
        String sql = "SELECT * FROM Usuario_Perfil WHERE email = ? AND password = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    /**
     * Verifica si ya existe un usuario registrado con ese email.
     * Se usa durante el registro para evitar duplicados.
     * @return true si el email ya esta en uso
     */
    public boolean existeEmail(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Usuario_Perfil WHERE email = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        }
        return false;
    }

    /**
     * Busca un usuario por su ID.
     * @return UsuarioPerfil encontrado, o null si no existe
     */
    public UsuarioPerfil buscarPorId(int id) throws SQLException {
        String sql = "SELECT * FROM Usuario_Perfil WHERE id_cliente = ?";
        try (PreparedStatement ps = ConnectionManager.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    /**
     * Lista todos los usuarios con tipo_usuario = 'admin'.
     * Utilizado para la gestion interna de administradores.
     */
    public List<UsuarioPerfil> listarAdmins() throws SQLException {
        List<UsuarioPerfil> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuario_Perfil WHERE tipo_usuario = 'admin'";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    /**
     * Convierte una fila del ResultSet en un objeto UsuarioPerfil.
     * Se llama internamente desde todos los metodos de consulta.
     */
    private UsuarioPerfil mapear(ResultSet rs) throws SQLException {
        UsuarioPerfil u = new UsuarioPerfil();
        u.setIdCliente(rs.getInt("id_cliente"));
        u.setTipoUsuario(rs.getString("tipo_usuario"));
        u.setPrimerNombre(rs.getString("primer_nombre"));
        u.setPrimerApellido(rs.getString("primer_apellido"));
        u.setSegundoApellido(rs.getString("segundo_apellido"));
        u.setEmail(rs.getString("email"));
        u.setDireccion(rs.getString("direccion"));
        u.setTelefono(rs.getString("telefono"));
        u.setPassword(rs.getString("password"));
        return u;
    }
}
