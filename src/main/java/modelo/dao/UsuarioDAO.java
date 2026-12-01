package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.Conexion;
import modelo.Usuario;
import org.mindrot.jbcrypt.BCrypt;

public class UsuarioDAO {

    // Método para listar y filtrar los usuarios registrados según el nombre de usuario (búsqueda parcial utilizando LIKE)
    public List<Usuario> listar(String filtro) throws SQLException {

        List<Usuario> lista = new ArrayList<>();

        // Sentencia SQL para consultar el ID, nombre de usuario, rol y estado de la tabla usuario filtrando por nombre
        String sql = "SELECT idusuario, nombre_usuario, rol, estado FROM usuario "
                + "WHERE nombre_usuario LIKE ? ORDER BY idusuario";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + filtro + "%");

            try (ResultSet rs = ps.executeQuery()) {
                // Recorre cada registro obtenido, lo mapea a un objeto Usuario y lo añade a la lista
                while (rs.next()) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("idusuario"));
                    u.setNombreUsuario(rs.getString("nombre_usuario"));
                    u.setRol(rs.getString("rol"));
                    u.setEstado(rs.getString("estado"));
                    lista.add(u);
                }
            }
        }

        return lista;
    }

    // Método para insertar un nuevo usuario en la base de datos (incluyendo credenciales de acceso, rol y estado)
    public void insertar(Usuario u) throws SQLException {

        // Sentencia SQL para registrar un nuevo usuario con su nombre, contraseña, rol y estado
        String sql = "INSERT INTO usuario (nombre_usuario, contraseña, rol, estado) VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, u.getNombreUsuario());
            ps.setString(2, BCrypt.hashpw(u.getContrasena(), BCrypt.gensalt())); // Se guarda el hash, nunca el texto plano
            ps.setString(3, u.getRol());
            ps.setString(4, u.getEstado());
            ps.executeUpdate();
        }
    }

    // Método para actualizar los datos de un usuario existente, permitiendo decidir opcionalmente si se modifica también la contraseña
    public void actualizar(Usuario u, boolean cambiarContrasena) throws SQLException {

        // Sentencia SQL condicional que incluye la contraseña en la actualización solo si se requiere cambiarla
        String sql = cambiarContrasena
                ? "UPDATE usuario SET nombre_usuario = ?, contraseña = ?, rol = ?, estado = ? WHERE idusuario = ?"
                : "UPDATE usuario SET nombre_usuario = ?, rol = ?, estado = ? WHERE idusuario = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            // Asigna los parámetros correspondientes según se vaya a actualizar o no la contraseña
            if (cambiarContrasena) {
                ps.setString(1, u.getNombreUsuario());
                ps.setString(2, BCrypt.hashpw(u.getContrasena(), BCrypt.gensalt())); // Se guarda el hash, nunca el texto plano
                ps.setString(3, u.getRol());
                ps.setString(4, u.getEstado());
                ps.setInt(5, u.getIdUsuario());
            } else {
                ps.setString(1, u.getNombreUsuario());
                ps.setString(2, u.getRol());
                ps.setString(3, u.getEstado());
                ps.setInt(4, u.getIdUsuario());
            }

            ps.executeUpdate();
        }
    }

    // Método para eliminar un usuario de la base de datos a partir de su ID único
    public void eliminar(int idUsuario) throws SQLException {

        // Sentencia SQL para borrar el registro del usuario según su identificador
        String sql = "DELETE FROM usuario WHERE idusuario = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);
            ps.executeUpdate();
        }
    }

    // Método para validar las credenciales de inicio de sesión (nombre de usuario y contraseña), retornando el objeto Usuario si son correctas o null en caso contrario
    public Usuario validarCredenciales(String nombreUsuario, String contrasena) throws SQLException {

        // Se busca solo por nombre de usuario; la contraseña se compara contra el hash guardado
        String sql = "SELECT idusuario, nombre_usuario, contraseña, rol, estado FROM usuario "
                + "WHERE nombre_usuario = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, nombreUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && contrasenaCoincide(con, rs.getInt("idusuario"), contrasena, rs.getString("contraseña"))) {
                    Usuario u = new Usuario();
                    u.setIdUsuario(rs.getInt("idusuario"));
                    u.setNombreUsuario(rs.getString("nombre_usuario"));
                    u.setRol(rs.getString("rol"));
                    u.setEstado(rs.getString("estado"));
                    return u;
                }
                return null;
            }
        }
    }

    // Compara la contraseña ingresada con la guardada. Si la guardada aún está en texto plano
    // (usuarios creados antes del cambio a BCrypt), la acepta una última vez y la convierte a hash.
    private boolean contrasenaCoincide(Connection con, int idUsuario, String ingresada, String guardada) throws SQLException {
        if (ingresada == null || guardada == null) {
            return false;
        }
        if (guardada.startsWith("$2")) {
            try {
                return BCrypt.checkpw(ingresada, guardada);
            } catch (IllegalArgumentException ex) {
                return false; // Hash con formato inválido
            }
        }
        if (!guardada.equals(ingresada)) {
            return false;
        }
        try (PreparedStatement up = con.prepareStatement("UPDATE usuario SET contraseña = ? WHERE idusuario = ?")) {
            up.setString(1, BCrypt.hashpw(ingresada, BCrypt.gensalt()));
            up.setInt(2, idUsuario);
            up.executeUpdate();
        }
        return true;
    }

    // Método para contar los administradores activos registrados, sin tener en cuenta al usuario indicado (se usa para proteger al último administrador activo)
    public int contarAdministradoresActivos(int excluirId) throws SQLException {

        // Sentencia SQL que cuenta usuarios con rol Administrador y estado Activo distintos al excluido
        String sql = "SELECT COUNT(*) FROM usuario "
                + "WHERE rol = 'Administrador' AND estado = 'Activo' AND idusuario <> ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, excluirId);

            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    // Método para saber si un usuario, tal como está actualmente en la base de datos, es un administrador activo
    public boolean esAdministradorActivo(int idUsuario) throws SQLException {

        // Sentencia SQL que busca al usuario por ID solo si es Administrador y está Activo
        String sql = "SELECT 1 FROM usuario "
                + "WHERE idusuario = ? AND rol = 'Administrador' AND estado = 'Activo'";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idUsuario);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
