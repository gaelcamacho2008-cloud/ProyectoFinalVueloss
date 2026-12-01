package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.EquipajePasajero;
import modelo.dao.EquipajePasajeroDAO;

public class EquipajePasajeroControlador {

    // Instancia del DAO para gestionar las operaciones de base de datos asociadas al equipaje del pasajero
    private final EquipajePasajeroDAO dao = new EquipajePasajeroDAO();

    // Método para listar el equipaje de los pasajeros utilizando un filtro de búsqueda textual
    public List<EquipajePasajero> listar(String filtro) throws SQLException {
        return dao.listar(filtro);
    }

    // Método para obtener una lista con los registros de equipaje pertenecientes a un pasajero específico según su ID
    public List<EquipajePasajero> listarPorPasajero(int idPasajero) throws SQLException {
        return dao.listarPorPasajero(idPasajero);
    }

    // Método para registrar y guardar un nuevo equipaje de pasajero previa validación de sus datos
    public void guardar(EquipajePasajero equipaje) throws SQLException {
        validar(equipaje);
        dao.insertar(equipaje);
    }

    // Método para actualizar los datos de un registro de equipaje existente, validando primero la información
    public void actualizar(EquipajePasajero equipaje) throws SQLException {
        validar(equipaje);
        dao.actualizar(equipaje);
    }

    // Método para eliminar un registro de equipaje de pasajero por medio de su identificador único
    public void eliminar(int idEquipajePasajero) throws SQLException {
        dao.eliminar(idEquipajePasajero);
    }

    // Método privado auxiliar encargado de validar que el ID del pasajero, el nombre, el tipo de equipaje, el peso y el costo cumplan con las reglas requeridas
    private void validar(EquipajePasajero equipaje) {
        if (equipaje.getIdPasajero() <= 0) {
            throw new IllegalArgumentException("No se pudo identificar al pasajero");
        }
        if (equipaje.getNombrePasajero() == null || equipaje.getNombrePasajero().isBlank()) {
            throw new IllegalArgumentException("Falta el nombre del pasajero");
        }
        if (equipaje.getTipoEquipaje() == null || equipaje.getTipoEquipaje().isBlank()) {
            throw new IllegalArgumentException("Seleccione un tipo de equipaje");
        }
        if (equipaje.getPeso() < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo");
        }
        if (equipaje.getCostoAdicional() < 0) {
            throw new IllegalArgumentException("El costo adicional no puede ser negativo");
        }
    }
}
