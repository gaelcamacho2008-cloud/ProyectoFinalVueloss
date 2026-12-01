package modelo;

import controlador.UsuarioControlador;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import modelo.dao.UsuarioDAO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de las validaciones de UsuarioControlador que se ejecutan ANTES de
 * tocar la base de datos, por eso no necesitan MySQL.
 */
class UsuarioControladorTest {

    private final UsuarioControlador controlador = new UsuarioControlador();

    private Usuario usuario(String nombre, String clave, String rol) {
        return new Usuario(1, nombre, clave, rol, "Activo");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void guardarRechazaNombreVacio(String nombre) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarUsuario(usuario(nombre, "1234", "Administrador")));
        assertTrue(e.getMessage().contains("nombre de usuario"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void guardarRechazaRolVacio(String rol) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarUsuario(usuario("ana", "1234", rol)));
        assertTrue(e.getMessage().contains("rol"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void guardarRechazaContrasenaVacia(String clave) {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controlador.guardarUsuario(usuario("ana", clave, "Administrador")));
        assertTrue(e.getMessage().contains("contraseña"));
    }

    @Test
    void actualizarRechazaNombreVacio() {
        assertThrows(IllegalArgumentException.class,
                () -> controlador.actualizarUsuario(usuario("  ", "1234", "Administrador"), false));
    }

    @Test
    void actualizarRechazaRolNulo() {
        assertThrows(IllegalArgumentException.class,
                () -> controlador.actualizarUsuario(usuario("ana", "1234", null), false));
    }

    @Test
    void actualizarExigeContrasenaSoloSiSeQuiereCambiar() {
        // Con cambiarContrasena = true, una contraseña vacía debe rechazarse
        assertThrows(IllegalArgumentException.class,
                () -> controlador.actualizarUsuario(usuario("ana", "", "Administrador"), true));
    }

    // ===== Pruebas con DAO falso: regla "siempre debe haber un administrador activo" =====

    /** DAO falso: no usa MySQL; registra que operaciones se ejecutaron. */
    static class DaoFalso extends UsuarioDAO {
        boolean esAdminActivo = true;     // el usuario consultado es administrador activo
        int otrosAdminsActivos = 0;       // cuantos otros administradores activos existen
        boolean falla = false;
        int insertados, actualizados, eliminados, consultasProteccion;
        boolean ultimoCambiarContrasena;
        String ultimoFiltro;

        @Override
        public boolean esAdministradorActivo(int id) throws SQLException {
            consultasProteccion++;
            if (falla) throw new SQLException("Sin conexion");
            return esAdminActivo;
        }

        @Override
        public int contarAdministradoresActivos(int excluirId) {
            return otrosAdminsActivos;
        }

        @Override
        public void insertar(Usuario u) { insertados++; }

        @Override
        public void actualizar(Usuario u, boolean cambiarContrasena) {
            actualizados++;
            ultimoCambiarContrasena = cambiarContrasena;
        }

        @Override
        public void eliminar(int id) { eliminados++; }

        @Override
        public List<Usuario> listar(String filtro) {
            ultimoFiltro = filtro;
            return new ArrayList<>();
        }
    }

    private DaoFalso dao;
    private UsuarioControlador conDao;

    @BeforeEach
    void preparar() {
        dao = new DaoFalso();
        conDao = new UsuarioControlador(dao);
    }

    private Usuario usuario(String nombre, String clave, String rol, String estado) {
        return new Usuario(1, nombre, clave, rol, estado);
    }

    @Test
    void eliminarUltimoAdministradorActivoSeRechaza() {
        dao.esAdminActivo = true;
        dao.otrosAdminsActivos = 0;
        IllegalStateException e = assertThrows(IllegalStateException.class, () -> conDao.eliminarUsuario(1));
        assertTrue(e.getMessage().contains("al menos un administrador activo"));
        assertEquals(0, dao.eliminados);
    }

    @Test
    void eliminarAdministradorActivoSiHayOtrosSePermite() throws SQLException {
        dao.esAdminActivo = true;
        dao.otrosAdminsActivos = 1;
        conDao.eliminarUsuario(1);
        assertEquals(1, dao.eliminados);
    }

    @Test
    void eliminarUsuarioQueNoEsAdminActivoSePermite() throws SQLException {
        dao.esAdminActivo = false;
        dao.otrosAdminsActivos = 0;
        conDao.eliminarUsuario(2);
        assertEquals(1, dao.eliminados);
    }

    @Test
    void eliminarPropagaErrorDeBaseDeDatos() {
        dao.falla = true;
        assertThrows(SQLException.class, () -> conDao.eliminarUsuario(1));
        assertEquals(0, dao.eliminados);
    }

    @Test
    void quitarRolAdminAlUltimoAdministradorSeRechaza() {
        dao.esAdminActivo = true;
        dao.otrosAdminsActivos = 0;
        assertThrows(IllegalStateException.class,
                () -> conDao.actualizarUsuario(usuario("ana", "x", "Empleado", "Activo"), false));
        assertEquals(0, dao.actualizados);
    }

    @Test
    void inactivarAlUltimoAdministradorSeRechaza() {
        dao.esAdminActivo = true;
        dao.otrosAdminsActivos = 0;
        assertThrows(IllegalStateException.class,
                () -> conDao.actualizarUsuario(usuario("ana", "x", "Administrador", "Inactivo"), false));
        assertEquals(0, dao.actualizados);
    }

    @Test
    void quitarRolAdminSiHayOtrosAdministradoresSePermite() throws SQLException {
        dao.esAdminActivo = true;
        dao.otrosAdminsActivos = 2;
        conDao.actualizarUsuario(usuario("ana", "x", "Empleado", "Activo"), false);
        assertEquals(1, dao.actualizados);
    }

    @Test
    void seguirSiendoAdminActivoNoConsultaLaProteccion() throws SQLException {
        conDao.actualizarUsuario(usuario("ana", "x", "Administrador", "Activo"), false);
        assertEquals(1, dao.actualizados);
        assertEquals(0, dao.consultasProteccion);
    }

    @Test
    void rolAdministradorSeReconoceSinImportarMayusculasNiEspacios() throws SQLException {
        conDao.actualizarUsuario(usuario("ana", "x", " administrador ", "ACTIVO"), false);
        assertEquals(1, dao.actualizados);
        assertEquals(0, dao.consultasProteccion);
    }

    @Test
    void estadoNuloSeTrataComoNoActivoYConsultaLaProteccion() throws SQLException {
        dao.esAdminActivo = false;
        conDao.actualizarUsuario(usuario("ana", "x", "Administrador", null), false);
        assertEquals(1, dao.consultasProteccion);
        assertEquals(1, dao.actualizados);
    }

    @Test
    void actualizarUsuarioNormalNoBloqueaNada() throws SQLException {
        dao.esAdminActivo = false;
        conDao.actualizarUsuario(usuario("luis", "x", "Empleado", "Inactivo"), false);
        assertEquals(1, dao.actualizados);
    }

    @Test
    void actualizarSinCambiarContrasenaPermiteContrasenaNula() throws SQLException {
        conDao.actualizarUsuario(usuario("ana", null, "Administrador", "Activo"), false);
        assertFalse(dao.ultimoCambiarContrasena);
        assertEquals(1, dao.actualizados);
    }

    @Test
    void actualizarConCambioDeContrasenaLoIndicaAlDao() throws SQLException {
        conDao.actualizarUsuario(usuario("ana", "nueva-clave1", "Administrador", "Activo"), true);
        assertTrue(dao.ultimoCambiarContrasena);
    }

    @Test
    void guardarUsuarioValidoLlamaAlDao() throws SQLException {
        conDao.guardarUsuario(usuario("ana", "clave1234", "Empleado", "Activo"));
        assertEquals(1, dao.insertados);
    }

    @Test
    void guardarRechazaContrasenaMenorA8Caracteres() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> conDao.guardarUsuario(usuario("ana", "1234567", "Empleado", "Activo")));
        assertTrue(e.getMessage().contains("8 caracteres"));
        assertEquals(0, dao.insertados);
    }

    @Test
    void guardarUsuarioInvalidoNoLlegaAlDao() {
        assertThrows(IllegalArgumentException.class,
                () -> conDao.guardarUsuario(usuario("", "1234", "Empleado", "Activo")));
        assertThrows(IllegalArgumentException.class,
                () -> conDao.guardarUsuario(usuario("ana", "1234", "", "Activo")));
        assertThrows(IllegalArgumentException.class,
                () -> conDao.guardarUsuario(usuario("ana", "", "Empleado", "Activo")));
        assertEquals(0, dao.insertados);
    }

    @Test
    void guardarValidaPrimeroElNombreLuegoElRolYLuegoLaContrasena() {
        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> conDao.guardarUsuario(usuario(null, null, null, "Activo")));
        assertTrue(e.getMessage().contains("nombre de usuario"));
        e = assertThrows(IllegalArgumentException.class,
                () -> conDao.guardarUsuario(usuario("ana", null, null, "Activo")));
        assertTrue(e.getMessage().contains("rol"));
    }

    @Test
    void listarPasaElFiltroAlDao() throws SQLException {
        conDao.listarUsuarios("ana");
        assertEquals("ana", dao.ultimoFiltro);
    }
}
