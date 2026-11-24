package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.Equipaje;
import modelo.dao.EquipajeDAO;

public class EquipajeControlador {

    // Instancia del DAO para realizar las operaciones de gestión de equipaje en la base de datos[cite: 2]
    private final EquipajeDAO equipajeDAO = new EquipajeDAO();

    // Método para listar el equipaje registrado, permitiendo filtrar los resultados mediante una cadena de texto[cite: 2]
    public List<Equipaje> listarEquipaje(String filtro) throws SQLException {
        return equipajeDAO.listar(filtro);
    }

    // Método para guardar un nuevo registro de equipaje previa validación de sus datos numéricos y de texto[cite: 2]
    public void guardarEquipaje(Equipaje equipaje) throws SQLException {
        validarNumeros(equipaje);
        equipajeDAO.insertar(equipaje);
    }

    // Método para actualizar la información de un equipaje ya existente, validando antes sus campos[cite: 2]
    public void actualizarEquipaje(Equipaje equipaje) throws SQLException {
        validarNumeros(equipaje);
        equipajeDAO.actualizar(equipaje);
    }

    // Método para eliminar un registro de equipaje de la base de datos haciendo uso de su ID[cite: 2]
    public void eliminarEquipaje(int idEquipaje) throws SQLException {
        equipajeDAO.eliminar(idEquipaje);
    }

    // Método privado auxiliar para validar que el nombre del pasajero no esté vacío y que los valores de peso y costo no sean negativos[cite: 2]
    private void validarNumeros(Equipaje equipaje) {
        if (equipaje.getNombrePasajero() == null || equipaje.getNombrePasajero().trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre del pasajero no puede estar vacío ni solo espacios");
        }
        if (equipaje.getPeso() < 0) {
            throw new IllegalArgumentException("El peso no puede ser negativo");
        }
        if (equipaje.getCostoAdicional() < 0) {
            throw new IllegalArgumentException("El costo adicional no puede ser negativo");
        }
    }
}
