package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import modelo.Aerolinea;
import modelo.Avion;
import modelo.SeccionCabina;
import modelo.dao.AerolineaDAO;
import modelo.dao.AvionDAO;

public class AvionControlador {

    // Instancia del DAO para realizar las operaciones de base de datos relacionadas con los aviones
    private final AvionDAO avionDAO = new AvionDAO();

    // Instancia del DAO para gestionar la información de las aerolíneas vinculadas
    private final AerolineaDAO aerolineaDAO = new AerolineaDAO();

    // Método para listar los aviones en formato de mapa (ID y nombre/modelo) ideal para componentes de selección (combos/desplegables)
    public Map<Integer, String> listarAvionesParaCombo() throws SQLException {
        return avionDAO.listarParaCombo();
    }

    // Método para obtener una lista completa de todas las aerolíneas disponibles
    public List<Aerolinea> listarAerolineas() throws SQLException {
        return aerolineaDAO.listar();
    }

    // Método para buscar y retornar un avión específico basándose en su ID único
    public Avion obtenerAvion(int idAvion) throws SQLException {
        return avionDAO.obtenerPorId(idAvion);
    }

    // Método para obtener el número total de filas de asientos que tiene un avión
    public int obtenerTotalFilas(int idAvion) throws SQLException {
        return avionDAO.obtenerTotalFilas(idAvion);
    }

    // Método para obtener la distribución de los asientos de un avión en formato de cadena de texto
    public String obtenerDistribucion(int idAvion) throws SQLException {
        return avionDAO.obtenerDistribucion(idAvion);
    }

    // Método para obtener la configuración completa de la distribución y disposición de los asientos del avión
    public Map<Integer, Map<Integer, String>> obtenerConfiguracionCompleta(int idAvion) throws SQLException {
        return avionDAO.obtenerConfiguracionCompleta(idAvion);
    }

    // Método para recuperar las secciones de cabina configuradas en un avión existente
    public List<SeccionCabina> obtenerSeccionesCabina(int idAvion) throws SQLException {
        return avionDAO.obtenerSeccionesCabina(idAvion);
    }

    // =====================================================
    // VALIDACIONES Y CÁLCULOS (antes estaban repetidos en la vista y en el controlador)
    // =====================================================
    /**
     * Convierte los textos del formulario (filas y distribución) en una
     * SeccionCabina ya validada. La distribución se normaliza a mayúsculas.
     *
     * @param etiqueta nombre que se muestra al usuario en los mensajes
     * (ej. "Primera clase")
     * @param nombreClase nombre interno de la clase (ej. "Primera")
     */
    public SeccionCabina crearSeccion(String etiqueta, String nombreClase,
            String filasTexto, String distribucionTexto) {

        String filasLimpio = filasTexto == null ? "" : filasTexto.trim();
        if (filasLimpio.isEmpty()) {
            throw new IllegalArgumentException("Ingrese el número de filas de " + etiqueta + ".");
        }

        int filas;
        try {
            filas = Integer.parseInt(filasLimpio);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Las filas de " + etiqueta + " deben ser un número.");
        }

        String distribucion = distribucionTexto == null ? "" : distribucionTexto.trim().toUpperCase();
        if (distribucion.isEmpty()) {
            throw new IllegalArgumentException("Ingrese la distribución de " + etiqueta + ".");
        }

        SeccionCabina seccion = new SeccionCabina(nombreClase, filas, distribucion);
        validarSeccion(seccion, etiqueta);
        return seccion;
    }

    // Valida una sección: filas > 0, solo letras y guiones, sin guion al inicio/fin y con al menos un asiento por fila
    private void validarSeccion(SeccionCabina seccion, String etiqueta) {

        if (seccion.getFilas() <= 0) {
            throw new IllegalArgumentException("Las filas de " + etiqueta + " deben ser mayores que 0.");
        }

        String distribucion = seccion.getDistribucion();

        if (distribucion == null || !distribucion.matches("[A-Za-z-]+")) {
            throw new IllegalArgumentException("La distribución de " + etiqueta + " solo puede tener letras y -.");
        }

        if (distribucion.startsWith("-") || distribucion.endsWith("-")) {
            throw new IllegalArgumentException("La distribución de " + etiqueta + " no puede comenzar ni terminar con -.");
        }

        if (seccion.asientosPorFila() <= 0) {
            throw new IllegalArgumentException(etiqueta + " debe tener al menos un asiento por fila.");
        }
    }

    // Suma los asientos de todas las secciones (la vista la usa para mostrar la capacidad total)
    public int calcularCapacidadTotal(List<SeccionCabina> secciones) {
        int capacidadTotal = 0;
        for (SeccionCabina seccion : secciones) {
            capacidadTotal += seccion.totalAsientos();
        }
        return capacidadTotal;
    }

    // Valida los datos comunes de crear y editar un avión
    private void validarAvion(String modelo, String estado, List<SeccionCabina> secciones) {

        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el modelo del avión.");
        }

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el estado del avión.");
        }

        if (secciones == null || secciones.isEmpty()) {
            throw new IllegalArgumentException("El avión debe tener al menos una clase de cabina.");
        }

        for (SeccionCabina seccion : secciones) {
            validarSeccion(seccion, seccion.getNombreClase());
        }
    }

    // Arma el objeto Avion con los datos ya validados (idAvion = 0 cuando es nuevo)
    private Avion construirAvion(int idAvion, String modelo, String estado, int idAerolinea,
            List<SeccionCabina> secciones) {

        Avion avion = new Avion();
        avion.setIdAvion(idAvion);
        avion.setModelo(modelo.trim());
        avion.setCapacidadTotal(calcularCapacidadTotal(secciones));
        avion.setEstado(estado.trim());
        avion.setIdAerolinea(idAerolinea);
        return avion;
    }

    // =====================================================
    // CREAR / EDITAR / ELIMINAR
    // =====================================================
    /**
     * Crea un avión con varias clases de cabina (Primera, Segunda,
     * Económica...). La capacidad total se calcula sumando los asientos de
     * todas las secciones.
     *
     * @return el id del avión creado
     */
    public int crearAvionConClases(String modelo, String estado, int idAerolinea,
            List<SeccionCabina> secciones) throws SQLException {

        validarAvion(modelo, estado, secciones);
        Avion avion = construirAvion(0, modelo, estado, idAerolinea, secciones);
        return avionDAO.crearAvionConAsientos(avion, secciones);
    }

    /**
     * Edita un avión existente y reconstruye por completo sus asientos y
     * configuración con las nuevas secciones.
     */
    public void editarAvionConClases(int idAvion, String modelo, String estado, int idAerolinea,
            List<SeccionCabina> secciones) throws SQLException {

        validarAvion(modelo, estado, secciones);
        Avion avion = construirAvion(idAvion, modelo, estado, idAerolinea, secciones);
        avionDAO.actualizarAvionConAsientos(avion, secciones);
    }

    /**
     * Elimina un avión. No se permite eliminar un avión que ya tiene vuelos
     * programados, para no dejar datos huérfanos.
     */
    public void eliminarAvion(int idAvion) throws SQLException {

        int vuelosAsociados = avionDAO.contarVuelosPorAvion(idAvion);

        if (vuelosAsociados > 0) {
            throw new IllegalArgumentException(
                    "No se puede eliminar: este avión tiene " + vuelosAsociados
                    + " vuelo(s) programado(s). Elimine primero esos vuelos.");
        }

        avionDAO.eliminarAvion(idAvion);
    }
}
