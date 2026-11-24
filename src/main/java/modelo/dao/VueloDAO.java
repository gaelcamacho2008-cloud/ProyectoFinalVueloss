package modelo.dao;

import java.sql.Connection;
import java.sql.Date;
import java.time.LocalDateTime;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import modelo.Conexion;
import modelo.Reloj;
import modelo.Vuelo;

public class VueloDAO {

    // Método para listar todos los vuelos aplicando un filtro de búsqueda parcial sobre el número de vuelo, el origen o el destino
    public List<Vuelo> listar(String filtro) throws SQLException {

        // Actualiza de manera automática los estados de los vuelos antes de retornar la lista
        finalizarVuelosTerminados();

        List<Vuelo> lista = new ArrayList<>();

        // Sentencia SQL para consultar los datos del vuelo combinados con las tablas de ruta y avión mediante LEFT JOIN
        String sql = "SELECT v.idvuelo, v.numero_vuelo, v.tipo_vuelo, v.fecha_salida, "
                + "v.hora_salida, v.fecha_llegada, v.hora_llegada, v.estado, "
                + "v.fkid_ruta, v.fkid_avion, r.origen, r.destino, a.modelo AS modelo_avion "
                + "FROM vuelo v "
                + "LEFT JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "LEFT JOIN avion a ON v.fkid_avion = a.idavion "
                + "WHERE v.numero_vuelo LIKE ? OR r.origen LIKE ? OR r.destino LIKE ? "
                + "ORDER BY v.idvuelo";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            String comodin = "%" + filtro + "%";
            ps.setString(1, comodin);
            ps.setString(2, comodin);
            ps.setString(3, comodin);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Método para buscar y retornar un vuelo específico a partir de su ID único, incluyendo información relacionada de ruta y avión
    public Vuelo obtenerPorId(int idVuelo) throws SQLException {

        // Sentencia SQL para consultar un vuelo específico filtrando por su identificador
        String sql = "SELECT v.idvuelo, v.numero_vuelo, v.tipo_vuelo, v.fecha_salida, "
                + "v.hora_salida, v.fecha_llegada, v.hora_llegada, v.estado, "
                + "v.fkid_ruta, v.fkid_avion, r.origen, r.destino, a.modelo AS modelo_avion "
                + "FROM vuelo v "
                + "LEFT JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "LEFT JOIN avion a ON v.fkid_avion = a.idavion "
                + "WHERE v.idvuelo = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idVuelo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        }
    }

    // Método para listar los vuelos disponibles para reserva según criterios opcionales de origen, destino y fecha de salida
    public List<Vuelo> listarDisponibles(String origen, String destino, Date fechaSalida) throws SQLException {

        finalizarVuelosTerminados();

        List<Vuelo> lista = new ArrayList<>();

        // Sentencia SQL para consultar vuelos programados que aún no han salido, filtrando de forma flexible por origen, destino y fecha
        String sql = "SELECT v.idvuelo, v.numero_vuelo, v.tipo_vuelo, v.fecha_salida, "
                + "v.hora_salida, v.fecha_llegada, v.hora_llegada, v.estado, "
                + "v.fkid_ruta, v.fkid_avion, r.origen, r.destino, a.modelo AS modelo_avion "
                + "FROM vuelo v "
                + "LEFT JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "LEFT JOIN avion a ON v.fkid_avion = a.idavion "
                + "WHERE v.estado = 'Programado' "
                + "AND " + SQL_SALIDA + " > CAST(? AS DATETIME) "
                + "AND (r.origen = ? OR ? = '') "
                + "AND (r.destino = ? OR ? = '') "
                + "AND (v.fecha_salida = ? OR ? IS NULL) "
                + "ORDER BY v.fecha_salida, v.hora_salida";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, Reloj.ahoraTexto());
            ps.setString(2, origen);
            ps.setString(3, origen);
            ps.setString(4, destino);
            ps.setString(5, destino);

            if (fechaSalida != null) {
                ps.setDate(6, fechaSalida);
                ps.setString(7, "1");
            } else {
                ps.setNull(6, Types.DATE);
                ps.setString(7, null);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Método para listar todas las ciudades únicas que actúan como origen o destino en las rutas registradas
    public List<String> listarCiudades() throws SQLException {

        List<String> ciudades = new ArrayList<>();

        // Sentencia SQL que une los orígenes y destinos de las rutas para obtener una lista única y ordenada de ciudades
        String sql = "SELECT DISTINCT ciudad FROM ("
                + "SELECT origen AS ciudad FROM ruta "
                + "UNION "
                + "SELECT destino AS ciudad FROM ruta"
                + ") t "
                + "ORDER BY ciudad";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                ciudades.add(rs.getString("ciudad"));
            }
        }

        return ciudades;
    }

