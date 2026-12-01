package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.Auditoria;
import modelo.Reserva;
import modelo.dao.ReservaDAO;

public class ConsultaReservaControlador {

    // Instancia del DAO para realizar las operaciones y consultas de reservas en la base de datos
    private final ReservaDAO reservaDAO = new ReservaDAO();

    // Método para listar todas las reservas asociadas a un pasajero específico mediante su número de documento
    public List<Reserva> listarPorDocumentoPasajero(String numeroDocumento) throws SQLException {
        return reservaDAO.listarPorDocumentoPasajero(numeroDocumento);
    }

    // Método para buscar y retornar una reserva en específico utilizando su identificador único (ID)
    public Reserva obtenerPorId(int idReserva) throws SQLException {
        return reservaDAO.obtenerPorId(idReserva);
    }

    // Método para crear una nueva reserva validando primero que el pasajero cumpla con la regla de un solo asiento
    public int crear(Reserva r) throws SQLException {
        new ReservaControlador().validarUnAsientoPorPasajero(r);
        return reservaDAO.insertar(r);
    }

    // Método para actualizar los datos de una reserva existente, validando nuevamente la regla de un asiento por pasajero
    public void actualizar(Reserva r) throws SQLException {
        new ReservaControlador().validarUnAsientoPorPasajero(r);
        reservaDAO.actualizar(r);
    }

    // Método para eliminar una reserva de la base de datos haciendo uso de su ID
    public void eliminar(int idReserva) throws SQLException {
        reservaDAO.eliminar(idReserva);
        Auditoria.info("Reserva eliminada: id=" + idReserva);
    }
}
