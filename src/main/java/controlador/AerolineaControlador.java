package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.Aerolinea;
import modelo.Avion;
import modelo.dao.AerolineaDAO;
import modelo.dao.AvionDAO;

public class AerolineaControlador {

    // Instancia del DAO para realizar operaciones CRUD en la base de datos para Aerolinea
    private final AerolineaDAO aerolineaDAO = new AerolineaDAO();

    // Instancia del DAO para gestionar la información de los aviones relacionados con las aerolíneas
    private final AvionDAO avionDAO = new AvionDAO();

    // Método para obtener una lista con todas las aerolíneas registradas
    public List<Aerolinea> listar() throws SQLException {
        return aerolineaDAO.listar();
    }

    // Método para buscar y retornar una aerolínea específica según su identificador único (ID)
    public Aerolinea obtener(int idAerolinea) throws SQLException {
        return aerolineaDAO.obtenerPorId(idAerolinea);
    }

    /**
     * Aviones que tiene a su nombre una aerolinea. Lo usa la vista de consulta
     * del pasajero (solo lectura).
     */
    // Método para listar todos los aviones que pertenecen a una aerolínea específica
    public List<Avion> listarAvionesDeAerolinea(int idAerolinea) throws SQLException {
        return avionDAO.listarPorAerolinea(idAerolinea);
    }

    /**
     * Cantidad de aviones registrados para una aerolinea.
     */
    // Método que retorna el número total de aviones registrados para una aerolínea dada
    public int contarAviones(int idAerolinea) throws SQLException {
        return avionDAO.contarPorAerolinea(idAerolinea);
    }

    // Método para registrar una nueva aerolínea previa validación de sus datos
    public int crear(String nombre, String paisOrigen) throws SQLException {

        // Valida que los campos no estén vacíos o nulos antes de proceder
        validar(nombre, paisOrigen);

        // Crea una nueva entidad Aerolinea y le asigna los valores sin espacios sobrantes
        Aerolinea a = new Aerolinea();
        a.setNombreAerolinea(nombre.trim());
        a.setPaisOrigen(paisOrigen.trim());

        // Inserta la aerolínea en la base de datos a través del DAO y retorna el resultado (ej. ID generado)
        return aerolineaDAO.insertar(a);
    }

    // Método para actualizar los datos de una aerolínea ya existente
    public void actualizar(int idAerolinea, String nombre, String paisOrigen) throws SQLException {

        // Valida que los datos nuevos cumplan con los requisitos mínimos
        validar(nombre, paisOrigen);

        // Crea el objeto Aerolinea con el ID a modificar y los nuevos datos limpios
        Aerolinea a = new Aerolinea();
        a.setIdAerolinea(idAerolinea);
        a.setNombreAerolinea(nombre.trim());
        a.setPaisOrigen(paisOrigen.trim());

        // Ejecuta la actualización en la base de datos mediante el DAO
        aerolineaDAO.actualizar(a);
    }

    // Método para eliminar una aerolínea de la base de datos utilizando su ID
    public void eliminar(int idAerolinea) throws SQLException {
        aerolineaDAO.eliminar(idAerolinea);
    }

    // Método privado auxiliar para validar que el nombre y el país de origen sean válidos
    private void validar(String nombre, String paisOrigen) {

        // Comprueba si el nombre es nulo o está vacío; si es así, lanza una excepción
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el nombre de la aerolínea.");
        }

        // Comprueba si el país de origen es nulo o está vacío; si es así, lanza una excepción
        if (paisOrigen == null || paisOrigen.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el país de origen.");
        }
    }
}
