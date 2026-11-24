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
import modelo.Conexion;
import modelo.Ruta;

public class RutaDAO {

    // Método para listar y filtrar las rutas registradas aplicando un filtro de búsqueda parcial sobre el origen o el destino
    public List<Ruta> listar(String filtro) throws SQLException {

        List<Ruta> lista = new ArrayList<>();

        // Sentencia SQL para consultar los datos de la ruta junto con el nombre del aeropuerto asociado mediante una unión (INNER JOIN)
        String sql = "SELECT r.idruta, r.origen, r.destino, r.duracion, "
                + "r.fkid_aeropuerto_ruta, a.nombre AS nombre_aeropuerto "
                + "FROM ruta r "
                + "INNER JOIN aeropuerto a ON r.fkid_aeropuerto_ruta = a.idaeropuerto "
                + "WHERE r.origen LIKE ? OR r.destino LIKE ? "
                + "ORDER BY r.idruta";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            String comodin = "%" + filtro + "%";
            ps.setString(1, comodin);
            ps.setString(2, comodin);

            try (ResultSet rs = ps.executeQuery()) {
                // Recorre los resultados obtenidos y los añade a la lista mapeados como objetos Ruta
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
            }
        }

        return lista;
    }

    // Método para buscar y retornar una ruta específica a partir de su ID único, incluyendo información del aeropuerto vinculado
    public Ruta obtenerPorId(int idRuta) throws SQLException {

        // Sentencia SQL para consultar los detalles de la ruta filtrando por su identificador único
        String sql = "SELECT r.idruta, r.origen, r.destino, r.duracion, "
                + "r.fkid_aeropuerto_ruta, a.nombre AS nombre_aeropuerto "
                + "FROM ruta r "
                + "INNER JOIN aeropuerto a ON r.fkid_aeropuerto_ruta = a.idaeropuerto "
                + "WHERE r.idruta = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idRuta);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        }
    }

    // Método para insertar una nueva ruta en la base de datos y retornar el ID generado automáticamente
    public int insertar(Ruta r) throws SQLException {

        // Sentencia SQL para registrar los datos de la ruta (origen, destino, duración y aeropuerto asociado)
        String sql = "INSERT INTO ruta (origen, destino, duracion, fkid_aeropuerto_ruta) "
                + "VALUES (?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            aplicarParametros(ps, r);
            ps.executeUpdate();

            // Recupera la clave primaria generada para la nueva ruta
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID de la ruta creada.");
            }
        }
    }

    // Método para actualizar los datos de una ruta existente en la base de datos
    public void actualizar(Ruta r) throws SQLException {

        // Sentencia SQL para modificar la información de la ruta basándose en su ID
        String sql = "UPDATE ruta SET origen = ?, destino = ?, duracion = ?, "
                + "fkid_aeropuerto_ruta = ? WHERE idruta = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            aplicarParametros(ps, r);
            ps.setInt(5, r.getIdRuta());
            ps.executeUpdate();
        }
    }

    // Método para eliminar una ruta de la base de datos según su ID único
    public void eliminar(int idRuta) throws SQLException {

        // Sentencia SQL para borrar el registro de la ruta por su identificador
        String sql = "DELETE FROM ruta WHERE idruta = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idRuta);
            ps.executeUpdate();
        }
    }

    // Método para listar todas las rutas en formato de pares clave-valor (ID -> "Origen -> Destino"), útil para componentes gráficos desplegables (ComboBox)
    public Map<Integer, String> listarParaCombo() throws SQLException {

        Map<Integer, String> mapa = new LinkedHashMap<>();

        // Sentencia SQL para consultar el ID, origen y destino de las rutas ordenadas alfabéticamente por origen y destino
        String sql = "SELECT idruta, origen, destino FROM ruta ORDER BY origen, destino";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                mapa.put(rs.getInt("idruta"),
                        rs.getString("origen") + " -> " + rs.getString("destino"));
            }
        }

        return mapa;
    }

    // Método auxiliar privado para asignar los parámetros al PreparedStatement con los atributos del objeto Ruta
    private void aplicarParametros(PreparedStatement ps, Ruta r) throws SQLException {
        ps.setString(1, r.getOrigen());
        ps.setString(2, r.getDestino());
        ps.setString(3, r.getDuracion());
        ps.setInt(4, r.getIdAeropuerto());
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de la clase Ruta
    private Ruta mapear(ResultSet rs) throws SQLException {
        Ruta r = new Ruta();
        r.setIdRuta(rs.getInt("idruta"));
        r.setOrigen(rs.getString("origen"));
        r.setDestino(rs.getString("destino"));
        r.setDuracion(rs.getString("duracion"));
        r.setIdAeropuerto(rs.getInt("fkid_aeropuerto_ruta"));
        r.setNombreAeropuerto(rs.getString("nombre_aeropuerto"));
        return r;
    }
}
