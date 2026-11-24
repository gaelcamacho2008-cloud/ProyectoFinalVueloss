package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import modelo.Aerolinea;
import modelo.Avion;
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

    /**
     * Secciones (Primera, Segunda, Economica...) con las que se armo la cabina
     * de un avion ya guardado.
     */
    // Método para recuperar las secciones de cabina configuradas en un avión existente
    public List<modelo.SeccionCabina> obtenerSeccionesCabina(int idAvion) throws SQLException {
        return avionDAO.obtenerSeccionesCabina(idAvion);
    }

    // Método para crear un avión básico con una sola distribución uniforme de asientos
    public int crearAvion(String modelo, int filas, String distribucion, String estado, int idAerolinea)
            throws SQLException {

        // Valida que la distribución contenga únicamente letras permitidas y guiones
        if (!distribucion.matches("[A-Za-z-]+")) {
            throw new IllegalArgumentException("La distribución solo puede contener letras y -");
        }

        // Calcula la cantidad de asientos por fila omitiendo los guiones (pasillos)
        int asientosPorFila = 0;
        for (int i = 0; i < distribucion.length(); i++) {
            if (distribucion.charAt(i) != '-') {
                asientosPorFila++;
            }
        }

        // Crea y configura el objeto Avion con los datos provistos
        Avion avion = new Avion();
        avion.setModelo(modelo);
        avion.setCapacidadTotal(filas * asientosPorFila);
        avion.setEstado(estado);
        avion.setIdAerolinea(idAerolinea);

        // Envía los datos al DAO para crear el avión junto con sus asientos generados
        return avionDAO.crearAvionConAsientos(avion, filas, distribucion);
    }

    /**
     * Crea un avion con varias clases de cabina (Primera, Segunda,
     * Economica...). Cada seccion ya trae validada su propia distribucion
     * (letras y -). La capacidad total se calcula sumando los asientos de todas
     * las secciones.
     *
     * @param secciones al menos una (normalmente Economica, mas Primera y/o
     * Segunda si se incluyen)
     * @return el id del avion creado
     */
    // Método para crear un avión avanzado estructurado con múltiples clases o secciones de cabina
    public int crearAvionConClases(String modelo, String estado, int idAerolinea,
            List<modelo.SeccionCabina> secciones) throws SQLException {

        // Verifica que el modelo del avión no esté vacío
        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el modelo del avión.");
        }

        // Verifica que el estado del avión no esté vacío
        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el estado del avión.");
        }

        // Valida que se haya especificado al menos una sección de cabina
        if (secciones == null || secciones.isEmpty()) {
            throw new IllegalArgumentException("El avión debe tener al menos una clase de cabina.");
        }

        int capacidadTotal = 0;

        // Recorre cada sección de cabina para validar su integridad y calcular la capacidad total
        for (modelo.SeccionCabina seccion : secciones) {

            if (seccion.getFilas() <= 0) {
                throw new IllegalArgumentException(
                        "Las filas de " + seccion.getNombreClase() + " deben ser mayores que 0.");
            }

            if (seccion.getDistribucion() == null || !seccion.getDistribucion().matches("[A-Za-z-]+")) {
                throw new IllegalArgumentException(
                        "La distribución de " + seccion.getNombreClase() + " solo puede contener letras y -");
            }

            if (seccion.asientosPorFila() <= 0) {
                throw new IllegalArgumentException(
                        "La clase " + seccion.getNombreClase() + " debe tener al menos un asiento por fila.");
            }

            capacidadTotal += seccion.totalAsientos();
        }

        // Construye el objeto Avion con la capacidad total calculada de todas las clases
        Avion avion = new Avion();
        avion.setModelo(modelo.trim());
        avion.setCapacidadTotal(capacidadTotal);
        avion.setEstado(estado.trim());
        avion.setIdAerolinea(idAerolinea);

        // Ordena al DAO guardar el avión con sus respectivas secciones múltiples
        return avionDAO.crearAvionConAsientos(avion, secciones);
    }

    /**
     * Edita un avion ya existente: actualiza modelo, estado, aerolinea y
     * reconstruye por completo su configuracion de asientos con las nuevas
     * filas/distribucion.
     */
    // Método para modificar los datos básicos y la distribución estándar de un avión ya existente
    public void editarAvion(int idAvion, String modelo, int filas, String distribucion, String estado,
            int idAerolinea) throws SQLException {

        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el modelo del avión.");
        }

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el estado del avión.");
        }

        if (filas <= 0) {
            throw new IllegalArgumentException("El número de filas debe ser mayor que 0.");
        }

        if (!distribucion.matches("[A-Za-z-]+")) {
            throw new IllegalArgumentException("La distribución solo puede contener letras y -");
        }

        int asientosPorFila = 0;
        for (int i = 0; i < distribucion.length(); i++) {
            if (distribucion.charAt(i) != '-') {
                asientosPorFila++;
            }
        }

        if (asientosPorFila <= 0) {
            throw new IllegalArgumentException("La distribución debe tener al menos un asiento por fila.");
        }

        // Instancia el objeto avión con la información actualizada
        Avion avion = new Avion();
        avion.setIdAvion(idAvion);
        avion.setModelo(modelo.trim());
        avion.setCapacidadTotal(filas * asientosPorFila);
        avion.setEstado(estado.trim());
        avion.setIdAerolinea(idAerolinea);

        // Ejecuta la actualización de la estructura de asientos y datos del avión en la base de datos
        avionDAO.actualizarAvionConAsientos(avion, filas, distribucion);
    }

    /**
     * Edita un avion ya existente que tiene varias clases de cabina (Primera,
     * Segunda, Economica...). Reconstruye por completo los
     * asientos/configuracion con las nuevas secciones.
     *
     * @param idAvion id del avion a editar
     * @param secciones al menos una (normalmente Economica, mas Primera y/o
     * Segunda si se incluyen)
     */
    // Método para editar un avión existente que posee múltiples clases o secciones de cabina
    public void editarAvionConClases(int idAvion, String modelo, String estado, int idAerolinea,
            List<modelo.SeccionCabina> secciones) throws SQLException {

        if (modelo == null || modelo.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el modelo del avión.");
        }

        if (estado == null || estado.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el estado del avión.");
        }

        if (secciones == null || secciones.isEmpty()) {
            throw new IllegalArgumentException("El avión debe tener al menos una clase de cabina.");
        }

        int capacidadTotal = 0;

        // Valida cada sección nueva y recalcula la capacidad total de pasajeros
        for (modelo.SeccionCabina seccion : secciones) {

            if (seccion.getFilas() <= 0) {
                throw new IllegalArgumentException(
                        "Las filas de " + seccion.getNombreClase() + " deben ser mayores que 0.");
            }

            if (seccion.getDistribucion() == null || !seccion.getDistribucion().matches("[A-Za-z-]+")) {
                throw new IllegalArgumentException(
                        "La distribución de " + seccion.getNombreClase() + " solo puede contener letras y -");
            }

            if (seccion.asientosPorFila() <= 0) {
                throw new IllegalArgumentException(
                        "La clase " + seccion.getNombreClase() + " debe tener al menos un asiento por fila.");
            }

            capacidadTotal += seccion.totalAsientos();
        }

        Avion avion = new Avion();
        avion.setIdAvion(idAvion);
        avion.setModelo(modelo.trim());
        avion.setCapacidadTotal(capacidadTotal);
        avion.setEstado(estado.trim());
        avion.setIdAerolinea(idAerolinea);

        // Actualiza el avión y sus clases correspondientes mediante el DAO
        avionDAO.actualizarAvionConAsientos(avion, secciones);
    }

    /**
     * Elimina un avion. No se permite eliminar un avion que ya tiene vuelos
     * programados, para no dejar datos huérfanos.
     */
    // Método para eliminar un avión tras verificar que no tenga vuelos activos o programados asociados
    public void eliminarAvion(int idAvion) throws SQLException {

        // Consulta si el avión tiene vuelos vinculados en el sistema
        int vuelosAsociados = avionDAO.contarVuelosPorAvion(idAvion);

        // Si existen vuelos vinculados, bloquea la eliminación lanzando una excepción
        if (vuelosAsociados > 0) {
            throw new IllegalArgumentException(
                    "No se puede eliminar: este avión tiene " + vuelosAsociados
                    + " vuelo(s) programado(s). Elimine primero esos vuelos.");
        }

        // Si no tiene dependencias, procede a eliminar el avión
        avionDAO.eliminarAvion(idAvion);
    }
}