    // Método para insertar un nuevo vuelo en la base de datos y retornar el ID generado automáticamente
    public int insertar(Vuelo v) throws SQLException {

        // Sentencia SQL para registrar los datos generales, horarios y relaciones de un nuevo vuelo
        String sql = "INSERT INTO vuelo (numero_vuelo, tipo_vuelo, fecha_salida, "
                + "hora_salida, fecha_llegada, hora_llegada, estado, fkid_ruta, fkid_avion) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            aplicarParametros(ps, v);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID del vuelo creado.");
            }
        }
    }

    // Método para actualizar los datos de un vuelo existente en la base de datos
    public void actualizar(Vuelo v) throws SQLException {

        // Sentencia SQL para modificar la información del vuelo basándose en su ID
        String sql = "UPDATE vuelo SET numero_vuelo = ?, tipo_vuelo = ?, "
                + "fecha_salida = ?, hora_salida = ?, fecha_llegada = ?, hora_llegada = ?, "
                + "estado = ?, fkid_ruta = ?, fkid_avion = ? WHERE idvuelo = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            aplicarParametros(ps, v);
            ps.setInt(10, v.getIdVuelo());
            ps.executeUpdate();
        }
    }

    /**
     * Elimina un vuelo SIN tiquetes. Sus asientos generados (asiento_vuelo) se
     * borran junto con el vuelo, en una sola transaccion. Si ya se vendio algun
     * tiquete o hay una reserva sobre sus asientos, no se elimina.
     */
    // Método para eliminar un vuelo y sus asientos asociados dentro de una transacción segura, validando previamente que no existan tiquetes o reservas activas
    public void eliminar(int idVuelo) throws SQLException {

        try (Connection con = Conexion.obtenerConexion()) {

            boolean autoCommit = con.getAutoCommit();
            con.setAutoCommit(false);

            try {
                int tiquetes = contar(con,
                        "SELECT COUNT(*) FROM tiquete WHERE fkid_vuelo = ?", idVuelo);
                int reservas = contar(con,
                        "SELECT COUNT(*) FROM reserva r JOIN asiento_vuelo av "
                        + "ON r.fkid_asiento_vuelo = av.idasiento_vuelo "
                        + "WHERE av.fkid_vuelo = ?", idVuelo);

                if (tiquetes > 0 || reservas > 0) {
                    throw new IllegalArgumentException(
                            "No se puede eliminar el vuelo: ya tiene tiquetes o reservas asociados.");
                }

                // Borra los asientos generados para el vuelo
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM asiento_vuelo WHERE fkid_vuelo = ?")) {
                    ps.setInt(1, idVuelo);
                    ps.executeUpdate();
                }
                // Borra el registro principal del vuelo
                try (PreparedStatement ps = con.prepareStatement(
                        "DELETE FROM vuelo WHERE idvuelo = ?")) {
                    ps.setInt(1, idVuelo);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(autoCommit);
            }
        }
    }

    // Método auxiliar privado para contar registros mediante una consulta SQL parametrizada
    private int contar(Connection con, String sql, int idVuelo) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVuelo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    // Expresion SQL: momento de salida / llegada del vuelo (fecha + hora).
    // Expresión SQL constante para calcular el timestamp exacto de salida del vuelo
    private static final String SQL_SALIDA
            = "TIMESTAMP(v.fecha_salida, v.hora_salida)";
    // Expresión SQL constante para calcular el timestamp exacto de llegada del vuelo
    private static final String SQL_LLEGADA
            = "TIMESTAMP(v.fecha_llegada, v.hora_llegada)";

    /**
     * Pone al dia el estado de los vuelos segun el reloj del sistema (hora de
     * Colombia, ver {@link Reloj}): - llegada ya paso -> "Finalizado" (el avion
     * queda libre) - salida paso, llegada no -> "En vuelo" No se borra nada: el
     * vuelo, sus tiquetes y reservas se conservan para los informes. Los vuelos
     * "Cancelado" no se tocan.
     *
     * @return cantidad de vuelos cuyo estado cambio
     */
    // Método para actualizar dinámicamente los estados de los vuelos (Programado, En vuelo, Finalizado) en función de la hora actual del sistema
    public int actualizarEstados() throws SQLException {

        LocalDateTime ahora = Reloj.ahora();

        // Solo se leen los vuelos que pueden necesitar cambio: los que siguen
        // abiertos y los que tienen una hora escrita en formato raro
        // (por ejemplo "9:00pm"). Las horas NO se interpretan en MySQL: se
        // leen aqui, en Java, porque la columna es texto y MySQL falla con
        // valores como "9:00pm".
        String sqlLeer = "SELECT idvuelo, estado, fecha_salida, hora_salida, fecha_llegada, hora_llegada "
                + "FROM vuelo "
                + "WHERE estado NOT IN ('Finalizado', 'Cancelado') "
                + "OR hora_salida IS NULL OR hora_salida NOT REGEXP '^[0-9]{2}:[0-9]{2}$' "
                + "OR hora_llegada IS NULL OR hora_llegada NOT REGEXP '^[0-9]{2}:[0-9]{2}$'";

        String sqlGuardar = "UPDATE vuelo SET estado = ?, hora_salida = ?, hora_llegada = ? "
                + "WHERE idvuelo = ?";

        int cambiados = 0;

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement leer = con.prepareStatement(sqlLeer); PreparedStatement guardar = con.prepareStatement(sqlGuardar)) {

            int pendientes = 0;

            try (ResultSet rs = leer.executeQuery()) {
                while (rs.next()) {

                    String estado = rs.getString("estado");
                    String textoSalida = rs.getString("hora_salida");
                    String textoLlegada = rs.getString("hora_llegada");

                    LocalTime hSalida = Reloj.parseHora(textoSalida);
                    LocalTime hLlegada = Reloj.parseHora(textoLlegada);

                    // Horas antiguas ("9:00pm") se dejan como HH:MM; si no se
                    // pueden leer se dejan igual para no perder el dato.
                    String nuevaSalida = hSalida != null ? Reloj.formatoHora(hSalida) : textoSalida;
                    String nuevaLlegada = hLlegada != null ? Reloj.formatoHora(hLlegada) : textoLlegada;

                    String nuevoEstado = estado;
                    Date fSalida = rs.getDate("fecha_salida");
                    Date fLlegada = rs.getDate("fecha_llegada");

                    boolean abierto = estado != null
                            && !estado.equalsIgnoreCase("Finalizado")
                            && !estado.equalsIgnoreCase("Cancelado");

                    if (abierto && hSalida != null && hLlegada != null
                            && fSalida != null && fLlegada != null) {

                        LocalDateTime salida = fSalida.toLocalDate().atTime(hSalida);
                        LocalDateTime llegada = fLlegada.toLocalDate().atTime(hLlegada);

                        if (!ahora.isBefore(llegada)) {
                            nuevoEstado = "Finalizado";
                        } else if (estado.equalsIgnoreCase("Programado") && !ahora.isBefore(salida)) {
                            nuevoEstado = "En vuelo";
                        }
                    }

                    boolean cambioEstado = nuevoEstado != null && !nuevoEstado.equals(estado);
                    boolean cambioHora = !java.util.Objects.equals(nuevaSalida, textoSalida)
                            || !java.util.Objects.equals(nuevaLlegada, textoLlegada);

                    if (cambioEstado || cambioHora) {
                        guardar.setString(1, nuevoEstado);
                        guardar.setString(2, nuevaSalida);
                        guardar.setString(3, nuevaLlegada);
                        guardar.setInt(4, rs.getInt("idvuelo"));
                        guardar.addBatch();
                        pendientes++;
                        if (cambioEstado) {
                            cambiados++;
                        }
                    }
                }
            }

            if (pendientes > 0) {
                guardar.executeBatch();
            }
        }

        return cambiados;
    }

    /**
     * Se conserva el nombre anterior: ahora tambien marca "En vuelo".
     */
    // Método auxiliar para finalizar o actualizar el estado de los vuelos terminados
    public int finalizarVuelosTerminados() throws SQLException {
        return actualizarEstados();
    }

    /**
     * Aviones que estan ocupados: tienen un vuelo en curso o programado que
     * todavia no termina (no cuenta Finalizado ni Cancelado). Cada fila: avion,
     * numero de vuelo, ruta, salida, llegada (= libre desde) y situacion.
     */
    // Método para listar los aviones que actualmente se encuentran ocupados en un vuelo en curso o programado
    public List<Object[]> listarAvionesOcupados() throws SQLException {

        actualizarEstados();

        List<Object[]> filas = new ArrayList<>();

        // Sentencia SQL para consultar los aviones ocupados junto con los detalles de su vuelo y situación actual
        String sql = "SELECT a.idavion, a.modelo, v.numero_vuelo, r.origen, r.destino, "
                + "v.fecha_salida, v.hora_salida, v.fecha_llegada, v.hora_llegada, "
                + "CASE WHEN " + SQL_SALIDA + " <= CAST(? AS DATETIME) THEN 'En vuelo' "
                + "ELSE 'Programado' END AS situacion "
                + "FROM vuelo v "
                + "JOIN avion a ON v.fkid_avion = a.idavion "
                + "LEFT JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "WHERE v.estado NOT IN ('Finalizado', 'Cancelado') "
                + "ORDER BY " + SQL_SALIDA;

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, Reloj.ahoraTexto());

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    filas.add(new Object[]{
                        rs.getInt("idavion") + " - " + rs.getString("modelo"),
                        rs.getString("numero_vuelo"),
                        rs.getString("origen") + " - " + rs.getString("destino"),
                        rs.getString("fecha_salida") + " " + rs.getString("hora_salida"),
                        rs.getString("fecha_llegada") + " " + rs.getString("hora_llegada"),
                        rs.getString("situacion")
                    });
                }
            }
        }

        return filas;
    }

    /**
     * Busca un vuelo del avion que se cruce con el rango [desde, hasta] (no
     * cuenta Cancelado ni Finalizado). Para saber si el avion esta ocupado de
     * verdad se llama con la salida y llegada exactas; para exigir el tiempo
     * minimo entre vuelos se llama con el rango ampliado.
     *
     * @param excluirIdVuelo id del vuelo que se esta editando (0 si es nuevo)
     * @return {numero, origen, destino, salida, llegada} del vuelo en
     * conflicto, o null si el avion esta libre en ese rango
     */
    // Método para verificar si un avión presenta conflictos de horario con otro vuelo programado dentro de un rango de tiempo específico
    public Object[] vueloEnConflicto(int idAvion, LocalDateTime desde,
            LocalDateTime hasta, int excluirIdVuelo) throws SQLException {

        // Sentencia SQL para buscar solapamientos de tiempo en los vuelos activos del avión seleccionado
        String sql = "SELECT v.numero_vuelo, r.origen, r.destino, "
                + "v.fecha_salida, v.hora_salida, v.fecha_llegada, v.hora_llegada "
                + "FROM vuelo v LEFT JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "WHERE v.fkid_avion = ? AND v.idvuelo <> ? "
                + "AND v.estado NOT IN ('Cancelado', 'Finalizado') "
                + "AND " + SQL_SALIDA + " < CAST(? AS DATETIME) "
                + "AND " + SQL_LLEGADA + " > CAST(? AS DATETIME) "
                + "ORDER BY " + SQL_SALIDA + " LIMIT 1";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);
            ps.setInt(2, excluirIdVuelo);
            ps.setString(3, Reloj.texto(hasta));
            ps.setString(4, Reloj.texto(desde));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("numero_vuelo"),
                        rs.getString("origen"),
                        rs.getString("destino"),
                        rs.getString("fecha_salida") + " " + rs.getString("hora_salida"),
                        rs.getString("fecha_llegada") + " " + rs.getString("hora_llegada")
                    };
                }
                return null;
            }
        }
    }

    /**
     * Ultimo vuelo (no cancelado) del avion que ya habra aterrizado antes de la
     * salida indicada: de ahi se sabe en que ciudad estara el avion.
     *
     * @return {numero, destino, llegada} o null si el avion no tiene vuelos
     * previos
     */
    // Método para consultar el último vuelo de un avión que habrá aterrizado antes de una hora de salida dada (permite conocer su ubicación geográfica)
    public Object[] vueloAnterior(int idAvion, LocalDateTime salida,
            int excluirIdVuelo) throws SQLException {

        // Sentencia SQL para buscar el vuelo anterior más cercano que concluya antes del tiempo de salida indicado
        String sql = "SELECT v.numero_vuelo, r.destino, v.fecha_llegada, v.hora_llegada "
                + "FROM vuelo v LEFT JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "WHERE v.fkid_avion = ? AND v.idvuelo <> ? "
                + "AND v.estado <> 'Cancelado' "
                + "AND " + SQL_LLEGADA + " <= CAST(? AS DATETIME) "
                + "ORDER BY " + SQL_LLEGADA + " DESC LIMIT 1";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);
            ps.setInt(2, excluirIdVuelo);
            ps.setString(3, Reloj.texto(salida));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("numero_vuelo"),
                        rs.getString("destino"),
                        rs.getString("fecha_llegada") + " " + rs.getString("hora_llegada")
                    };
                }
                return null;
            }
        }
    }

    /**
     * Primer vuelo pendiente del avion que sale despues de la llegada indicada:
     * el avion tiene que estar en su ciudad de origen.
     *
     * @return {numero, origen, salida} o null si no tiene vuelos posteriores
     */
    // Método para consultar el siguiente vuelo programado de un avión que despegará después de una hora de llegada dada
    public Object[] vueloSiguiente(int idAvion, LocalDateTime llegada,
            int excluirIdVuelo) throws SQLException {

        // Sentencia SQL para buscar el vuelo posterior más cercano que inicie después del tiempo de llegada indicado
        String sql = "SELECT v.numero_vuelo, r.origen, v.fecha_salida, v.hora_salida "
                + "FROM vuelo v LEFT JOIN ruta r ON v.fkid_ruta = r.idruta "
                + "WHERE v.fkid_avion = ? AND v.idvuelo <> ? "
                + "AND v.estado NOT IN ('Cancelado', 'Finalizado') "
                + "AND " + SQL_SALIDA + " >= CAST(? AS DATETIME) "
                + "ORDER BY " + SQL_SALIDA + " LIMIT 1";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);
            ps.setInt(2, excluirIdVuelo);
            ps.setString(3, Reloj.texto(llegada));

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Object[]{
                        rs.getString("numero_vuelo"),
                        rs.getString("origen"),
                        rs.getString("fecha_salida") + " " + rs.getString("hora_salida")
                    };
                }
                return null;
            }
        }
    }

    // Método auxiliar privado para asignar los parámetros al PreparedStatement, validando posibles valores nulos en fechas
    private void aplicarParametros(PreparedStatement ps, Vuelo v) throws SQLException {
        ps.setString(1, v.getNumeroVuelo());
        ps.setString(2, v.getTipoVuelo());

        if (v.getFechaSalida() != null) {
            ps.setDate(3, v.getFechaSalida());
        } else {
            ps.setNull(3, Types.DATE);
        }

        ps.setString(4, v.getHoraSalida());

        if (v.getFechaLlegada() != null) {
            ps.setDate(5, v.getFechaLlegada());
        } else {
            ps.setNull(5, Types.DATE);
        }

        ps.setString(6, v.getHoraLlegada());
        ps.setString(7, v.getEstado());
        ps.setInt(8, v.getIdRuta());
        ps.setInt(9, v.getIdAvion());
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de la clase Vuelo
    private Vuelo mapear(ResultSet rs) throws SQLException {
        Vuelo v = new Vuelo();
        v.setIdVuelo(rs.getInt("idvuelo"));
        v.setNumeroVuelo(rs.getString("numero_vuelo"));
        v.setTipoVuelo(rs.getString("tipo_vuelo"));
        v.setFechaSalida(rs.getDate("fecha_salida"));
        v.setHoraSalida(rs.getString("hora_salida"));
        v.setFechaLlegada(rs.getDate("fecha_llegada"));
        v.setHoraLlegada(rs.getString("hora_llegada"));
        v.setEstado(rs.getString("estado"));
        v.setIdRuta(rs.getInt("fkid_ruta"));
        v.setIdAvion(rs.getInt("fkid_avion"));
        v.setOrigenRuta(rs.getString("origen"));
        v.setDestinoRuta(rs.getString("destino"));
        v.setModeloAvion(rs.getString("modelo_avion"));
        return v;
    }
}
