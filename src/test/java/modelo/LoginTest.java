package modelo;

import controlador.UsuarioControlador;
import java.sql.SQLException;
import modelo.dao.UsuarioDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas del inicio de sesion (UsuarioControlador.iniciarSesion).
 * Se usa un DAO falso que simula la tabla usuario, asi no se necesita MySQL.
 */
class LoginTest {

    /** DAO falso: tiene un unico usuario registrado y registra con que datos lo consultaron. */
    static class UsuarioDAOFalso extends UsuarioDAO {
        String estadoDelUsuario = "Activo";
        boolean fallaLaBaseDeDatos = false;
        int consultas = 0;
        String ultimoUsuario;
        String ultimaContrasena;

        @Override
        public Usuario validarCredenciales(String nombreUsuario, String contrasena) throws SQLException {
            consultas++;
            ultimoUsuario = nombreUsuario;
            ultimaContrasena = contrasena;
            if (fallaLaBaseDeDatos) {
                throw new SQLException("Sin conexion a la base de datos");
            }
            if ("admin".equals(nombreUsuario) && "1234".equals(contrasena)) {
                return new Usuario(1, "admin", null, "Administrador", estadoDelUsuario);
            }
            return null;
        }
    }

    private UsuarioDAOFalso dao;
    private UsuarioControlador controlador;

    @BeforeEach
    void preparar() {
        dao = new UsuarioDAOFalso();
        controlador = new UsuarioControlador(dao);
    }

    @Test
    @DisplayName("CP-LOGIN-01: credenciales correctas devuelven el usuario")
    void credencialesCorrectas() throws SQLException {
        Usuario u = controlador.iniciarSesion("admin", "1234");
        assertNotNull(u);
        assertEquals("admin", u.getNombreUsuario());
        assertEquals("Administrador", u.getRol());
    }

    @Test
    @DisplayName("CP-LOGIN-02: contrasena incorrecta devuelve null")
    void contrasenaIncorrecta() throws SQLException {
        assertNull(controlador.iniciarSesion("admin", "9999"));
    }

    @Test
    @DisplayName("CP-LOGIN-03: usuario que no existe devuelve null")
    void usuarioInexistente() throws SQLException {
        assertNull(controlador.iniciarSesion("fantasma", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-04: usuario Inactivo no puede iniciar sesion")
    void usuarioInactivo() throws SQLException {
        dao.estadoDelUsuario = "Inactivo";
        assertNull(controlador.iniciarSesion("admin", "1234"));
    }

    @ParameterizedTest(name = "CP-LOGIN-05: estado \"{0}\" tambien se bloquea")
    @ValueSource(strings = {"inactivo", "INACTIVO", "Inactivo"})
    void inactivoSinImportarMayusculas(String estado) throws SQLException {
        dao.estadoDelUsuario = estado;
        assertNull(controlador.iniciarSesion("admin", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-06: usuario Activo puede iniciar sesion")
    void usuarioActivo() throws SQLException {
        dao.estadoDelUsuario = "Activo";
        assertNotNull(controlador.iniciarSesion("admin", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-07: usuario sin estado registrado (null) puede entrar")
    void estadoNulo() throws SQLException {
        dao.estadoDelUsuario = null;
        assertNotNull(controlador.iniciarSesion("admin", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-08: el controlador consulta al DAO con los datos recibidos")
    void pasaLosDatosAlDao() throws SQLException {
        controlador.iniciarSesion("admin", "1234");
        assertEquals(1, dao.consultas);
        assertEquals("admin", dao.ultimoUsuario);
        assertEquals("1234", dao.ultimaContrasena);
    }

    @Test
    @DisplayName("CP-LOGIN-09: si falla la base de datos el error se propaga")
    void fallaLaBaseDeDatos() {
        dao.fallaLaBaseDeDatos = true;
        assertThrows(SQLException.class, () -> controlador.iniciarSesion("admin", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-10: usuario con espacios extra no coincide (no se recorta)")
    void usuarioConEspaciosNoCoincide() throws SQLException {
        assertNull(controlador.iniciarSesion("admin ", "1234"));
        assertNull(controlador.iniciarSesion(" admin", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-11: contrasena con espacios extra no coincide")
    void contrasenaConEspaciosNoCoincide() throws SQLException {
        assertNull(controlador.iniciarSesion("admin", " 1234"));
        assertNull(controlador.iniciarSesion("admin", "1234 "));
    }

    @Test
    @DisplayName("CP-LOGIN-12: el usuario distingue mayusculas")
    void usuarioDistingueMayusculas() throws SQLException {
        assertNull(controlador.iniciarSesion("Admin", "1234"));
        assertNull(controlador.iniciarSesion("ADMIN", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-13: datos nulos o vacios no inician sesion")
    void datosNulosOVacios() throws SQLException {
        assertNull(controlador.iniciarSesion(null, "1234"));
        assertNull(controlador.iniciarSesion("admin", null));
        assertNull(controlador.iniciarSesion("", ""));
        assertNull(controlador.iniciarSesion("   ", "   "));
    }

    @Test
    @DisplayName("CP-LOGIN-14: un usuario inactivo igual se consulta una sola vez en el DAO")
    void inactivoConsultaUnaVez() throws SQLException {
        dao.estadoDelUsuario = "Inactivo";
        controlador.iniciarSesion("admin", "1234");
        assertEquals(1, dao.consultas);
    }

    @Test
    @DisplayName("CP-LOGIN-15: cada intento consulta el DAO (no hay cache)")
    void cadaIntentoConsultaElDao() throws SQLException {
        controlador.iniciarSesion("admin", "9999");
        controlador.iniciarSesion("admin", "1234");
        assertEquals(2, dao.consultas);
    }

    @Test
    @DisplayName("CP-LOGIN-16: devuelve el usuario con id y estado correctos")
    void devuelveIdYEstado() throws SQLException {
        Usuario u = controlador.iniciarSesion("admin", "1234");
        assertEquals(1, u.getIdUsuario());
        assertEquals("Activo", u.getEstado());
    }

    @Test
    @DisplayName("CP-LOGIN-17: estado vacio no bloquea el acceso")
    void estadoVacioNoBloquea() throws SQLException {
        dao.estadoDelUsuario = "";
        assertNotNull(controlador.iniciarSesion("admin", "1234"));
    }

    @Test
    @DisplayName("CP-LOGIN-18: contrasena incorrecta no devuelve usuario aunque este inactivo")
    void incorrectaEInactivo() throws SQLException {
        dao.estadoDelUsuario = "Inactivo";
        assertNull(controlador.iniciarSesion("admin", "9999"));
    }
}
