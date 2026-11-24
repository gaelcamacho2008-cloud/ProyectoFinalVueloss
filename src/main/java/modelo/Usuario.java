package modelo;

public class Usuario {

    // Identificador único del usuario en la base de datos
    private int idUsuario;
    // Nombre de usuario o login utilizado para la autenticación en el sistema
    private String nombreUsuario;
    // Contraseña de acceso cifrada o en texto plano del usuario
    private String contrasena;
    // Rol o nivel de permisos asignado al usuario dentro del sistema (ej. Administrador, Operador)
    private String rol;
    // Estado operativo actual de la cuenta de usuario (ej. Activo, Inactivo)
    private String estado;

    // Constructor vacío por defecto para la creación de objetos sin inicializar atributos
    public Usuario() {
    }

    // Constructor completo para inicializar todos los atributos del usuario (ID, nombre de usuario, contraseña, rol y estado)
    public Usuario(int idUsuario, String nombreUsuario, String contrasena, String rol, String estado) {
        this.idUsuario = idUsuario;
        this.nombreUsuario = nombreUsuario;
        this.contrasena = contrasena;
        this.rol = rol;
        this.estado = estado;
    }

    // Método para obtener el ID del usuario
    public int getIdUsuario() {
        return idUsuario;
    }

    // Método para establecer o modificar el ID del usuario
    public void setIdUsuario(int idUsuario) {
        this.idUsuario = idUsuario;
    }

    // Método para obtener el nombre de usuario
    public String getNombreUsuario() {
        return nombreUsuario;
    }

    // Método para establecer o modificar el nombre de usuario
    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    // Método para obtener la contraseña del usuario
    public String getContrasena() {
        return contrasena;
    }

    // Método para establecer o modificar la contraseña del usuario
    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    // Método para obtener el rol del usuario
    public String getRol() {
        return rol;
    }

    // Método para establecer o modificar el rol del usuario
    public void setRol(String rol) {
        this.rol = rol;
    }

    // Método para obtener el estado actual de la cuenta de usuario
    public String getEstado() {
        return estado;
    }

    // Método para establecer o modificar el estado actual de la cuenta de usuario
    public void setEstado(String estado) {
        this.estado = estado;
    }
}
