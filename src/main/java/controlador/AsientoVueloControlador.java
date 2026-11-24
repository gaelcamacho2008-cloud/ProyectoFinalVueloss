package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.AsientoVuelo;
import modelo.dao.AsientoVueloDAO;

public class AsientoVueloControlador {

    // Instancia del DAO para gestionar las operaciones con los asientos de los vuelos en la base de datos
    private final AsientoVueloDAO asientoDAO
            = new AsientoVueloDAO();

    // Método para generar o crear de manera automática los asientos de un vuelo basándose en el ID del vuelo y del avión asociado
    public void crearAsientosVuelo(int idVuelo, int idAvion)
            throws SQLException {

        asientoDAO.crearAsientosVuelo(idVuelo, idAvion);
    }

    // Método para obtener una lista con todos los asientos pertenecientes a un vuelo específico mediante su ID
    public List<AsientoVuelo> listarPorVuelo(int idVuelo)
            throws SQLException {

        return asientoDAO.listarPorVuelo(idVuelo);
    }

    // Método para cambiar el estado de un asiento a ocupado en un vuelo determinado y retorna un booleano indicando el éxito
    public boolean ocuparAsiento(int idVuelo, int idAsiento)
            throws SQLException {

        return asientoDAO.ocuparAsiento(idVuelo, idAsiento);
    }

    // Método para consultar y retornar los datos del pasajero asignado a un asiento de vuelo específico
    public String[] obtenerPasajeroDeAsiento(int idAsientoVuelo)
            throws SQLException {

        return asientoDAO.obtenerPasajeroDeAsiento(idAsientoVuelo);
    }

    // Método para liberar un asiento que estaba ocupado en un vuelo en específico
    public void liberarAsiento(int idVuelo, int idAsiento) throws SQLException {
        asientoDAO.liberarAsiento(idVuelo, idAsiento);
    }
}
