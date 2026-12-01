package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Conexion;
import modelo.Reserva;
import modelo.Tiquete;

public class ReservaDAO {

    // Bloque de SELECT/JOIN compartido por listar, listarPorDocumentoPasajero
    // y obtenerPorId. Se deja como constante para no repetir el mismo texto
    // 3 veces (y para que un cambio de columnas se haga en un solo lugar).
    //
    // LEFT JOIN (no INNER) hacia asiento_vuelo/asiento porque
    // fkid_asiento_vuelo puede ser NULL en reservas que todavia no tienen
    // un asiento asociado (numero_asiento sale null en ese caso).
    // Expresión SQL constante que define la consulta base con uniones relacionales (JOIN) para obtener los datos de la reserva, pasajero, tiquete, vuelo, ruta, avión y asiento
    private static final String SELECT_BASE
            = "SELECT r.idreserva, r.fecha_reserva, r.estado_reserva, "
            + "r.fkid_pasajero, r.fkid_tiquete, r.fkid_equipaje, r.fkid_asiento_vuelo, "
            + "p.nombre_completo, p.numero_documento, "
            + "v.numero_vuelo, v.fecha_salida, v.hora_salida, "
            + "ru.origen, ru.destino, a.modelo AS modelo_avion, "
            + "ast.numero_asiento AS numero_asiento_reservado "
            + "FROM reserva r "
            + "INNER JOIN pasajero p ON r.fkid_pasajero = p.idpasajero "
            + "INNER JOIN tiquete t ON r.fkid_tiquete = t.idtiquete "
            + "INNER JOIN vuelo v ON t.fkid_vuelo = v.idvuelo "
            + "INNER JOIN ruta ru ON v.fkid_ruta = ru.idruta "
            + "INNER JOIN avion a ON v.fkid_avion = a.idavion "
            + "LEFT JOIN asiento_vuelo av ON r.fkid_asiento_vuelo = av.idasiento_vuelo "
            + "LEFT JOIN asiento ast ON av.fkid_asiento = ast.idasiento ";

    // Para la tabla de GestionReservas: todas las reservas (o filtradas por
    // nombre/documento del pasajero, numero de vuelo o estado), mas recientes
    // primero. Mismo estilo de filtro "OR ... LIKE" que PasajeroDAO.listar.
    // Método para listar y filtrar las reservas de la gestión general según el pasajero, número de vuelo o estado, ordenadas de la más reciente a la más antigua
    public List<Reserva> listar(String filtro) throws SQLException {

        List<Reserva> lista = new ArrayList<>();
        String comodin = "%" + (filtro == null ? "" : filtro) + "%";

        String sql = SELECT_BASE
                + "WHERE p.nombre_completo LIKE ? OR p.numero_documento LIKE ? "
                + "OR v.numero_vuelo LIKE ? OR r.estado_reserva LIKE ? "
                + "ORDER BY r.idreserva DESC";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, comodin);
            ps.setString(2, comodin);
            ps.setString(3, comodin);
            ps.setString(4, comodin);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Consulta principal de la pantalla ConsultarReservas: dado el numero
    // de documento del pasajero, trae sus reservas con los datos del vuelo
    // y el asiento ya unidos. Se ordena de la mas reciente a la mas antigua.
    // Método para consultar las reservas de un pasajero específico a partir de su número de documento, ordenadas de la más reciente a la más antigua
    public List<Reserva> listarPorDocumentoPasajero(String numeroDocumento) throws SQLException {

        List<Reserva> lista = new ArrayList<>();

        String sql = SELECT_BASE
                + "WHERE p.numero_documento = ? "
                + "ORDER BY r.idreserva DESC";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, numeroDocumento);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Método para buscar y retornar una reserva específica a partir de su ID único con todos sus datos relacionados
    public Reserva obtenerPorId(int idReserva) throws SQLException {

        String sql = SELECT_BASE + "WHERE r.idreserva = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idReserva);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        }
    }

