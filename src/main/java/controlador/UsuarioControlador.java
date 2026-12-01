package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.Auditoria;
import modelo.Usuario;
import modelo.dao.UsuarioDAO;

public class UsuarioControlador {

    // Instancia del DAO para gestionar las operaciones de usuarios en la base de datos
    private final UsuarioDAO usuarioDAO;

    // Constructor por defecto: usa el DAO real conectado a la base de datos (el programa funciona igual que antes)
    public UsuarioControlador() {
        this(new UsuarioDAO());
    }

    // Constructor que recibe el DAO; permite reemplazarlo por uno falso en las pruebas unitarias
    public UsuarioControlador(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    // Nombre del rol que se considera administrador
    private static final String ROL_ADMINISTRADOR = "Administrador";

    // Método para listar los usuarios registrados, permitiendo aplicar un filtro de búsqueda textual
    public List<Usuario> listarUsuarios(String filtro) throws SQLException {
        return usuarioDAO.listar(filtro);
    }

    // Método para registrar un nuevo usuario previa validación de sus datos y exigiendo contraseña
    public void guardarUsuario(Usuario usuario) throws SQLException {
        validar(usuario, true);
        usuarioDAO.insertar(usuario);
        Auditoria.info("Usuario creado: " + usuario.getNombreUsuario() + " (rol " + usuario.getRol() + ")");
    }

    // Método para actualizar la información de un usuario existente, indicando si se requiere actualizar también la contraseña
    public void actualizarUsuario(Usuario usuario, boolean cambiarContrasena) throws SQLException {
        validar(usuario, cambiarContrasena);

        // Determina si, después del cambio, el usuario seguirá siendo administrador activo
        boolean seguiraSiendoAdminActivo = ROL_ADMINISTRADOR.equalsIgnoreCase(usuario.getRol().trim())
                && "Activo".equalsIgnoreCase(usuario.getEstado());

        // Si deja de ser administrador activo, se verifica que no sea el último
        if (!seguiraSiendoAdminActivo) {
            protegerUltimoAdministrador(usuario.getIdUsuario());
        }

        usuarioDAO.actualizar(usuario, cambiarContrasena);
        Auditoria.info("Usuario actualizado: " + usuario.getNombreUsuario()
                + (cambiarContrasena ? " (con cambio de contraseña)" : ""));
    }

    // Método privado auxiliar para validar que el nombre de usuario, el rol y (de ser requerido) la contraseña no estén vacíos
    private void validar(Usuario u, boolean exigirContrasena) {
        requerir(u.getNombreUsuario(), "El nombre de usuario");
        requerir(u.getRol(), "El rol");
        if (exigirContrasena) {
            requerir(u.getContrasena(), "La contraseña");
            if (u.getContrasena().trim().length() < 8) {
                throw new IllegalArgumentException("La contraseña debe tener al menos 8 caracteres");
            }
        }
    }

    // Método privado estático auxiliar para comprobar que un valor de texto no sea nulo, esté vacío o contenga solo espacios
    private static void requerir(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío ni solo espacios");
        }
    }

    // Método para eliminar un usuario de la base de datos haciendo uso de su identificador único (ID)
    public void eliminarUsuario(int idUsuario) throws SQLException {
        // Impide eliminar al último administrador activo
        protegerUltimoAdministrador(idUsuario);
        usuarioDAO.eliminar(idUsuario);
        Auditoria.info("Usuario eliminado: id=" + idUsuario);
    }

    // Método privado auxiliar que lanza una excepción si el usuario indicado es el único administrador activo que queda en el sistema
    private void protegerUltimoAdministrador(int idUsuario) throws SQLException {
        if (usuarioDAO.esAdministradorActivo(idUsuario)
                && usuarioDAO.contarAdministradoresActivos(idUsuario) == 0) {
            throw new IllegalStateException("Debe existir al menos un administrador activo en el sistema");
        }
    }

    // Método para autenticar y permitir el inicio de sesión verificando credenciales y comprobando que el estado no sea inactivo
    public Usuario iniciarSesion(String nombreUsuario, String contrasena) throws SQLException {

        Usuario u = usuarioDAO.validarCredenciales(nombreUsuario, contrasena);

        if (u == null) {
            return null;
        }
        if (u.getEstado() != null && u.getEstado().equalsIgnoreCase("Inactivo")) {
            return null;
        }
        return u;
    }
}
