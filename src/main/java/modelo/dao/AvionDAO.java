package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import modelo.Avion;
import modelo.Conexion;

public class AvionDAO {

    public java.util.Map<Integer, java.util.Map<Integer, String>> obtenerConfiguracionCompleta(int idAvion)
            throws SQLException {

        String sql = "SELECT c.fila, c.columna, a.numero_asiento "
                + "FROM configuracion_asiento c "
                + "INNER JOIN asiento a ON c.fkid_asiento_conf = a.idasiento "
                + "WHERE a.fkid_avion_asiento = ? "
                + "ORDER BY c.fila, c.columna";

        java.util.Map<Integer, java.util.Map<Integer, String>> mapa = new java.util.TreeMap<>();

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int fila = rs.getInt("fila");
                    int columna = rs.getInt("columna");
                    String asiento = rs.getString("numero_asiento");

                    mapa.putIfAbsent(fila, new java.util.TreeMap<>());
                    mapa.get(fila).put(columna, asiento);
                }
            }
        }

        return mapa;
    }

    /**
     * Combo "id - modelo" de todos los aviones.
     */
    public Map<Integer, String> listarParaCombo() throws SQLException {

        Map<Integer, String> mapa = new LinkedHashMap<>();
        String sql = "SELECT idavion, modelo FROM avion ORDER BY idavion";

        try (Connection con = Conexion.obtenerConexion(); Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {
                mapa.put(rs.getInt("idavion"), rs.getString("modelo"));
            }
        }

        return mapa;
    }

    /**
     * Lista los aviones que pertenecen a una aerolinea (consulta del pasajero).
     */
    public List<Avion> listarPorAerolinea(int idAerolinea) throws SQLException {

        List<Avion> lista = new ArrayList<>();

        String sql = "SELECT idavion, modelo, capacidad_total, estado, fkid_aerolinea_avion "
                + "FROM avion WHERE fkid_aerolinea_avion = ? ORDER BY idavion";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAerolinea);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Avion a = new Avion();
                    a.setIdAvion(rs.getInt("idavion"));
                    a.setModelo(rs.getString("modelo"));
                    a.setCapacidadTotal(rs.getInt("capacidad_total"));
                    a.setEstado(rs.getString("estado"));
                    a.setIdAerolinea(rs.getInt("fkid_aerolinea_avion"));
                    lista.add(a);
                }
            }
        }

        return lista;
    }

    /**
     * Cuantos aviones tiene registrados una aerolinea.
     */
    public int contarPorAerolinea(int idAerolinea) throws SQLException {

        String sql = "SELECT COUNT(*) AS total FROM avion WHERE fkid_aerolinea_avion = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAerolinea);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }

    public Avion obtenerPorId(int idAvion) throws SQLException {

        String sql = "SELECT * FROM avion WHERE idavion = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Avion a = new Avion();
                    a.setIdAvion(rs.getInt("idavion"));
                    a.setModelo(rs.getString("modelo"));
                    a.setCapacidadTotal(rs.getInt("capacidad_total"));
                    a.setEstado(rs.getString("estado"));
                    a.setIdAerolinea(rs.getInt("fkid_aerolinea_avion"));
                    return a;
                }
                return null;
            }
        }
    }

    /**
     * Numero total de filas configuradas para un avion (max(fila) de su
     * configuracion_asiento).
     */
    public int obtenerTotalFilas(int idAvion) throws SQLException {

        String sql = "SELECT MAX(ca.fila) AS total_filas "
                + "FROM configuracion_asiento ca "
                + "INNER JOIN asiento a ON ca.fkid_asiento_conf = a.idasiento "
                + "WHERE a.fkid_avion_asiento = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total_filas") : 0;
            }
        }
    }

    /**
     * Reconstruye la cadena de distribucion (ej. "ABC-DE") de la fila 1 de un
     * avion, a partir de sus asientos/columnas guardados.
     */
    public String obtenerDistribucion(int idAvion) throws SQLException {

        String sql = "SELECT ca.columna, a.numero_asiento "
                + "FROM configuracion_asiento ca "
                + "INNER JOIN asiento a ON ca.fkid_asiento_conf = a.idasiento "
                + "WHERE a.fkid_avion_asiento = ? AND ca.fila = 1 "
                + "ORDER BY ca.columna";

        StringBuilder distribucion = new StringBuilder();

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);

            try (ResultSet rs = ps.executeQuery()) {

                int columnaAnterior = 0;

                while (rs.next()) {
                    int columnaActual = rs.getInt("columna");

                    while (columnaActual > columnaAnterior + 1) {
                        distribucion.append("-");
                        columnaAnterior++;
                    }

                    String numeroAsiento = rs.getString("numero_asiento");
                    distribucion.append(numeroAsiento.replaceAll("\\d", ""));
                    columnaAnterior = columnaActual;
                }
            }
        }

        return distribucion.toString();
    }

    /**
     * Reconstruye las secciones (Primera, Segunda, Economica, etc.) de la
     * cabina de un avion ya guardado, agrupando filas consecutivas que
     * comparten clase y distribucion. Si el avion se creo con el metodo viejo
     * (una sola clase para todo el avion), esto devuelve una lista con una sola
     * sección, así que sigue funcionando con aviones creados antes de este
     * cambio.
     */
    public List<modelo.SeccionCabina> obtenerSeccionesCabina(int idAvion) throws SQLException {

        String sql = "SELECT c.fila, c.columna, a.numero_asiento, a.clase_asiento "
                + "FROM configuracion_asiento c "
                + "INNER JOIN asiento a ON c.fkid_asiento_conf = a.idasiento "
                + "WHERE a.fkid_avion_asiento = ? "
                + "ORDER BY c.fila, c.columna";

        java.util.TreeMap<Integer, java.util.TreeMap<Integer, String>> filasLetras = new java.util.TreeMap<>();
        java.util.TreeMap<Integer, String> filasClase = new java.util.TreeMap<>();

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int fila = rs.getInt("fila");
                    int columna = rs.getInt("columna");
                    String numero = rs.getString("numero_asiento");
                    String clase = rs.getString("clase_asiento");

                    String letra = numero.replaceAll("[0-9]", "");

                    filasLetras.computeIfAbsent(fila, k -> new java.util.TreeMap<>()).put(columna, letra);
                    filasClase.put(fila, clase);
                }
            }
        }

        List<modelo.SeccionCabina> secciones = new ArrayList<>();

        String claseAnterior = null;
        String distribAnterior = null;
        int filasEnSeccion = 0;

        for (Map.Entry<Integer, java.util.TreeMap<Integer, String>> entry : filasLetras.entrySet()) {

            java.util.TreeMap<Integer, String> columnas = entry.getValue();
            int maxColumna = columnas.lastKey();

            StringBuilder distrib = new StringBuilder();
            for (int c = 1; c <= maxColumna; c++) {
                distrib.append(columnas.getOrDefault(c, "-"));
            }

            String clase = filasClase.get(entry.getKey());
            String distribTexto = distrib.toString();

            if (clase.equals(claseAnterior) && distribTexto.equals(distribAnterior)) {
                filasEnSeccion++;
            } else {
                if (claseAnterior != null) {
                    secciones.add(new modelo.SeccionCabina(claseAnterior, filasEnSeccion, distribAnterior));
                }
                claseAnterior = clase;
                distribAnterior = distribTexto;
                filasEnSeccion = 1;
            }
        }

        if (claseAnterior != null) {
            secciones.add(new modelo.SeccionCabina(claseAnterior, filasEnSeccion, distribAnterior));
        }

        return secciones;
    }

    /**
     * Crea el avion y TODOS sus asientos + configuracion en una sola
     * transaccion: si algo falla a mitad de camino, se hace rollback completo
     * (el codigo original no tenia transaccion: si fallaba a mitad, quedaba el
     * avion creado con asientos a medias).
     *
     * @param filas numero de filas de la cabina
     * @param distribucion ej. "ABC-DE" ('-' = pasillo, sin asiento)
     * @return el id generado del avion
     */
    public int crearAvionConAsientos(Avion avion, int filas, String distribucion) throws SQLException {

        List<modelo.SeccionCabina> secciones = new ArrayList<>();
        secciones.add(new modelo.SeccionCabina("Economica", filas, distribucion));

        return crearAvionConAsientos(avion, secciones);
    }

    /**
     * Version con varias clases (Primera, Segunda, Economica, etc.). Cada
     * seccion es un bloque de filas contiguas con su propia distribucion; la
     * numeracion de filas continua de una seccion a la siguiente para que no se
     * repitan numeros de asiento (ej. Primera ocupa filas 1-3, Segunda filas
     * 4-8, Economica filas 9-30).
     *
     * Todo se guarda en una sola transaccion: si algo falla, se hace rollback
     * completo y no queda nada a medias.
     *
     * @return el id generado del avion
     */
    public int crearAvionConAsientos(Avion avion, List<modelo.SeccionCabina> secciones) throws SQLException {

        String sqlAvion = "INSERT INTO avion (modelo, capacidad_total, estado, fkid_aerolinea_avion) "
                + "VALUES (?, ?, ?, ?)";
        String sqlAsiento = "INSERT INTO asiento (numero_asiento, clase_asiento, estado_asiento, fkid_avion_asiento) "
                + "VALUES (?, ?, ?, ?)";
        String sqlConfiguracion = "INSERT INTO configuracion_asiento (fila, columna, pasillo, fkid_asiento_conf) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try (PreparedStatement psAvion = con.prepareStatement(sqlAvion, Statement.RETURN_GENERATED_KEYS)) {

                psAvion.setString(1, avion.getModelo());
                psAvion.setInt(2, avion.getCapacidadTotal());
                psAvion.setString(3, avion.getEstado());
                psAvion.setInt(4, avion.getIdAerolinea());
                psAvion.executeUpdate();

                int idAvion;
                try (ResultSet rs = psAvion.getGeneratedKeys()) {
                    idAvion = rs.next() ? rs.getInt(1) : 0;
                }

                int filaGlobal = 1;

                for (modelo.SeccionCabina seccion : secciones) {

                    String distribucion = seccion.getDistribucion();
                    String claseAsiento = seccion.getNombreClase();

                    for (int f = 0; f < seccion.getFilas(); f++) {

                        for (int c = 0; c < distribucion.length(); c++) {

                            char caracter = distribucion.charAt(c);
                            if (caracter == '-') {
                                continue; // pasillo, no lleva asiento
                            }

                            String numeroAsiento = filaGlobal + "" + caracter;
                            int idAsiento;

                            try (PreparedStatement psAsiento = con.prepareStatement(sqlAsiento, Statement.RETURN_GENERATED_KEYS)) {
                                psAsiento.setString(1, numeroAsiento);
                                psAsiento.setString(2, claseAsiento);
                                psAsiento.setString(3, "Disponible");
                                psAsiento.setInt(4, idAvion);
                                psAsiento.executeUpdate();

                                try (ResultSet rsAsiento = psAsiento.getGeneratedKeys()) {
                                    idAsiento = rsAsiento.next() ? rsAsiento.getInt(1) : 0;
                                }
                            }

                            try (PreparedStatement psConfig = con.prepareStatement(sqlConfiguracion)) {
                                psConfig.setInt(1, filaGlobal);
                                psConfig.setInt(2, c + 1);
                                psConfig.setBoolean(3, false);
                                psConfig.setInt(4, idAsiento);
                                psConfig.executeUpdate();
                            }
                        }

                        filaGlobal++;
                    }
                }

                con.commit();
                return idAvion;

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /**
     * Actualiza un avion existente (modelo, capacidad, estado, aerolinea) y
     * reconstruye por completo sus asientos/configuracion segun las nuevas
     * filas y distribucion. Se borran los asientos/configuracion viejos y se
     * crean los nuevos. Todo en una sola transaccion: si algo falla se hace
     * rollback completo.
     */
    public void actualizarAvionConAsientos(Avion avion, int filas, String distribucion) throws SQLException {

        List<modelo.SeccionCabina> secciones = new ArrayList<>();
        secciones.add(new modelo.SeccionCabina("Economica", filas, distribucion));

        actualizarAvionConAsientos(avion, secciones);
    }

    /**
     * Version con varias clases de cabina. Igual que crearAvionConAsientos pero
     * actualizando el avion existente (idavion) en vez de insertar uno nuevo, y
     * borrando primero sus asientos/configuracion anteriores.
     */
    public void actualizarAvionConAsientos(Avion avion, List<modelo.SeccionCabina> secciones) throws SQLException {

        String sqlUpdateAvion = "UPDATE avion SET modelo = ?, capacidad_total = ?, estado = ?, "
                + "fkid_aerolinea_avion = ? WHERE idavion = ?";
        String sqlBorrarConfig = "DELETE ca FROM configuracion_asiento ca "
                + "INNER JOIN asiento a ON ca.fkid_asiento_conf = a.idasiento "
                + "WHERE a.fkid_avion_asiento = ?";
        String sqlBorrarAsientos = "DELETE FROM asiento WHERE fkid_avion_asiento = ?";
        String sqlAsiento = "INSERT INTO asiento (numero_asiento, clase_asiento, estado_asiento, fkid_avion_asiento) "
                + "VALUES (?, ?, ?, ?)";
        String sqlConfiguracion = "INSERT INTO configuracion_asiento (fila, columna, pasillo, fkid_asiento_conf) "
                + "VALUES (?, ?, ?, ?)";

        int idAvion = avion.getIdAvion();

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement psUpdate = con.prepareStatement(sqlUpdateAvion)) {
                    psUpdate.setString(1, avion.getModelo());
                    psUpdate.setInt(2, avion.getCapacidadTotal());
                    psUpdate.setString(3, avion.getEstado());
                    psUpdate.setInt(4, avion.getIdAerolinea());
                    psUpdate.setInt(5, idAvion);
                    psUpdate.executeUpdate();
                }

                try (PreparedStatement psBorraConfig = con.prepareStatement(sqlBorrarConfig)) {
                    psBorraConfig.setInt(1, idAvion);
                    psBorraConfig.executeUpdate();
                }

                try (PreparedStatement psBorraAsientos = con.prepareStatement(sqlBorrarAsientos)) {
                    psBorraAsientos.setInt(1, idAvion);
                    psBorraAsientos.executeUpdate();
                }

                int filaGlobal = 1;

                for (modelo.SeccionCabina seccion : secciones) {

                    String distribucion = seccion.getDistribucion();
                    String claseAsiento = seccion.getNombreClase();

                    for (int f = 0; f < seccion.getFilas(); f++) {

                        for (int c = 0; c < distribucion.length(); c++) {

                            char caracter = distribucion.charAt(c);
                            if (caracter == '-') {
                                continue;
                            }

                            String numeroAsiento = filaGlobal + "" + caracter;
                            int idAsiento;

                            try (PreparedStatement psAsiento = con.prepareStatement(sqlAsiento, Statement.RETURN_GENERATED_KEYS)) {
                                psAsiento.setString(1, numeroAsiento);
                                psAsiento.setString(2, claseAsiento);
                                psAsiento.setString(3, "Disponible");
                                psAsiento.setInt(4, idAvion);
                                psAsiento.executeUpdate();

                                try (ResultSet rsAsiento = psAsiento.getGeneratedKeys()) {
                                    idAsiento = rsAsiento.next() ? rsAsiento.getInt(1) : 0;
                                }
                            }

                            try (PreparedStatement psConfig = con.prepareStatement(sqlConfiguracion)) {
                                psConfig.setInt(1, filaGlobal);
                                psConfig.setInt(2, c + 1);
                                psConfig.setBoolean(3, false);
                                psConfig.setInt(4, idAsiento);
                                psConfig.executeUpdate();
                            }
                        }

                        filaGlobal++;
                    }
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    /**
     * Cuantos vuelos tiene programados un avion (para impedir borrarlo si esta
     * en uso).
     */
    public int contarVuelosPorAvion(int idAvion) throws SQLException {

        String sql = "SELECT COUNT(*) AS total FROM vuelo WHERE fkid_avion = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAvion);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("total") : 0;
            }
        }
    }

    /**
     * Elimina un avion junto con todos sus asientos y su configuracion de
     * cabina, en una sola transaccion (rollback completo si algo falla). No
     * valida si tiene vuelos asociados: esa regla vive en el controlador, antes
     * de llamar a este metodo.
     */
    public void eliminarAvion(int idAvion) throws SQLException {

        String sqlBorrarConfig = "DELETE ca FROM configuracion_asiento ca "
                + "INNER JOIN asiento a ON ca.fkid_asiento_conf = a.idasiento "
                + "WHERE a.fkid_avion_asiento = ?";
        String sqlBorrarAsientos = "DELETE FROM asiento WHERE fkid_avion_asiento = ?";
        String sqlBorrarAvion = "DELETE FROM avion WHERE idavion = ?";

        try (Connection con = Conexion.obtenerConexion()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(sqlBorrarConfig)) {
                    ps.setInt(1, idAvion);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlBorrarAsientos)) {
                    ps.setInt(1, idAvion);
                    ps.executeUpdate();
                }

                try (PreparedStatement ps = con.prepareStatement(sqlBorrarAvion)) {
                    ps.setInt(1, idAvion);
                    ps.executeUpdate();
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }
}