    // Método para insertar una nueva reserva en la base de datos y retornar el ID generado automáticamente
    public int insertar(Reserva r) throws SQLException {

        String sql = "INSERT INTO reserva (fecha_reserva, estado_reserva, fkid_pasajero, fkid_tiquete, fkid_equipaje, fkid_asiento_vuelo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion()) {
            return insertar(con, r);
        }
    }

    // Inserta una reserva usando una conexión ya abierta (para participar en una transacción del llamador)
    public int insertar(Connection con, Reserva r) throws SQLException {

        String sql = "INSERT INTO reserva (fecha_reserva, estado_reserva, fkid_pasajero, fkid_tiquete, fkid_equipaje, fkid_asiento_vuelo) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            aplicarParametros(ps, r);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID de la reserva creada.");
            }
        }
    }

    // Compra completa en UNA transacción: inserta el tiquete y luego la reserva con una sola conexión.
    // Si cualquiera de los dos pasos falla se hace rollback y no queda nada guardado. Retorna el ID de la reserva.
    public int comprar(Tiquete t, Reserva r) throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {
            con.setAutoCommit(false);
            try {
                int idTiquete = new TiqueteDAO().insertar(con, t);
                t.setIdTiquete(idTiquete);
                r.setIdTiquete(idTiquete);

                int idReserva = insertar(con, r);

                con.commit();
                return idReserva;
            } catch (SQLException | RuntimeException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    // Método para actualizar los datos de una reserva existente en la base de datos
    public void actualizar(Reserva r) throws SQLException {

        String sql = "UPDATE reserva SET fecha_reserva = ?, estado_reserva = ?, "
                + "fkid_pasajero = ?, fkid_tiquete = ?, fkid_equipaje = ?, fkid_asiento_vuelo = ? "
                + "WHERE idreserva = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            aplicarParametros(ps, r);
            ps.setInt(7, r.getIdReserva());
            ps.executeUpdate();
        }
    }

    // Método para eliminar una reserva de la base de datos según su ID único
    public void eliminar(int idReserva) throws SQLException {

        String sql = "DELETE FROM reserva WHERE idreserva = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idReserva);
            ps.executeUpdate();
        }
    }

    // Una reserva "activa" es la que todavia ocupa asiento: cualquiera cuyo
    // estado NO sea Cancelada / Anulada.
    // Condición SQL constante para identificar reservas activas (excluyendo estados que comiencen con cancel o anul)
    private static final String SOLO_ACTIVAS
            = "LOWER(r.estado_reserva) NOT LIKE 'cancel%' AND LOWER(r.estado_reserva) NOT LIKE 'anul%' ";

    /**
     * Vuelo al que pertenece un tiquete (0 si no existe).
     */
    // Método para obtener el ID del vuelo al que pertenece un tiquete específico
    public int vueloDeTiquete(int idTiquete) throws SQLException {

        String sql = "SELECT fkid_vuelo FROM tiquete WHERE idtiquete = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idTiquete);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Vuelo al que pertenece un asiento_vuelo (0 si no existe).
     */
    // Método para obtener el ID del vuelo al que pertenece un asiento de vuelo específico
    public int vueloDeAsientoVuelo(int idAsientoVuelo) throws SQLException {

        String sql = "SELECT fkid_vuelo FROM asiento_vuelo WHERE idasiento_vuelo = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsientoVuelo);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    /**
     * Busca una reserva activa del pasajero en ese vuelo (un pasajero solo
     * puede ocupar un asiento por vuelo).
     *
     * @param excluirIdReserva reserva que se esta editando (0 si es nueva)
     * @return {idReserva, numeroAsiento (puede ser null), numeroVuelo} o null
     */
    // Método para verificar si un pasajero ya cuenta con una reserva activa en un vuelo determinado
    public Object[] reservaActivaDelPasajeroEnVuelo(int idPasajero, int idVuelo,
            int excluirIdReserva) throws SQLException {

        String sql = "SELECT r.idreserva, ast.numero_asiento, v.numero_vuelo "
                + "FROM reserva r "
                + "INNER JOIN tiquete t ON r.fkid_tiquete = t.idtiquete "
                + "INNER JOIN vuelo v ON t.fkid_vuelo = v.idvuelo "
                + "LEFT JOIN asiento_vuelo av ON r.fkid_asiento_vuelo = av.idasiento_vuelo "
                + "LEFT JOIN asiento ast ON av.fkid_asiento = ast.idasiento "
                + "WHERE r.fkid_pasajero = ? AND t.fkid_vuelo = ? AND r.idreserva <> ? "
                + "AND " + SOLO_ACTIVAS
                + "ORDER BY r.idreserva LIMIT 1";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idPasajero);
            ps.setInt(2, idVuelo);
            ps.setInt(3, excluirIdReserva);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getInt("idreserva"),
                        rs.getString("numero_asiento"),
                        rs.getString("numero_vuelo")
                    };
                }
                return null;
            }
        }
    }

    /**
     * Busca otra reserva activa que ya tenga ese mismo asiento del vuelo (un
     * asiento solo puede tenerlo un pasajero).
     *
     * @return {idReserva, nombrePasajero} o null si el asiento esta libre
     */
    // Método para verificar si un asiento específico en un vuelo ya se encuentra ocupado por otra reserva activa
    public Object[] reservaActivaDelAsiento(int idAsientoVuelo, int excluirIdReserva)
            throws SQLException {

        String sql = "SELECT r.idreserva, p.nombre_completo "
                + "FROM reserva r "
                + "INNER JOIN pasajero p ON r.fkid_pasajero = p.idpasajero "
                + "WHERE r.fkid_asiento_vuelo = ? AND r.idreserva <> ? "
                + "AND " + SOLO_ACTIVAS
                + "ORDER BY r.idreserva LIMIT 1";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAsientoVuelo);
            ps.setInt(2, excluirIdReserva);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{rs.getInt("idreserva"), rs.getString("nombre_completo")};
                }
                return null;
            }
        }
    }

    // Método auxiliar privado para asignar los parámetros al PreparedStatement, evaluando si el asiento de vuelo es nulo para enviar un tipo SQL adecuado
    private void aplicarParametros(PreparedStatement ps, Reserva r) throws SQLException {
        ps.setDate(1, r.getFechaReserva());
        ps.setString(2, r.getEstadoReserva());
        ps.setInt(3, r.getIdPasajero());
        ps.setInt(4, r.getIdTiquete());
        ps.setInt(5, r.getIdEquipaje());

        if (r.getIdAsientoVuelo() == null) {
            ps.setNull(6, java.sql.Types.INTEGER);
        } else {
            ps.setInt(6, r.getIdAsientoVuelo());
        }
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de la clase Reserva
    private Reserva mapear(ResultSet rs) throws SQLException {

        Reserva r = new Reserva();

        r.setIdReserva(rs.getInt("idreserva"));
        r.setFechaReserva(rs.getDate("fecha_reserva"));
        r.setEstadoReserva(rs.getString("estado_reserva"));
        r.setIdPasajero(rs.getInt("fkid_pasajero"));
        r.setIdTiquete(rs.getInt("fkid_tiquete"));
        r.setIdEquipaje(rs.getInt("fkid_equipaje"));

        int idAsientoVuelo = rs.getInt("fkid_asiento_vuelo");
        r.setIdAsientoVuelo(rs.wasNull() ? null : idAsientoVuelo);

        r.setNombrePasajero(rs.getString("nombre_completo"));
        r.setNumeroDocumento(rs.getString("numero_documento"));
        r.setNumeroVuelo(rs.getString("numero_vuelo"));
        r.setFechaSalida(rs.getDate("fecha_salida"));
        r.setHoraSalida(rs.getString("hora_salida"));
        r.setOrigenRuta(rs.getString("origen"));
        r.setDestinoRuta(rs.getString("destino"));
        r.setModeloAvion(rs.getString("modelo_avion"));
        r.setNumeroAsiento(rs.getString("numero_asiento_reservado"));

        return r;
    }
}
