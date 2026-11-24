package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.Aeropuerto;
import modelo.dao.AeropuertoDAO;

public class AeropuertoControlador {

    // Instancia del DAO para realizar las operaciones CRUD en la base de datos para la entidad Aeropuerto
    private final AeropuertoDAO aeropuertoDAO = new AeropuertoDAO();

    // Método para obtener una lista con todos los aeropuertos registrados
    public List<Aeropuerto> listar() throws SQLException {
        return aeropuertoDAO.listar();
    }

    // Método para buscar y retornar un aeropuerto específico utilizando su identificador único (ID)
    public Aeropuerto obtener(int idAeropuerto) throws SQLException {
        return aeropuertoDAO.obtenerPorId(idAeropuerto);
    }

    // Método para registrar un nuevo aeropuerto previa validación de los datos ingresados
    public int crear(String iata, String nombre) throws SQLException {

        // Valida que el código IATA y el nombre cumplan con los requisitos antes de continuar
        validar(iata, nombre);

        // Crea una instancia del modelo Aeropuerto y le asigna los valores limpios y en mayúsculas para el IATA
        Aeropuerto a = new Aeropuerto();
        a.setIata(iata.trim().toUpperCase());
        a.setNombre(nombre.trim());

        // Inserta el nuevo aeropuerto en la base de datos a través del DAO y retorna el resultado
        return aeropuertoDAO.insertar(a);
    }

    // Método para modificar los datos de un aeropuerto ya existente en el sistema
    public void actualizar(int idAeropuerto, String iata, String nombre) throws SQLException {

        // Valida que los nuevos datos cumplan con las reglas establecidas
        validar(iata, nombre);

        // Crea el objeto Aeropuerto con el ID correspondiente y los datos actualizados
        Aeropuerto a = new Aeropuerto();
        a.setIdAeropuerto(idAeropuerto);
        a.setIata(iata.trim().toUpperCase());
        a.setNombre(nombre.trim());

        // Ejecuta la actualización de la información en la base de datos mediante el DAO
        aeropuertoDAO.actualizar(a);
    }

    // Método para eliminar un aeropuerto de la base de datos basándose en su ID
    public void eliminar(int idAeropuerto) throws SQLException {
        aeropuertoDAO.eliminar(idAeropuerto);
    }

    // Método privado auxiliar para validar la integridad de los datos de entrada
    private void validar(String iata, String nombre) {

        // Comprueba si el código IATA es nulo o está vacío; si es así, lanza una excepción
        if (iata == null || iata.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el código IATA del aeropuerto.");
        }

        // Comprueba que el código IATA no supere los 5 caracteres permitidos
        if (iata.trim().length() > 5) {
            throw new IllegalArgumentException("El código IATA debe tener máximo 5 caracteres.");
        }

        // Comprueba si el nombre del aeropuerto es nulo o está vacío; si es así, lanza una excepción
        if (nombre == null || nombre.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el nombre del aeropuerto.");
        }
    }
}
