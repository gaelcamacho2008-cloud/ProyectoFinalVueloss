package controlador;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import modelo.Aeropuerto;
import modelo.Ruta;
import modelo.dao.AeropuertoDAO;
import modelo.dao.RutaDAO;

public class RutaControlador {

    // Instancia del DAO para manejar las operaciones de rutas en la base de datos
    private final RutaDAO rutaDAO = new RutaDAO();

    // Instancia del DAO para gestionar la información de los aeropuertos asociados
    private final AeropuertoDAO aeropuertoDAO = new AeropuertoDAO();

    // Método para listar todas las rutas registradas, permitiendo filtrar los resultados por texto
    public List<Ruta> listar(String filtro) throws SQLException {
        return rutaDAO.listar(filtro);
    }

    // Método para buscar y retornar una ruta específica haciendo uso de su ID
    public Ruta obtener(int idRuta) throws SQLException {
        return rutaDAO.obtenerPorId(idRuta);
    }

    // Método para obtener una lista completa de todos los aeropuertos disponibles
    public List<Aeropuerto> listarAeropuertos() throws SQLException {
        return aeropuertoDAO.listar();
    }

    // Método para listar las rutas en un formato de mapa ideal para los componentes desplegables (combos) en el módulo de vuelos
    public Map<Integer, String> listarParaComboVuelos() throws SQLException {
        return rutaDAO.listarParaCombo();
    }

    // Método para crear una nueva ruta previa validación de sus datos de origen, destino, duración y aeropuerto
    public int crear(String origen, String destino, String duracion, int idAeropuerto) throws SQLException {

        Ruta r = construirYValidar(0, origen, destino, duracion, idAeropuerto);
        return rutaDAO.insertar(r);
    }

    // Método para actualizar una ruta ya existente en el sistema tras validar sus campos
    public void actualizar(int idRuta, String origen, String destino, String duracion,
            int idAeropuerto) throws SQLException {

        Ruta r = construirYValidar(idRuta, origen, destino, duracion, idAeropuerto);
        rutaDAO.actualizar(r);
    }

    // Método para eliminar una ruta de la base de datos utilizando su identificador único
    public void eliminar(int idRuta) throws SQLException {
        rutaDAO.eliminar(idRuta);
    }

    // Método privado auxiliar que valida todas las reglas de negocio de la ruta y construye el objeto si es correcto
    private Ruta construirYValidar(int idRuta, String origen, String destino,
            String duracion, int idAeropuerto) {

        // Comprueba que el origen no esté vacío o nulo
        if (origen == null || origen.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el origen de la ruta.");
        }

        // Comprueba que el destino no esté vacío o nulo
        if (destino == null || destino.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el destino de la ruta.");
        }

        // Valida que la ciudad de origen y destino no sean exactamente iguales
        if (origen.trim().equalsIgnoreCase(destino.trim())) {
            throw new IllegalArgumentException("El origen y el destino no pueden ser iguales.");
        }

        // Comprueba que el campo de duración no esté vacío
        if (duracion == null || duracion.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese la duración de la ruta.");
        }

        // Valida mediante la clase de modelo que el formato y los minutos de duración sean correctos y válidos
        if (modelo.DuracionRuta.minutos(duracion) < 0) {
            throw new IllegalArgumentException(
                    "La duración '" + duracion.trim() + "' no es válida (debe ser mayor a 0 y menor a 24 horas).\n"
                    + modelo.DuracionRuta.FORMATOS);
        }

        // Valida que se haya seleccionado un aeropuerto válido (ID mayor a 0)
        if (idAeropuerto <= 0) {
            throw new IllegalArgumentException("Seleccione el aeropuerto de la ruta.");
        }

        // Construye y retorna el objeto Ruta con los datos limpios
        Ruta r = new Ruta();
        r.setIdRuta(idRuta);
        r.setOrigen(origen.trim());
        r.setDestino(destino.trim());
        r.setDuracion(duracion.trim());
        r.setIdAeropuerto(idAeropuerto);

        return r;
    }
}
