package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import modelo.Aeropuerto;
import modelo.Conexion;

public class AeropuertoDAO {

    // Método para listar todos los aeropuertos registrados en la base de datos, ordenados alfabéticamente por su nombre
    public List<Aeropuerto> listar() throws SQLException {

        List<Aeropuerto> lista = new ArrayList<>();

        // Sentencia SQL para consultar todos los campos de la tabla aeropuerto ordenados por nombre
        String sql = "SELECT idaeropuerto, iata, nombre FROM aeropuerto ORDER BY nombre";

        // Establece la conexión y prepara la consulta utilizando bloques try-with-resources para asegurar el cierre de recursos
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            // Recorre cada registro devuelto por la base de datos y lo añade a la lista mapeándolo a un objeto Aeropuerto
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }

        return lista;
    }

    // Método para buscar y obtener un aeropuerto específico a partir de su ID único
    public Aeropuerto obtenerPorId(int idAeropuerto) throws SQLException {

        // Sentencia SQL para filtrar el aeropuerto por su identificador único
        String sql = "SELECT idaeropuerto, iata, nombre FROM aeropuerto WHERE idaeropuerto = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAeropuerto);

            try (ResultSet rs = ps.executeQuery()) {
                // Si se encuentra el registro, retorna el objeto Aeropuerto mapeado; de lo contrario, retorna null
                if (rs.next()) {
                    return mapear(rs);
                }
                return null;
            }
        }
    }

    // Método para insertar un nuevo aeropuerto en la base de datos y retornar el ID generado automáticamente
    public int insertar(Aeropuerto a) throws SQLException {

        // Sentencia SQL para insertar el código IATA y el nombre del aeropuerto
        String sql = "INSERT INTO aeropuerto (iata, nombre) VALUES (?, ?)";

        // Prepara la sentencia solicitando que devuelva las claves generadas (auto-incrementales)
        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, a.getIata());
            ps.setString(2, a.getNombre());
            ps.executeUpdate();

            // Recupera la clave primaria generada para el nuevo aeropuerto
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("No se pudo obtener el ID del aeropuerto creado.");
            }
        }
    }

    // Método para actualizar los datos de un aeropuerto existente en la base de datos
    public void actualizar(Aeropuerto a) throws SQLException {

        // Sentencia SQL para modificar el código IATA y el nombre basándose en el ID del aeropuerto
        String sql = "UPDATE aeropuerto SET iata = ?, nombre = ? WHERE idaeropuerto = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, a.getIata());
            ps.setString(2, a.getNombre());
            ps.setInt(3, a.getIdAeropuerto());
            ps.executeUpdate();
        }
    }

    // Método para eliminar un aeropuerto de la base de datos según su ID
    public void eliminar(int idAeropuerto) throws SQLException {

        // Sentencia SQL para borrar el registro del aeropuerto por su identificador
        String sql = "DELETE FROM aeropuerto WHERE idaeropuerto = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idAeropuerto);
            ps.executeUpdate();
        }
    }

    // Método auxiliar privado para mapear los resultados de un ResultSet a una instancia de la clase Aeropuerto
    private Aeropuerto mapear(ResultSet rs) throws SQLException {
        Aeropuerto a = new Aeropuerto();
        a.setIdAeropuerto(rs.getInt("idaeropuerto"));
        a.setIata(rs.getString("iata"));
        a.setNombre(rs.getString("nombre"));
        return a;
    }
}
