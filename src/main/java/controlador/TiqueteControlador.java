package controlador;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import modelo.Auditoria;
import modelo.Tiquete;
import modelo.dao.TiqueteDAO;

public class TiqueteControlador {

    // Instancia del DAO para gestionar las operaciones de tiquetes en la base de datos
    private final TiqueteDAO tiqueteDAO = new TiqueteDAO();

    // Método para listar los tiquetes registrados, permitiendo aplicar un filtro de búsqueda textual
    public List<Tiquete> listarTiquetes(String filtro) throws SQLException {
        return tiqueteDAO.listar(filtro);
    }

    // Método para buscar y retornar un tiquete específico utilizando su identificador único (ID)
    public Tiquete obtenerTiquete(int idTiquete) throws SQLException {
        return tiqueteDAO.obtenerPorId(idTiquete);
    }

    // Método para guardar un tiquete; si el ID es 0 o menor lo inserta como nuevo, de lo contrario lo actualiza
    public int guardarTiquete(int idTiquete, String numeroTiquete, BigDecimal totalPagar,
            String metodoPago, int idVuelo) throws SQLException {

        Tiquete t = construirYValidar(idTiquete, numeroTiquete, totalPagar, metodoPago, idVuelo);

        if (idTiquete <= 0) {
            return tiqueteDAO.insertar(t);
        }

        tiqueteDAO.actualizar(t);
        return idTiquete;
    }

    // Valida y construye un tiquete nuevo (sin guardarlo) para usarlo en la compra transaccional
    public Tiquete nuevoTiquete(String numeroTiquete, BigDecimal totalPagar, String metodoPago, int idVuelo) {
        return construirYValidar(0, numeroTiquete, totalPagar, metodoPago, idVuelo);
    }

    // Método para actualizar la información de un tiquete existente, validando primero que el ID sea correcto
    public void actualizarTiquete(Tiquete tiquete) throws SQLException {
        if (tiquete == null || tiquete.getIdTiquete() <= 0) {
            throw new IllegalArgumentException("Seleccione un tiquete para editar.");
        }
        Tiquete t = construirYValidar(tiquete.getIdTiquete(), tiquete.getNumeroTiquete(),
                tiquete.getTotalPagar(), tiquete.getMetodoPago(), tiquete.getIdVuelo());
        tiqueteDAO.actualizar(t);
    }

    // Método para eliminar un tiquete de la base de datos haciendo uso de su ID tras validarlo
    public void eliminarTiquete(int idTiquete) throws SQLException {
        if (idTiquete <= 0) {
            throw new IllegalArgumentException("Seleccione un tiquete para eliminar.");
        }
        tiqueteDAO.eliminar(idTiquete);
        Auditoria.info("Tiquete eliminado: id=" + idTiquete);
    }

    // Método privado auxiliar que valida las reglas de negocio del tiquete y construye el objeto correspondiente
    private Tiquete construirYValidar(int idTiquete, String numeroTiquete, BigDecimal totalPagar,
            String metodoPago, int idVuelo) {

        // Comprueba si el número de tiquete es nulo o está vacío
        if (numeroTiquete == null || numeroTiquete.trim().isEmpty()) {
            throw new IllegalArgumentException("Ingrese el número de tiquete.");
        }

        // Comprueba que el total a pagar no sea nulo ni tenga un valor negativo
        if (totalPagar == null || totalPagar.signum() < 0) {
            throw new IllegalArgumentException("Ingrese un total a pagar válido.");
        }

        // Valida que se haya seleccionado un vuelo válido (ID mayor a 0)
        if (idVuelo <= 0) {
            throw new IllegalArgumentException("Seleccione el vuelo del tiquete.");
        }

        // Construye y retorna el objeto Tiquete con los datos limpios y formateados
        Tiquete t = new Tiquete();
        t.setIdTiquete(idTiquete);
        t.setNumeroTiquete(numeroTiquete.trim());
        t.setTotalPagar(totalPagar);
        t.setMetodoPago(metodoPago != null ? metodoPago.trim() : "");
        t.setIdVuelo(idVuelo);

        return t;
    }
}
