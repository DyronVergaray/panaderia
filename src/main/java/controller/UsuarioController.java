package panaderia.controller;

/**
 * UsuarioController.java
 * ----------------------
 * Controlador de la capa de negocio para la gestion de usuarios.
 * Se encarga de:
 *   - Autenticar usuarios (login) comparando el hash MD5 de la contrasena.
 *   - Mantener la sesion activa del usuario mediante una variable estatica.
 *   - Registrar nuevos clientes con todas sus validaciones de negocio.
 *   - Registrar nuevos administradores (solo un admin puede crear otro admin).
 *   - Generar el hash MD5 de las contrasenas antes de guardarlas.
 *
 * La sesion se guarda en usuarioActual (variable estatica) para que
 * cualquier parte de la aplicacion pueda saber quien esta logueado.
 * Al cerrar sesion se limpia esta variable.
 */

import panaderia.model.dao.CarritoDAO;
import panaderia.model.dao.UsuarioDAO;
import panaderia.model.entities.UsuarioPerfil;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.sql.SQLException;

public class UsuarioController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final CarritoDAO carritoDAO = new CarritoDAO();

    // Variable estatica que almacena el usuario actualmente en sesion
    private static UsuarioPerfil usuarioActual = null;

    /** Devuelve el usuario actualmente logueado en el sistema. */
    public static UsuarioPerfil getUsuarioActual() { return usuarioActual; }

    /** Cierra la sesion limpiando el usuario activo. */
    public static void cerrarSesion() { usuarioActual = null; }

    /**
     * Autentica al usuario buscando por email y hash MD5 de la contrasena.
     * Si las credenciales son validas, guarda el usuario en sesion.
     * @return UsuarioPerfil autenticado, o null si las credenciales son incorrectas
     */
    public UsuarioPerfil login(String email, String password) throws SQLException {
        String hash = hashMD5(password); // convertir contrasena a hash antes de buscar
        UsuarioPerfil u = usuarioDAO.login(email, hash);
        if (u != null) usuarioActual = u; // guardar sesion si las credenciales son correctas
        return u;
    }

    /**
     * Registra un nuevo cliente con todas las validaciones de negocio:
     *   - Las contrasenas deben coincidir.
     *   - La contrasena debe tener al menos 6 caracteres.
     *   - El email no debe estar registrado previamente.
     *   - Nombre, apellido y email son obligatorios.
     * Al registrarse exitosamente, se crea un carrito activo para el nuevo cliente.
     *
     * @return null si el registro fue exitoso, o un mensaje de error si fallo
     */
    public String registrarCliente(String primerNombre, String primerApellido,
                                   String segundoApellido, String email,
                                   String direccion, String telefono,
                                   String password, String confirmPassword) throws SQLException {
        // Validaciones de negocio en orden de prioridad
        if (!password.equals(confirmPassword))
            return "Las contrasenas no coinciden.";
        if (password.length() < 6)
            return "La contrasena debe tener al menos 6 caracteres.";
        if (usuarioDAO.existeEmail(email))
            return "Ya existe una cuenta con ese correo.";
        if (primerNombre.isBlank() || primerApellido.isBlank() || email.isBlank())
            return "Nombre, apellido y correo son obligatorios.";

        // Construir el objeto usuario con los datos validados
        UsuarioPerfil u = new UsuarioPerfil();
        u.setTipoUsuario("cliente");
        u.setPrimerNombre(primerNombre.trim());
        u.setPrimerApellido(primerApellido.trim());
        u.setSegundoApellido(segundoApellido.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setDireccion(direccion.trim());
        u.setTelefono(telefono.trim());
        u.setPassword(hashMD5(password)); // guardar hash, nunca la contrasena en texto plano

        int idNuevo = usuarioDAO.registrar(u);
        if (idNuevo <= 0) return "Error al guardar el usuario.";

        // Crear el primer carrito activo del cliente para que pueda hacer pedidos
        carritoDAO.crear(idNuevo);
        return null; // null indica exito
    }

    /**
     * Registra un nuevo administrador. Solo puede ser llamado por un admin en sesion.
     * Validaciones:
     *   - El usuario en sesion debe ser admin.
     *   - Las contrasenas deben coincidir.
     *   - El email no debe estar registrado previamente.
     *
     * @return null si el registro fue exitoso, o un mensaje de error si fallo
     */
    public String registrarAdmin(String primerNombre, String primerApellido,
                                 String segundoApellido, String email,
                                 String telefono, String password,
                                 String confirmPassword) throws SQLException {
        // Solo un admin puede crear otro admin
        if (usuarioActual == null || !usuarioActual.isAdmin())
            return "Solo un administrador puede registrar otro administrador.";
        if (!password.equals(confirmPassword))
            return "Las contrasenas no coinciden.";
        if (usuarioDAO.existeEmail(email))
            return "Ya existe una cuenta con ese correo.";

        UsuarioPerfil u = new UsuarioPerfil();
        u.setTipoUsuario("admin");
        u.setPrimerNombre(primerNombre.trim());
        u.setPrimerApellido(primerApellido.trim());
        u.setSegundoApellido(segundoApellido.trim());
        u.setEmail(email.trim().toLowerCase());
        u.setDireccion(""); // los admins no tienen direccion de cliente
        u.setTelefono(telefono.trim());
        u.setPassword(hashMD5(password));

        int idNuevo = usuarioDAO.registrar(u);
        return idNuevo > 0 ? null : "Error al guardar el administrador.";
    }

    /**
     * Genera el hash MD5 de un texto (usado para contrasenas).
     * El resultado es una cadena hexadecimal de 32 caracteres.
     * Es publico y estatico para que pueda usarse desde cualquier clase.
     */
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
