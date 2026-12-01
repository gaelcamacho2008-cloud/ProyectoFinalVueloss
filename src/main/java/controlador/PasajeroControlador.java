package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.Pasajero;
import modelo.dao.PasajeroDAO;

public class PasajeroControlador {

    // Instancia del DAO para realizar las operaciones de gestión de pasajeros en la base de datos
    private final PasajeroDAO pasajeroDAO = new PasajeroDAO();

    // Método para listar los pasajeros registrados, permitiendo aplicar un filtro de búsqueda textual
    public List<Pasajero> listarPasajeros(String filtro) throws SQLException {
        return pasajeroDAO.listar(filtro);
    }

    // Método para listar los pasajeros en un formato adaptado para componentes de selección (combos/desplegables)
    public List<Pasajero> listarPasajerosParaCombo() throws SQLException {
        return pasajeroDAO.listarParaCombo();
    }

    // Método para buscar y retornar un pasajero específico a partir de su número de documento, validando que no esté vacío
    public Pasajero buscarPasajeroPorDocumento(String numeroDocumento) throws SQLException {
        if (numeroDocumento == null || numeroDocumento.trim().isEmpty()) {
            return null;
        }
        return pasajeroDAO.buscarPorNumeroDocumento(numeroDocumento.trim());
    }

    // Método para registrar y guardar un nuevo pasajero previa validación de sus datos
    public void guardarPasajero(Pasajero pasajero) throws SQLException {
        validar(pasajero);
        pasajeroDAO.insertar(pasajero);
    }

    // Método para guardar un nuevo pasajero y retornar de inmediato el ID generado por la base de datos
    public int guardarPasajeroYObtenerId(Pasajero pasajero) throws SQLException {
        validar(pasajero);
        return pasajeroDAO.insertarYObtenerId(pasajero);
    }

    // Método para actualizar la información de un pasajero ya existente, validando primero sus datos
    public void actualizarPasajero(Pasajero pasajero) throws SQLException {
        validar(pasajero);
        pasajeroDAO.actualizar(pasajero);
    }

    // Método privado auxiliar para validar que el nombre completo y el número de documento cumplan con las reglas requeridas (sin espacios en el documento)
    private void validar(Pasajero p) {
        requerir(p.getNombreCompleto(), "El nombre");
        requerir(p.getNumeroDocumento(), "El documento");
        if (p.getNumeroDocumento().matches("(?s).*\\s.*")) {
            throw new IllegalArgumentException("El documento no puede tener espacios");
        }
    }

    // Método privado estático auxiliar para comprobar que un valor de texto no sea nulo, esté vacío o contenga solo espacios
    private static void requerir(String valor, String campo) {
        if (valor == null || valor.trim().isEmpty()) {
            throw new IllegalArgumentException(campo + " no puede estar vacío ni solo espacios");
        }
    }

    // Método para eliminar un pasajero de la base de datos haciendo uso de su identificador único (ID)
    public void eliminarPasajero(int idPasajero) throws SQLException {
        pasajeroDAO.eliminar(idPasajero);
    }
}
