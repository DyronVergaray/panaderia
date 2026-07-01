package panaderia.model.dao;

import panaderia.model.db.ConnectionManager;
import panaderia.model.entities.UsuarioPerfil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    // Registra un nuevo usuario y devuelve el id generado
    public int registrar(UsuarioPerfil u) throws SQLException {
        String sql = "INSERT INTO Usuario_Perfil "
                   + "(id_cliente, tipo_usuario, primer_nombre, primer_apellido, "
                   + "segundo_apellido, email, direccion, telefono, password) "
                   + "VALUES (NEXT VALUE FOR seq_cliente, ?, ?, ?, ?, ?, ?, ?, ?) ";
        // Nota: ajusta el mecanismo de auto-id según tu BD
        // Aquí usamos IDENTITY o secuencia según corresponda.
        // Alternativa con IDENTITY:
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
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return -1;
    }

    // Login: busca por email y password (hash)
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

    public List<UsuarioPerfil> listarAdmins() throws SQLException {
        List<UsuarioPerfil> lista = new ArrayList<>();
        String sql = "SELECT * FROM Usuario_Perfil WHERE tipo_usuario = 'admin'";
        try (Statement st = ConnectionManager.getConnection().createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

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
