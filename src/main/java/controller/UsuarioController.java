package panaderia.controller;

import panaderia.model.dao.CarritoDAO;
import panaderia.model.dao.UsuarioDAO;
import panaderia.model.entities.UsuarioPerfil;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class UsuarioController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CarritoDAO carritoDAO = new CarritoDAO();

    // Usuario en sesión activa
    private static UsuarioPerfil usuarioActual = null;

    public static UsuarioPerfil getUsuarioActual() { return usuarioActual; }
    public static void cerrarSesion()              { usuarioActual = null; }

    /**
     * Intenta autenticar al usuario.
     * @return el usuario si las credenciales son correctas, null si no.
     */
    public UsuarioPerfil login(String email, String password) throws SQLException {
        String hash = hashMD5(password);
        UsuarioPerfil u = usuarioDAO.login(email, hash);
        if (u != null) usuarioActual = u;
        return u;
    }

    /**
     * Registra un nuevo cliente.
     * Solo se puede llamar sin sesión activa (autoregistro).
     * Después del registro crea automáticamente un carrito activo.
     */
    public String registrarCliente(String primerNombre, String primerApellido,
                                   String segundoApellido, String email,
                                   String direccion, String telefono,
                                   String password, String confirmPassword) throws SQLException {
        if (!password.equals(confirmPassword))
            return "Las contraseñas no coinciden.";
        if (password.length() < 6)
            return "La contraseña debe tener al menos 6 caracteres.";
        if (usuarioDAO.existeEmail(email))
            return "Ya existe una cuenta con ese correo.";
        if (primerNombre.isBlank() || primerApellido.isBlank() || email.isBlank())
            return "Nombre, apellido y correo son obligatorios.";

        UsuarioPerfil u = new UsuarioPerfil();
        u.setTipoUsuario("cliente");
        u.setPrimerNombre(primerNombre.trim());
        u.setPrimerApellido(primerApellido.trim());
        u.setSegundoApellido(segundoApellido.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setDireccion(direccion.trim());
        u.setTelefono(telefono.trim());
        u.setPassword(hashMD5(password));

        int idNuevo = usuarioDAO.registrar(u);
        if (idNuevo <= 0) return "Error al guardar el usuario.";

        // Crear carrito inicial
        carritoDAO.crear(idNuevo);
        return null; // null = éxito
    }

    /**
     * Registra un nuevo admin. Solo puede ser llamado por un admin en sesión.
     */
    public String registrarAdmin(String primerNombre, String primerApellido,
                                 String segundoApellido, String email,
                                 String telefono, String password,
                                 String confirmPassword) throws SQLException {
        if (usuarioActual == null || !usuarioActual.isAdmin())
            return "Solo un administrador puede registrar otro administrador.";
        if (!password.equals(confirmPassword))
            return "Las contraseñas no coinciden.";
        if (usuarioDAO.existeEmail(email))
            return "Ya existe una cuenta con ese correo.";

        UsuarioPerfil u = new UsuarioPerfil();
        u.setTipoUsuario("admin");
        u.setPrimerNombre(primerNombre.trim());
        u.setPrimerApellido(primerApellido.trim());
        u.setSegundoApellido(segundoApellido.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setDireccion("");
        u.setTelefono(telefono.trim());
        u.setPassword(hashMD5(password));

        int idNuevo = usuarioDAO.registrar(u);
        return idNuevo > 0 ? null : "Error al guardar el administrador.";
    }

    // ── Utilidades ────────────────────────────────────────────────────────────

    public static String hashMD5(String texto) {
        try {
            MessageDigest md = MessageDigest.getInstance("MD5");
            byte[] bytes = md.digest(texto.getBytes());
            StringBuilder sb = new StringBuilder();
            for (byte b : bytes) sb.append(String.format("%02x", b));
            return sb.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("MD5 no disponible", e);
        }
    }
}
