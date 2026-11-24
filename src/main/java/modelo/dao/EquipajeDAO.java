package modelo.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import modelo.Conexion;
import modelo.Equipaje;

public class EquipajeDAO {

    // Método para listar y filtrar los registros de equipaje según el nombre del pasajero (búsqueda parcial utilizando LIKE)
    public List<Equipaje> listar(String filtro) throws SQLException {

        List<Equipaje> lista = new ArrayList<>();

        // Sentencia SQL para consultar todos los campos de la tabla equipaje filtrando por el nombre del pasajero y ordenando por su ID
        String sql = "SELECT idequipaje, nombre_pasajero, peso, tipo_equipaje, costo_adicional, "
                + "estado_equipaje, fkid_pasajero_equipaje "
                + "FROM equipaje WHERE nombre_pasajero LIKE ? ORDER BY idequipaje";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, "%" + filtro + "%");

            try (ResultSet rs = ps.executeQuery()) {
                // Recorre cada registro obtenido y lo mapea a un objeto Equipaje, manejando correctamente posibles valores nulos en la clave foránea del pasajero
                while (rs.next()) {
                    Equipaje e = new Equipaje();
                    e.setIdEquipaje(rs.getInt("idequipaje"));
                    e.setNombrePasajero(rs.getString("nombre_pasajero"));
                    e.setPeso(rs.getDouble("peso"));
                    e.setTipoEquipaje(rs.getString("tipo_equipaje"));
                    e.setCostoAdicional(rs.getDouble("costo_adicional"));
                    e.setEstadoEquipaje(rs.getString("estado_equipaje"));
                    int idPas = rs.getInt("fkid_pasajero_equipaje");
                    e.setIdPasajero(rs.wasNull() ? null : idPas);
                    lista.add(e);
                }
            }
        }

        return lista;
    }

    // Método para insertar un nuevo registro de equipaje en la base de datos
    public void insertar(Equipaje e) throws SQLException {

        // Sentencia SQL para insertar los datos completos del equipaje y su relación con el pasajero
        String sql = "INSERT INTO equipaje "
                + "(nombre_pasajero, peso, tipo_equipaje, costo_adicional, estado_equipaje, fkid_pasajero_equipaje) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            // Asigna los parámetros a la sentencia utilizando el método auxiliar para manejar valores nulos
            aplicarParametros(ps, e);
            ps.executeUpdate();
        }
    }

    // Método para actualizar los datos de un equipaje existente en la base de datos
    public void actualizar(Equipaje e) throws SQLException {

        // Sentencia SQL para modificar los atributos del equipaje basándose en su ID
        String sql = "UPDATE equipaje SET nombre_pasajero = ?, peso = ?, tipo_equipaje = ?, "
                + "costo_adicional = ?, estado_equipaje = ? WHERE idequipaje = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, e.getNombrePasajero());
            ps.setDouble(2, e.getPeso());
            ps.setString(3, e.getTipoEquipaje());
            ps.setDouble(4, e.getCostoAdicional());
            ps.setString(5, e.getEstadoEquipaje());
            ps.setInt(6, e.getIdEquipaje());
            ps.executeUpdate();
        }
    }

    // Método para eliminar un registro de equipaje de la base de datos según su ID
    public void eliminar(int idEquipaje) throws SQLException {

        // Sentencia SQL para borrar el equipaje por su identificador único
        String sql = "DELETE FROM equipaje WHERE idequipaje = ?";

        try (Connection con = Conexion.obtenerConexion(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idEquipaje);
            ps.executeUpdate();
        }
    }

    // Método auxiliar privado para asignar los parámetros al PreparedStatement, evaluando si el ID del pasajero es nulo para enviar un tipo SQL adecuado
    private void aplicarParametros(PreparedStatement ps, Equipaje e) throws SQLException {
        ps.setString(1, e.getNombrePasajero());
        ps.setDouble(2, e.getPeso());
        ps.setString(3, e.getTipoEquipaje());
        ps.setDouble(4, e.getCostoAdicional());
        ps.setString(5, e.getEstadoEquipaje());
        if (e.getIdPasajero() != null) {
            ps.setInt(6, e.getIdPasajero());
        } else {
            ps.setNull(6, Types.INTEGER);
        }
    }
}
