package controlador;

import java.sql.SQLException;
import java.util.List;
import modelo.Auditoria;
import modelo.Reserva;
import modelo.Tiquete;
import modelo.dao.ReservaDAO;

public class ReservaControlador {

    // Instancia del DAO para interactuar con la base de datos en las operaciones de reservas
    private final ReservaDAO reservaDAO = new ReservaDAO();

    // Método para listar todas las reservas aplicando un filtro opcional
    public List<Reserva> listar(String filtro) throws SQLException {
        return reservaDAO.listar(filtro);
    }

    // Método para obtener la lista de reservas asociadas a un pasajero mediante su número de documento
    public List<Reserva> listarPorDocumentoPasajero(String numeroDocumento) throws SQLException {
        return reservaDAO.listarPorDocumentoPasajero(numeroDocumento);
    }

    // Método para buscar y retornar una reserva específica utilizando su identificador único (ID)
    public Reserva obtenerPorId(int idReserva) throws SQLException {
        return reservaDAO.obtenerPorId(idReserva);
    }

    // Método para crear una nueva reserva, validando previamente la regla de un asiento por pasajero
    public int crear(Reserva r) throws SQLException {
        validarUnAsientoPorPasajero(r);
        return reservaDAO.insertar(r);
    }

    // Compra: valida las reglas de asiento y guarda tiquete + reserva en una sola transacción.
    // El vuelo se toma del tiquete porque este aún no existe en la base de datos al validar.
    public int comprar(Tiquete t, Reserva r) throws SQLException {
        validarUnAsientoPorPasajero(r, t.getIdVuelo());
        long inicio = System.nanoTime();
        int id = reservaDAO.comprar(t, r);
        Auditoria.tiempo("Compra de tiquete", inicio);
        Auditoria.info("Compra de tiquete " + t.getNumeroTiquete() + ": reserva id=" + id + ", total=" + t.getTotalPagar());
        return id;
    }

    // Método para actualizar una reserva existente, aplicando de igual forma la validación de asiento
    public void actualizar(Reserva r) throws SQLException {
        validarUnAsientoPorPasajero(r);
        reservaDAO.actualizar(r);
    }

    /**
     * Una reserva cancelada o anulada ya no ocupa asiento.
     */
    // Método privado que evalúa si el estado de una reserva implica que siga ocupando un asiento activo
    private static boolean ocupaAsiento(String estado) {
        if (estado == null) {
            return true;
        }
        String e = estado.trim().toLowerCase();
        return !(e.startsWith("cancel") || e.startsWith("anul"));
    }

    /**
     * Regla: un pasajero solo puede ocupar UN asiento por vuelo y un asiento
     * solo puede tenerlo UN pasajero.
     *
     * @throws IllegalArgumentException con el motivo, listo para mostrar
     */
    // Sobrecarga del método para verificar si un pasajero ya tiene asiento asignado en un vuelo (asumiendo ID de reserva en 0)
    public void verificarPasajeroSinAsiento(int idPasajero, int idVuelo) throws SQLException {
        verificarPasajeroSinAsiento(idPasajero, idVuelo, 0);
    }

    // Método privado que comprueba si el pasajero cuenta con otra reserva activa en el mismo vuelo, permitiendo excluir una reserva en edición
    private void verificarPasajeroSinAsiento(int idPasajero, int idVuelo, int excluirIdReserva)
            throws SQLException {

        if (idPasajero <= 0 || idVuelo <= 0) {
            return;
        }

        Object[] existente = reservaDAO.reservaActivaDelPasajeroEnVuelo(
                idPasajero, idVuelo, excluirIdReserva);

        if (existente != null) {
            String asiento = existente[1] == null ? "" : " (asiento " + existente[1] + ")";
            throw new IllegalArgumentException(
                    "Este pasajero ya tiene la reserva #" + existente[0] + asiento
                    + " en el vuelo " + existente[2] + ".\n"
                    + "Un pasajero solo puede ocupar un asiento por vuelo: no es posible "
                    + "reservar un segundo asiento.");
        }
    }

    /**
     * Validacion completa que se aplica al crear o editar una reserva.
     */
    // Método público que ejecuta validaciones de negocio completas al crear o editar una reserva (asiento y pasajero)
    public void validarUnAsientoPorPasajero(Reserva r) throws SQLException {

        if (r == null || !ocupaAsiento(r.getEstadoReserva())) {
            return; // una reserva cancelada no ocupa asiento
        }

        int idVuelo = r.getIdTiquete() > 0 ? reservaDAO.vueloDeTiquete(r.getIdTiquete()) : 0;
        validarUnAsientoPorPasajero(r, idVuelo);
    }

    // Validación de asiento y pasajero para un vuelo ya conocido
    private void validarUnAsientoPorPasajero(Reserva r, int idVuelo) throws SQLException {

        if (r == null || !ocupaAsiento(r.getEstadoReserva())) {
            return;
        }

        // 1) El pasajero no puede tener otra reserva activa en el mismo vuelo.
        verificarPasajeroSinAsiento(r.getIdPasajero(), idVuelo, r.getIdReserva());

        // 2) El asiento debe ser del mismo vuelo y no estar en otra reserva.
        Integer idAsientoVuelo = r.getIdAsientoVuelo();
        if (idAsientoVuelo != null && idAsientoVuelo > 0) {

            int vueloAsiento = reservaDAO.vueloDeAsientoVuelo(idAsientoVuelo);
            if (idVuelo > 0 && vueloAsiento > 0 && vueloAsiento != idVuelo) {
                throw new IllegalArgumentException(
                        "El asiento elegido no pertenece al vuelo del tiquete.");
            }

            Object[] otra = reservaDAO.reservaActivaDelAsiento(idAsientoVuelo, r.getIdReserva());
            if (otra != null) {
                throw new IllegalArgumentException(
                        "Ese asiento ya está asignado a otro pasajero (" + otra[1]
                        + ", reserva #" + otra[0] + "). Un asiento solo puede tenerlo un pasajero.");
            }
        }
    }

    // Método para eliminar una reserva de la base de datos usando su identificador
    public void eliminar(int idReserva) throws SQLException {
        reservaDAO.eliminar(idReserva);
        Auditoria.info("Reserva eliminada: id=" + idReserva);
    }
}
