package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Aerolinea;
import modelo.Conexion;

public class AerolineaDAO {

    // Método para listar todas las aerolíneas registradas en la base de datos, ordenadas por su ID
    public List<Aerolinea> listar() throws SQLException {

        List<Aerolinea> lista = new ArrayList<>();
        // Sentencia SQL para consultar todos los campos de la tabla aerolinea
        String sql = "SELECT idaerolinea, nombre_aerolinea, pais_origen FROM aerolinea ORDER BY idaerolinea";

        // Establece la conexión y prepara la consulta utilizando bloques try-with-resources para asegurar el cierre de recursos
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            // Recorre cada registro devuelto por la base de datos y lo añade a la lista mapeándolo a un objeto Aerolinea
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }

        return lista;
    }

    // Método para buscar y obtener una aerolínea específica a partir de su ID único
    public Aerolinea obtenerPorId(int idAerolinea) throws SQLException {

        // Sentencia SQL para filtrar la aerolínea por su identificador
        String sql = "SELECT idaerolinea, nombre_aerolinea, pais_origen FROM aerolinea WHERE idaerolinea = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAerolinea);

            try (ResultSet rs = ps.executeQuery()) {
                // Si se encuentra el registro, retorna el objeto Aerolinea mapeado; de lo contrario, retorna null
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        }
    }

    // Método para insertar una nueva aerolínea en la base de datos y retornar el ID generado automáticamente
    public int insertar(Aerolinea a) throws SQLException {

        // Sentencia SQL para insertar el nombre y el país de origen de la aerolínea
        String sql = "INSERT INTO aerolinea (nombre_aerolinea, pais_origen) VALUES (?, ?)";

        // Prepara la sentencia solicitando que devuelva las claves generadas (auto-incrementales)
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, a.getNombreAerolinea());
            ps.setString(2, a.getPaisOrigen());
            ps.executeUpdate();

            // Recupera la clave primaria generada para la nueva aerolínea
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID de la aerolínea creada.");
            }
        }
    }

    // Método para actualizar los datos de una aerolínea existente en la base de datos
    public void actualizar(Aerolinea a) throws SQLException {

        // Sentencia SQL para modificar el nombre y el país de origen basándose en el ID de la aerolínea
        String sql = "UPDATE aerolinea SET nombre_aerolinea = ?, pais_origen = ? WHERE idaerolinea = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.getNombreAerolinea());
            ps.setString(2, a.getPaisOrigen());
            ps.setInt(3, a.getIdAerolinea());
            ps.executeUpdate();
        }
    }

    // Método para eliminar una aerolínea de la base de datos según su ID
    public void eliminar(int idAerolinea) throws SQLException {

        // Sentencia SQL para borrar el registro de la aerolínea por su identificador
        String sql = "DELETE FROM aerolinea WHERE idaerolinea = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAerolinea);
            ps.executeUpdate();
        }
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de la clase Aerolinea
    private Aerolinea mapear(ResultSet rs) throws SQLException {
        Aerolinea a = new Aerolinea();
        a.setIdAerolinea(rs.getInt("idaerolinea"));
        a.setNombreAerolinea(rs.getString("nombre_aerolinea"));
        a.setPaisOrigen(rs.getString("pais_origen"));
        return a;
    }
}
