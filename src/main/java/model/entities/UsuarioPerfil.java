package panaderia.model.entities;

/**
 * UsuarioPerfil.java
 * ------------------
 * Entidad que representa a un usuario del sistema (cliente o administrador).
 * Mapea la tabla Usuario_Perfil de la base de datos.
 *
 * El campo tipoUsuario determina los permisos:
 *   - "cliente" : accede al catalogo y puede hacer pedidos.
 *   - "admin"   : gestiona pedidos, conductores, vehiculos, proveedores y productos.
 *
 * La contrasena se almacena como hash MD5 en la base de datos,
 * nunca en texto plano.
 */
public class UsuarioPerfil {

    private int    idCliente;
    private String tipoUsuario;     // "cliente" o "admin"
    private String primerNombre;
    private String primerApellido;
    private String segundoApellido;
    private String email;
    private String direccion;
    private String telefono;
    private String password;        // hash MD5 de la contrasena real

    public UsuarioPerfil() {}

    public UsuarioPerfil(int idCliente, String tipoUsuario, String primerNombre,
                         String primerApellido, String segundoApellido,
                         String email, String direccion, String telefono, String password) {
        this.idCliente       = idCliente;
        this.tipoUsuario     = tipoUsuario;
        this.primerNombre    = primerNombre;
        this.primerApellido  = primerApellido;
        this.segundoApellido = segundoApellido;
        this.email           = email;
        this.direccion       = direccion;
        this.telefono        = telefono;
        this.password        = password;
    }

    // ── Getters y Setters ─────────────────────────────────────────────────────

    public int    getIdCliente()               { return idCliente; }
    public void   setIdCliente(int v)          { this.idCliente = v; }

    public String getTipoUsuario()             { return tipoUsuario; }
    public void   setTipoUsuario(String v)     { this.tipoUsuario = v; }

    public String getPrimerNombre()            { return primerNombre; }
    public void   setPrimerNombre(String v)    { this.primerNombre = v; }

    public String getPrimerApellido()          { return primerApellido; }
    public void   setPrimerApellido(String v)  { this.primerApellido = v; }

    public String getSegundoApellido()         { return segundoApellido; }
    public void   setSegundoApellido(String v) { this.segundoApellido = v; }

    public String getEmail()                   { return email; }
    public void   setEmail(String v)           { this.email = v; }

    public String getDireccion()               { return direccion; }
    public void   setDireccion(String v)       { this.direccion = v; }

    public String getTelefono()                { return telefono; }
    public void   setTelefono(String v)        { this.telefono = v; }

    public String getPassword()                { return password; }
    public void   setPassword(String v)        { this.password = v; }

    /**
     * Indica si el usuario tiene permisos de administrador.
     * @return true si tipo_usuario es "admin" (sin distinguir mayusculas)
     */
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(tipoUsuario);
    }

    /** Muestra nombre completo al usar el objeto en listas o combos. */
    @Override
    public String toString() {
        return primerNombre + " " + primerApellido;
    }
}
